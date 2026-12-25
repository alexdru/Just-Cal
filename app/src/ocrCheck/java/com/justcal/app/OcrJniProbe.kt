package com.justcal.app

import android.app.Activity
import android.app.ActivityManager
import android.app.Instrumentation
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.net.Uri
import android.os.Bundle
import com.justcal.app.ai.AiBackend
import com.justcal.app.ai.LiteRtLocalAiEngine
import com.justcal.app.ai.LiteRtModelInspector
import com.justcal.app.ai.LocalModelStore
import com.justcal.app.ai.ModelCatalog
import com.justcal.app.ai.ModelFiles
import com.justcal.app.ai.PackageInferenceClient
import com.justcal.app.camera.PreparedImage
import com.justcal.app.camera.ImagePreprocessor
import com.justcal.app.camera.ImageSource
import com.justcal.app.camera.ScanMode
import com.justcal.app.camera.ScanRequest
import com.justcal.app.ocr.NutritionLabelParser
import com.justcal.app.ocr.PaddlePackageOcrEngine
import java.io.File
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout

/**
 * Local verification entry point compiled into the minified app itself.
 * This avoids instrumentation's shared, unminified Kotlin/AndroidX classpath.
 * Only the debug-signed ocrCheck variant includes this class/manifest entry.
 */
class OcrJniProbe : Instrumentation() {
    private var large = false
    private var gemma = false
    private var gemmaCpuWarmup = false
    override fun onCreate(arguments: Bundle?) {
        super.onCreate(arguments)
        large = arguments?.getString("large") == "true"
        gemma = arguments?.getString("gemma") == "true"
        gemmaCpuWarmup = arguments?.getString("gemmaCpuWarmup") == "true"
        start()
    }

    override fun onStart() {
        val outcome = Bundle()
        var result = Activity.RESULT_CANCELED
        try {
            runBlocking {
                val context = targetContext
                val images = ImagePreprocessor(context)
                val bitmap = Bitmap.createBitmap(if (large) 3000 else 1200,
                    if (large) 4000 else 800, Bitmap.Config.ARGB_8888)
                val file = images.newCaptureFile()
                try {
                    val canvas = Canvas(bitmap).apply { drawColor(Color.WHITE) }
                    val scale = if (large) 2.5f else 1f
                    val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.BLACK; textSize = 44f * scale }
                    listOf("РИС С КУРИЦЕЙ", "Масса нетто: 240 г", "Пищевая ценность на 100 г",
                        "Белки 11 г", "Жиры 6,4 г", "Углеводы 20,4 г",
                        "Энергетическая ценность: 183,2 ккал").forEachIndexed { index, text ->
                        canvas.drawText(text, 40f * scale, (80f + index * 95) * scale, paint)
                    }
                    file.outputStream().use { check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)) }
                } finally { bitmap.recycle() }
                val image = images.prepare(Uri.fromFile(file), ImageSource.CAMERA, ScanRequest(ScanMode.PACKAGE, 123))
                try {
                    val recognized = PaddlePackageOcrEngine(context, images).recognize(images.verify(image))
                    val label = NutritionLabelParser.parse(recognized)
                    check(recognized.lines.any { it.text.contains("РИС") })
                    check(label.netGrams?.value == "240" && label.energyKcal?.value == "183.2" && label.proteinGrams?.value == "11")
                    val ocrReport = "MINIFIED_OCR_OK ${image.width}x${image.height} regions=${recognized.detectedRegions} metrics=${recognized.metrics}"
                    val gemmaReport = if (gemma) "\n" + verifyWorker(image, images) else ""
                    outcome.putString("stream", ocrReport + gemmaReport + "\n")
                    result = Activity.RESULT_OK
                } finally { images.discard(image.uri) }
            }
        } catch (error: Throwable) {
            outcome.putString("stream", "MINIFIED_OCR_FAILED ${error.stackTraceToString()}\n")
        }
        finish(result, outcome)
    }

    private suspend fun verifyWorker(image: PreparedImage, images: ImagePreprocessor): String = coroutineScope {
        val context = targetContext
        val catalog = ModelCatalog(context)
        val descriptor = catalog.models.single { it.id == "gemma4-e2b" }
        val supplied = File(context.getExternalFilesDir(null), "gemma-probe.litertlm")
        val inspector = LiteRtModelInspector()
        val store = LocalModelStore(context, inspector, catalog)
        val existing = store.list().firstOrNull {
            runCatching { store.validate(it).sha256 == descriptor.sha256 }.getOrDefault(false)
        }
        val model = existing ?: withContext(Dispatchers.IO) {
            check(supplied.length() == descriptor.bytes) { "Supply the pinned gemma-probe.litertlm" }
            val files = ModelFiles(File(context.noBackupFilesDir, "local-ai-models"))
            supplied.inputStream().use {
                files.import(descriptor.filename, descriptor.bytes, it,
                    validate = { file -> inspector.inspect(file, descriptor.sha256) }) {}
            }
        }
        var activity: Activity? = null
        try {
            // A successful explicit CPU run records the runtime's normal AUTO backend preference.
            if (gemmaCpuWarmup) {
                val engine = LiteRtLocalAiEngine(context, store, images)
                try {
                    engine.load(model, AiBackend.CPU)
                    var received = false
                    engine.generate(image, "Read the visible product name.", false) { received = received || it.isNotBlank() }
                    check(received) { "CPU warmup returned no text" }
                    sendStatus(0, Bundle().apply { putString("stream", "MINIFIED_GEMMA_CPU_WARMUP_OK\n") })
                } finally {
                    withContext(NonCancellable) { engine.unload() }
                }
            }
            val screen = startActivitySync(Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            activity = screen
            val client = PackageInferenceClient(context)
            val manager = context.getSystemService(ActivityManager::class.java)
            val pssKiB = mutableListOf<Int>()
            val awaitingInference = CompletableDeferred<Int>()
            val first = launch {
                client.generate(model, image) {
                    if (it.stage == "PACKAGE_MODEL_INFERENCE") awaitingInference.complete(requireNotNull(it.processId))
                }
            }
            val cancelledPid = withTimeout(60_000) { awaitingInference.await() }
            runOnMainSync { check(screen.moveTaskToBack(true)) }
            first.cancelAndJoin()
            val runs = List(2) {
                client.generate(model, image) { stage ->
                    if (stage.stage == "PACKAGE_MODEL_INFERENCE") {
                        stage.processId?.let { pid ->
                            manager.getProcessMemoryInfo(intArrayOf(pid)).firstOrNull()?.totalPss
                                ?.takeIf { it > 0 }?.let(pssKiB::add)
                        }
                    }
                }.also { attempt ->
                    check(attempt.stage == "PACKAGE_MODEL_COMPLETED" && !attempt.rawOutput.isNullOrBlank())
                    check(attempt.artifactHash == descriptor.sha256)
                }
            }
            check((runs.map { it.processId } + cancelledPid).distinct().size == 3)
            "MINIFIED_GEMMA_OK cancelledInBackground=true repeatedRuns=${runs.size} workerPssKiB=$pssKiB " +
                runs.joinToString { "backend=${it.actualBackend} initMs=${it.initializationMs} inferenceMs=${it.inferenceMs}" }
        } finally {
            runOnMainSync { activity?.finish() }
            if (existing == null) withContext(NonCancellable) { store.remove(model) }
        }
    }
}
