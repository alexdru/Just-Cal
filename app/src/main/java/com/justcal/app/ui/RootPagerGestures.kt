package com.justcal.app.ui

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.input.pointer.pointerInput
import kotlin.math.abs

/**
 * The pager can start on horizontal slop even when a larger vertical movement
 * goes unclaimed (for example, a drag starting on a root app bar). At Main
 * pass the page's scrollables have already seen the event. Reserve unclaimed
 * vertical drags here before they reach the pager.
 */
internal fun Modifier.rejectVerticalPagerDrags(): Modifier = pointerInput(Unit) {
    awaitEachGesture {
        val down = awaitFirstDown(requireUnconsumed = false)
        if (down.type != PointerType.Touch) return@awaitEachGesture
        var vertical = false
        while (true) {
            val event = awaitPointerEvent(PointerEventPass.Main)
            val change = event.changes.singleOrNull() ?: break
            if (!change.pressed || (change.id != down.id)) break
            if (!vertical) {
                val displacement = change.position - down.position
                val horizontal = abs(displacement.x)
                val verticalDistance = abs(displacement.y)
                if (maxOf(horizontal, verticalDistance) < viewConfiguration.touchSlop) continue
                if (horizontal > verticalDistance) break
                vertical = true
            }
            if (!change.isConsumed) change.consume()
        }
    }
}
