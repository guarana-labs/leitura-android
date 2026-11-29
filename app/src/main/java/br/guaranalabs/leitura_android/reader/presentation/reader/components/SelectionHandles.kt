package br.guaranalabs.leitura_android.reader.presentation.reader.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.dp

/** The dot at the outer end of each handle. */
internal val HANDLE_RADIUS = 6.dp

/** How far from a handle a finger still grabs it: handles are thin, fingers aren't. */
internal val HANDLE_GRAB = 22.dp

/** The two ends of a selection. */
internal enum class Handle { START, END }

/** A handle: a bar along the letters at [x], from [top] to [bottom]. */
internal data class HandlePosition(val handle: Handle, val x: Float, val top: Float, val bottom: Float) {
    /** The area a finger can grab: the bar and its dot, widened by [grab] on every side. */
    fun touchArea(grab: Float): Rect = Rect(x - grab, top - grab, x + grab, bottom + grab)
}

/** Where [handle] of the selection [range] sits: before its first letter or after its last one. */
internal fun ParagraphGeometry.handlePosition(range: IntRange, handle: Handle): HandlePosition? {
    val layout = layout ?: return null
    val offset = if (handle == Handle.START) range.first else range.last
    val line = layout.getLineForOffset(offset)
    val x = layout.getHorizontalPosition(if (handle == Handle.START) range.first else range.last + 1, usePrimaryDirection = true)
    val (top, bottom) = glyphBand(line)
    return HandlePosition(handle, x, top, bottom)
}

/** The handle of [range] under [offset], if a finger there grabs one. */
internal fun ParagraphGeometry.handleAt(range: IntRange, offset: Offset, grab: Float): Handle? =
    Handle.entries.firstOrNull { handle -> handlePosition(range, handle)?.touchArea(grab)?.contains(offset) == true }

/**
 * Both handles, like Android's own: a thin bar along the letters with a dot at its outer end
 * (above the start, below the end), so they read as "drag me".
 */
internal fun DrawScope.drawSelectionHandles(geometry: ParagraphGeometry, range: IntRange, color: Color) {
    val radius = HANDLE_RADIUS.toPx()
    for (handle in Handle.entries) {
        val position = geometry.handlePosition(range, handle) ?: continue
        drawLine(color, Offset(position.x, position.top), Offset(position.x, position.bottom), strokeWidth = 2.dp.toPx())
        val dotY = if (handle == Handle.START) position.top - radius else position.bottom + radius
        drawCircle(color, radius, Offset(position.x, dotY))
    }
}
