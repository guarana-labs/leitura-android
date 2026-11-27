package br.guaranalabs.leitura_android.reader.presentation.reader.components

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import br.guaranalabs.leitura_android.reader.presentation.util.WordHighlightColors
import br.guaranalabs.leitura_android.vocabulary.domain.language.LanguageProfile
import br.guaranalabs.leitura_android.vocabulary.domain.model.SavedWord
import br.guaranalabs.leitura_android.vocabulary.domain.model.WordStatus

/** A word inside a paragraph: where it is in the text and the key it's saved under. */
private data class WordSpan(val start: Int, val end: Int, val text: String, val key: String)

/** Where a word is drawn: the coloured box (the letters) and the area that answers a tap (the whole line). */
private data class WordBox(val span: WordSpan, val glyphs: Rect, val touch: Rect)

/**
 * A paragraph where every word shows its status and can be tapped, like the website:
 * new words have a soft blue background, familiar ones amber (both tuned per theme, see
 * [WordHighlightColors]), learned and ignored ones are plain text. A dotted underline marks words with a saved meaning, and the open word gets a ring.
 */
@Composable
fun WordParagraph(
    text: String,
    profile: LanguageProfile,
    words: Map<String, SavedWord>,
    selectedKey: String?,
    style: TextStyle,
    highlights: WordHighlightColors,
    onWordClick: (String) -> Unit,
    onBlankTap: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spans = remember(text, profile) {
        var position = 0
        profile.tokenize(text).mapNotNull { token ->
            val start = position
            position += token.text.length
            if (token.isWord) WordSpan(start, position, token.text, profile.normalize(token.text)) else null
        }
    }
    val colors = rememberWordColors(highlights)
    val fontSizePx = with(LocalDensity.current) { style.fontSize.toPx() }
    var boxes by remember { mutableStateOf(emptyList<WordBox>()) }

    Text(
        text = text,
        style = style,
        onTextLayout = { layout -> boxes = wordBoxes(layout, spans, fontSizePx) },
        modifier = modifier
            .drawBehind {
                val radius = CornerRadius(3.dp.toPx())
                val pad = 1.5.dp.toPx()
                for (box in boxes) {
                    val word = words[box.span.key]
                    val rect = Rect(box.glyphs.left - pad, box.glyphs.top, box.glyphs.right + pad, box.glyphs.bottom)
                    colors.background(word?.status ?: WordStatus.NEW)?.let { color ->
                        drawRoundRect(color, rect.topLeft, rect.size, radius)
                    }
                    if (!word?.meaning.isNullOrEmpty()) {
                        val y = rect.bottom + 1.5.dp.toPx()
                        drawLine(
                            color = colors.meaningUnderline,
                            start = Offset(box.glyphs.left, y),
                            end = Offset(box.glyphs.right, y),
                            strokeWidth = 1.5.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(2.dp.toPx(), 3.dp.toPx())),
                        )
                    }
                    if (box.span.key == selectedKey) {
                        drawRoundRect(colors.selection, rect.topLeft, rect.size, radius, style = Stroke(2.dp.toPx()))
                    }
                }
            }
            .pointerInput(spans) {
                val reach = TAP_REACH.toPx()
                detectTapGestures { offset ->
                    val word = wordAt(boxes, offset, reach)
                    if (word != null) onWordClick(word.span.text) else onBlankTap()
                }
            },
    )
}

/** How far beside a word a tap still counts as that word (a fingertip is wider than a space). */
private val TAP_REACH = 12.dp

/**
 * The word under [offset]: the one whose box contains it or, when the tap lands in a gap
 * (a space, a comma, past the end of a line), the nearest word on the same line within [reach].
 * Null only for taps clearly away from the text, which show or hide the bars.
 */
private fun wordAt(boxes: List<WordBox>, offset: Offset, reach: Float): WordBox? {
    boxes.firstOrNull { it.touch.contains(offset) }?.let { return it }
    return boxes
        .filter { offset.y >= it.touch.top && offset.y < it.touch.bottom }
        .map { box -> box to maxOf(box.touch.left - offset.x, offset.x - box.touch.right) }
        .filter { (_, distance) -> distance <= reach }
        .minByOrNull { (_, distance) -> distance }
        ?.first
}

/**
 * Each word's boxes, one per line it spans (a hyphenated word can wrap). The coloured box hugs
 * the letters instead of the whole line height, so lines don't become stripes; the tap area is
 * the full line, so words are easy to hit.
 */
private fun wordBoxes(layout: TextLayoutResult, spans: List<WordSpan>, fontSizePx: Float): List<WordBox> {
    val boxes = mutableListOf<WordBox>()
    for (span in spans) {
        if (span.end > layout.layoutInput.text.length) continue
        val firstLine = layout.getLineForOffset(span.start)
        val lastLine = layout.getLineForOffset(span.end - 1)
        for (line in firstLine..lastLine) {
            val left = if (line == firstLine) layout.getHorizontalPosition(span.start, usePrimaryDirection = true) else layout.getLineLeft(line)
            val right = if (line == lastLine) layout.getHorizontalPosition(span.end, usePrimaryDirection = true) else layout.getLineRight(line)
            val baseline = layout.getLineBaseline(line)
            boxes += WordBox(
                span = span,
                glyphs = Rect(minOf(left, right), baseline - fontSizePx * 0.85f, maxOf(left, right), baseline + fontSizePx * 0.28f),
                touch = Rect(minOf(left, right), layout.getLineTop(line), maxOf(left, right), layout.getLineBottom(line)),
            )
        }
    }
    return boxes
}

/** Everything drawn around words: the status backgrounds of the theme, the meaning underline and the ring. */
private class WordColors(
    private val highlights: WordHighlightColors,
    val meaningUnderline: Color,
    val selection: Color,
) {
    fun background(status: WordStatus): Color? = when (status) {
        WordStatus.NEW -> highlights.new
        WordStatus.FAMILIAR -> highlights.familiar
        WordStatus.LEARNED, WordStatus.IGNORED -> null
    }
}

@Composable
private fun rememberWordColors(highlights: WordHighlightColors): WordColors {
    val scheme = MaterialTheme.colorScheme
    return remember(highlights, scheme) {
        WordColors(
            highlights = highlights,
            meaningUnderline = scheme.onSurfaceVariant.copy(alpha = 0.7f),
            selection = scheme.onBackground.copy(alpha = 0.7f),
        )
    }
}
