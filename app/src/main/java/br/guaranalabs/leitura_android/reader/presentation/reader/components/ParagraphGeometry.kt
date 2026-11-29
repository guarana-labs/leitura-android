package br.guaranalabs.leitura_android.reader.presentation.reader.components

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.dp
import br.guaranalabs.leitura_android.highlights.domain.passageRange
import br.guaranalabs.leitura_android.highlights.domain.plainWords
import br.guaranalabs.leitura_android.vocabulary.domain.language.LanguageProfile
import kotlin.math.roundToInt

/** How far beside a word a touch still counts as that word (a fingertip is wider than a space). */
internal val TAP_REACH = 12.dp

/**
 * A word inside a paragraph: where it is in the text and the key it's saved under ([key] is null
 * when the book's language has no word rules: the word can be highlighted but not studied).
 */
internal data class WordSpan(val start: Int, val end: Int, val text: String, val key: String?) {
    val range: IntRange get() = start until end
}

/**
 * Where a word is drawn: the coloured box (the letters) and the area that answers a touch (the
 * whole line height). A word that wraps has one box per line. [index] is its place in the paragraph.
 */
internal data class WordBox(val index: Int, val span: WordSpan, val glyphs: Rect, val touch: Rect)

/** The paragraph's words, from the language's rules, or split on spaces when there are none. */
internal fun wordSpans(text: String, profile: LanguageProfile?): List<WordSpan> {
    if (profile == null) {
        return plainWords(text).map { WordSpan(it.first, it.last + 1, text.substring(it), key = null) }
    }
    var position = 0
    return profile.tokenize(text).mapNotNull { token ->
        val start = position
        position += token.text.length
        if (token.isWord) WordSpan(start, position, token.text, profile.normalize(token.text)) else null
    }
}

/**
 * Where a paragraph's words are on screen, once its text is laid out ([update] runs on every
 * layout). Drawing and touch handling both ask it questions in screen positions; it answers with
 * words and character ranges.
 */
@Stable
internal class ParagraphGeometry(
    val text: String,
    val words: List<WordSpan>,
    val fontSizePx: Float,
) {
    var layout: TextLayoutResult? by mutableStateOf(null)
        private set
    var boxes: List<WordBox> by mutableStateOf(emptyList())
        private set

    private val wordRanges = words.map { it.range }

    fun update(layout: TextLayoutResult) {
        this.layout = layout
        boxes = wordBoxes(layout)
    }

    /**
     * The word under [offset]: the one whose box contains it or, when the touch lands in a gap
     * (a space, a comma, past the end of a line), the nearest word on the same line within [reach].
     * Null for touches clearly away from the text.
     */
    fun wordAt(offset: Offset, reach: Float): WordBox? {
        boxes.firstOrNull { it.touch.contains(offset) }?.let { return it }
        return boxes
            .filter { offset.y >= it.touch.top && offset.y < it.touch.bottom }
            .map { box -> box to maxOf(box.touch.left - offset.x, offset.x - box.touch.right) }
            .filter { (_, distance) -> distance <= reach }
            .minByOrNull { (_, distance) -> distance }
            ?.first
    }

    /**
     * The word a dragging finger points at. Like [wordAt], but more forgiving: past the end of a
     * line it takes the line's last word, and above or below the paragraph its first or last word,
     * so a selection can reach the paragraph's edges.
     */
    fun wordIndexNear(offset: Offset, reach: Float): Int? {
        if (boxes.isEmpty()) return null
        wordAt(offset, reach)?.let { return it.index }
        if (offset.y < boxes.first().touch.top) return boxes.first().index
        if (offset.y >= boxes.last().touch.bottom) return boxes.last().index
        val line = boxes.filter { offset.y >= it.touch.top && offset.y < it.touch.bottom }
        if (line.isEmpty()) return null
        return if (offset.x > line.last().touch.right) line.last().index else line.minBy { it.touch.left }.index
    }

    /** The passage from word [anchor] to word [focus] (either order), snapped to whole words. */
    fun passage(anchor: Int, focus: Int): IntRange = passageRange(text, wordRanges, anchor, focus)

    /** The first and last word a passage covers. */
    fun wordsOf(range: IntRange): Pair<Int, Int> {
        val first = wordRanges.indexOfFirst { it.last >= range.first }.coerceAtLeast(0)
        val last = wordRanges.indexOfLast { it.first <= range.last }.coerceAtLeast(0)
        return first to last
    }

    /** The letters' band of a line: from a little above the capitals to a little below the baseline. */
    fun glyphBand(line: Int): Pair<Float, Float> {
        val baseline = layout?.getLineBaseline(line) ?: return 0f to 0f
        return (baseline - fontSizePx * 0.85f) to (baseline + fontSizePx * 0.28f)
    }

    /**
     * The bands a character range [start, end) covers, one rectangle per line, the same height as
     * the word boxes. Used for highlights and for the selection.
     */
    fun rangeRects(start: Int, end: Int): List<Rect> {
        val layout = layout ?: return emptyList()
        if (start >= end || end > layout.layoutInput.text.length) return emptyList()
        val firstLine = layout.getLineForOffset(start)
        val lastLine = layout.getLineForOffset(end - 1)
        return (firstLine..lastLine).map { line ->
            val left = if (line == firstLine) layout.getHorizontalPosition(start, usePrimaryDirection = true) else layout.getLineLeft(line)
            val right = if (line == lastLine) layout.getHorizontalPosition(end, usePrimaryDirection = true) else layout.getLineRight(line)
            val (top, bottom) = glyphBand(line)
            Rect(minOf(left, right), top, maxOf(left, right), bottom)
        }
    }

    /** The box around a passage's letters (first line's top to last line's bottom), to place the menu. */
    fun bounds(range: IntRange): IntRect? {
        val rects = rangeRects(range.first, range.last + 1)
        if (rects.isEmpty()) return null
        val singleLine = rects.size == 1
        return IntRect(
            left = if (singleLine) rects.first().left.roundToInt() else 0,
            top = rects.first().top.roundToInt(),
            right = if (singleLine) rects.first().right.roundToInt() else (layout?.size?.width ?: 0),
            bottom = rects.last().bottom.roundToInt(),
        )
    }

    /**
     * Each word's boxes, one per line it spans. The coloured box hugs the letters instead of the
     * whole line height, so lines don't become stripes; the touch area is the full line, so words
     * are easy to hit.
     */
    private fun wordBoxes(layout: TextLayoutResult): List<WordBox> {
        val boxes = mutableListOf<WordBox>()
        words.forEachIndexed { index, span ->
            if (span.end > layout.layoutInput.text.length) return@forEachIndexed
            val firstLine = layout.getLineForOffset(span.start)
            val lastLine = layout.getLineForOffset(span.end - 1)
            for (line in firstLine..lastLine) {
                val left = if (line == firstLine) layout.getHorizontalPosition(span.start, usePrimaryDirection = true) else layout.getLineLeft(line)
                val right = if (line == lastLine) layout.getHorizontalPosition(span.end, usePrimaryDirection = true) else layout.getLineRight(line)
                val (top, bottom) = glyphBand(line)
                boxes += WordBox(
                    index = index,
                    span = span,
                    glyphs = Rect(minOf(left, right), top, maxOf(left, right), bottom),
                    touch = Rect(minOf(left, right), layout.getLineTop(line), maxOf(left, right), layout.getLineBottom(line)),
                )
            }
        }
        return boxes
    }
}
