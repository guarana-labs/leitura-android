package br.guaranalabs.leitura_android.reader.presentation.reader.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import br.guaranalabs.leitura_android.reader.presentation.util.WordHighlightColors
import br.guaranalabs.leitura_android.vocabulary.domain.model.SavedWord
import br.guaranalabs.leitura_android.vocabulary.domain.model.WordStatus

/** Everything drawn around a paragraph's words, in the reader theme's colours. */
internal class ParagraphColors(
    private val highlights: WordHighlightColors,
    val meaningUnderline: Color,
    val openWordRing: Color,
) {
    val passage: Color = highlights.passage
    /** The passage being selected: the same green, stronger. */
    val selection: Color = highlights.passage.copy(alpha = (highlights.passage.alpha * 2f).coerceAtMost(1f))
    /** The selection's handles: the same green, solid. */
    val handle: Color = highlights.passage.copy(alpha = 1f)

    /** New words blue, familiar amber; learned and ignored words are plain text. */
    fun background(status: WordStatus): Color? = when (status) {
        WordStatus.NEW -> highlights.new
        WordStatus.FAMILIAR -> highlights.familiar
        WordStatus.LEARNED, WordStatus.IGNORED -> null
    }
}

@Composable
internal fun rememberParagraphColors(highlights: WordHighlightColors): ParagraphColors {
    val scheme = MaterialTheme.colorScheme
    return remember(highlights, scheme) {
        ParagraphColors(
            highlights = highlights,
            meaningUnderline = scheme.onSurfaceVariant.copy(alpha = 0.7f),
            openWordRing = scheme.onBackground.copy(alpha = 0.7f),
        )
    }
}

/** Saved highlights, and the selection over them, as green bands behind the text. */
internal fun DrawScope.drawPassages(
    geometry: ParagraphGeometry,
    saved: List<IntRange>,
    selection: IntRange?,
    colors: ParagraphColors,
) {
    for (range in saved) drawBands(geometry.rangeRects(range.first, range.last + 1), colors.passage)
    selection?.let { drawBands(geometry.rangeRects(it.first, it.last + 1), colors.selection) }
}

/**
 * Each word's status colour, the dotted underline of words with a saved meaning, and the ring of
 * the open word ([openWordKey]). Words inside [passages] keep only the green (and the ring).
 */
internal fun DrawScope.drawWordDecorations(
    geometry: ParagraphGeometry,
    words: Map<String, SavedWord>,
    openWordKey: String?,
    passages: List<IntRange>,
    colors: ParagraphColors,
) {
    val radius = CornerRadius(WORD_CORNER.toPx())
    val pad = WORD_PAD.toPx()
    for (box in geometry.boxes) {
        val rect = Rect(box.glyphs.left - pad, box.glyphs.top, box.glyphs.right + pad, box.glyphs.bottom)
        val isOpen = box.span.key != null && box.span.key == openWordKey
        val isInPassage = passages.any { box.span.start in it }
        if (!isInPassage) {
            val word = words[box.span.key]
            colors.background(word?.status ?: WordStatus.NEW)?.let { drawRoundRect(it, rect.topLeft, rect.size, radius) }
            if (!word?.meaning.isNullOrEmpty()) drawMeaningUnderline(box.glyphs, rect.bottom, colors.meaningUnderline)
        }
        if (isOpen) drawRoundRect(colors.openWordRing, rect.topLeft, rect.size, radius, style = Stroke(2.dp.toPx()))
    }
}

private fun DrawScope.drawBands(rects: List<Rect>, color: Color) {
    val radius = CornerRadius(WORD_CORNER.toPx())
    val pad = WORD_PAD.toPx()
    for (rect in rects) {
        drawRoundRect(color, Offset(rect.left - pad, rect.top), rect.size.copy(width = rect.width + pad * 2), radius)
    }
}

private fun DrawScope.drawMeaningUnderline(glyphs: Rect, bottom: Float, color: Color) {
    val y = bottom + 1.5.dp.toPx()
    drawLine(
        color = color,
        start = Offset(glyphs.left, y),
        end = Offset(glyphs.right, y),
        strokeWidth = 1.5.dp.toPx(),
        pathEffect = PathEffect.dashPathEffect(floatArrayOf(2.dp.toPx(), 3.dp.toPx())),
    )
}

/** Word and passage boxes: slightly rounded, a little wider than the letters. */
private val WORD_CORNER = 3.dp
private val WORD_PAD = 1.5.dp
