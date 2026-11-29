package com.justcal.app.ui

import android.Manifest
import android.content.pm.ActivityInfo
import android.os.Debug
import android.util.Log
import androidx.lifecycle.Lifecycle
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.justcal.app.MainActivity
import com.justcal.app.R
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Runs against an actual CameraX rear camera, including the emulator's virtual scene camera. */
@RunWith(AndroidJUnit4::class)
class CameraFlowTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()
    private fun label(id: Int) = compose.activity.getString(id)
    private fun click(id: Int) = compose.onNode(hasText(label(id)) and hasClickAction()).performClick()

    @Test fun historicalMealCaptureReviewRetakeAndRecreation() {
        val cache = java.io.File(compose.activity.cacheDir, "image-input")
        val previousFiles = cache.listFiles().orEmpty().map { it.name }.toSet()
        InstrumentationRegistry.getInstrumentation().uiAutomation
            .grantRuntimePermission(compose.activity.packageName, Manifest.permission.CAMERA)
        click(R.string.history)
        click(R.string.choose_day)
        val day = LocalDate.now().withDayOfMonth(1)
        val locale = compose.activity.resources.configuration.locales[0]
        val full = day.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.FULL).withLocale(locale))
        val medium = day.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).withLocale(locale))
        compose.onNode(hasText(full, substring = true, ignoreCase = true) and hasClickAction()).performClick()
        click(R.string.open_day)
        compose.onNodeWithContentDescription(label(R.string.add_food)).performClick()
        click(R.string.scan_meal)
        click(R.string.take_photo)
        repeat(5) { cycle ->
            if (cycle == 2) {
                compose.activityRule.scenario.onActivity { it.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT }
                compose.activityRule.scenario.moveToState(Lifecycle.State.CREATED)
                compose.activityRule.scenario.moveToState(Lifecycle.State.RESUMED)
            }
            compose.waitUntil(15000) {
                compose.onAllNodes(hasContentDescription(label(R.string.capture_photo)) and isEnabled())
                    .fetchSemanticsNodes().isNotEmpty()
            }
            val frame = compose.onNodeWithTag("camera_frame").fetchSemanticsNode().boundsInRoot
            org.junit.Assert.assertEquals(0.75f, minOf(frame.width, frame.height) / maxOf(frame.width, frame.height), 0.01f)
            val gallery = compose.onNodeWithContentDescription(label(R.string.choose_photo)).fetchSemanticsNode().boundsInRoot
            org.junit.Assert.assertTrue("Gallery belongs below the viewfinder", gallery.center.y >= frame.bottom)
            val shutter = compose.onNodeWithContentDescription(label(R.string.capture_photo)).fetchSemanticsNode().boundsInRoot
            org.junit.Assert.assertEquals("Buttons share a horizontal center line", shutter.center.y, gallery.center.y, 1f)
            val controls = compose.onNodeWithTag("camera_controls").fetchSemanticsNode().boundsInRoot
            org.junit.Assert.assertTrue("Controls have breathing room above and below",
                shutter.top > controls.top && shutter.bottom < controls.bottom)
            val tap = androidx.compose.ui.geometry.Offset(frame.width * .25f, frame.height * .4f)
            compose.onNodeWithTag("camera_frame").performTouchInput { click(tap) }
            compose.waitUntil(1000) { compose.onAllNodesWithTag("camera_focus_ring").fetchSemanticsNodes().isNotEmpty() }
            val focus = compose.onNodeWithTag("camera_focus_ring").fetchSemanticsNode().boundsInRoot
            org.junit.Assert.assertEquals("Focus indicator follows tap x", frame.left + tap.x, focus.center.x, 2f)
            org.junit.Assert.assertEquals("Focus indicator follows tap y", frame.top + tap.y, focus.center.y, 2f)
            compose.onAllNodesWithText(label(R.string.flash_off)).assertCountEquals(0)
            if (cycle == 0) {
                compose.onNodeWithContentDescription(label(R.string.choose_photo)).performClick()
                compose.waitUntil(15000) {
                    InstrumentationRegistry.getInstrumentation().uiAutomation.rootInActiveWindow
                        ?.packageName?.toString()?.let { it != compose.activity.packageName } == true
                }
                check(InstrumentationRegistry.getInstrumentation().uiAutomation.performGlobalAction(
                    android.accessibilityservice.AccessibilityService.GLOBAL_ACTION_BACK))
                compose.waitUntil(15000) {
                    compose.onAllNodes(hasContentDescription(label(R.string.capture_photo)) and isEnabled())
                        .fetchSemanticsNodes(atLeastOneRootRequired = false).isNotEmpty()
                }
                if (compose.onAllNodesWithContentDescription(label(R.string.flash_unavailable))
                        .fetchSemanticsNodes().isNotEmpty()) {
                    compose.onNodeWithContentDescription(label(R.string.flash_unavailable)).assertIsNotEnabled()
                } else {
                    compose.onNodeWithContentDescription(label(R.string.flash_off)).performClick()
                    compose.onNodeWithContentDescription(label(R.string.flash_on)).assertIsOn()
                }
            }
            val beforeCapture = cache.listFiles().orEmpty().map { it.name }.toSet()
            compose.onNodeWithContentDescription(label(R.string.capture_photo)).performClick()
            compose.waitUntil(20000) {
                compose.onAllNodes(hasText(label(R.string.use_photo)) and isEnabled()).fetchSemanticsNodes().isNotEmpty()
            }
            val captured = cache.listFiles().orEmpty().first { it.name !in beforeCapture }
            val bounds = android.graphics.BitmapFactory.Options().apply { inJustDecodeBounds = true }
            android.graphics.BitmapFactory.decodeFile(captured.absolutePath, bounds)
            org.junit.Assert.assertEquals("Captured JPEG must match the 4:3 preview frame",
                0.75f, minOf(bounds.outWidth, bounds.outHeight).toFloat() / maxOf(bounds.outWidth, bounds.outHeight), 0.01f)
            compose.onNodeWithText(label(R.string.mode_meal)).assertExists()
            compose.onNodeWithText(medium).assertExists()
            if (cycle == 0) {
                val bytesBefore = captured.length()
                repeat(4) {
                    compose.onNodeWithTag("rotate_photo").performTouchInput { click() }
                    compose.waitUntil(10000) {
                        compose.onAllNodes(hasText(label(R.string.use_photo)) and isEnabled())
                            .fetchSemanticsNodes().isNotEmpty()
                    }
                }
                org.junit.Assert.assertEquals(bytesBefore, captured.length())
                compose.activityRule.scenario.recreate()
                compose.waitUntil(10000) {
                    compose.onAllNodes(hasText(label(R.string.use_photo)) and isEnabled()).fetchSemanticsNodes().isNotEmpty()
                }
                compose.onNodeWithText(medium).assertExists()
            }
            Log.i("JustCalCameraTest", "Cycle $cycle: nativeHeapKiB=${Debug.getNativeHeapAllocatedSize() / 1024}")
            if (cycle < 4) compose.onNodeWithText(label(R.string.retake)).performScrollTo().performClick()
        }
        compose.onNodeWithText(label(R.string.ai_use_photo_manual)).performScrollTo().performClick()
        compose.waitUntil(5000) { compose.onAllNodes(hasSetTextAction()).fetchSemanticsNodes().isNotEmpty() }
        androidx.test.espresso.Espresso.closeSoftKeyboard()
        androidx.test.espresso.Espresso.pressBack()
        compose.onNodeWithText(medium).assertExists()
        compose.waitUntil(5000) {
            cache.listFiles().orEmpty().all { it.name in previousFiles }
        }
    }
}
