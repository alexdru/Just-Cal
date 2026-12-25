package com.justcal.app.ocr

import java.io.File

/** Explicit paired-benchmark inputs; production always loads the bundled models. */
internal data class OcrCandidateFiles(val detector: File, val recognizer: File, val dictionary: File)

/** Runtime experiments stay inside the adapter; neither UI nor persistence chooses a backend. */
internal data class OcrRuntimeConfig(
    val threads: Int = 4,
    val reuseSessions: Boolean = false,
    val progressive: Boolean = true,
    val profile: Boolean = false,
    val refineEnergy: Boolean = true,
    val candidateFiles: OcrCandidateFiles? = null,
) {
    init { require(threads in 1..4) }
}
