package br.guaranalabs.leitura_android.highlights.domain

/**
 * The words of a paragraph that a selection can snap to, as character ranges [start, end).
 * Used when the book's language has no word rules: anything between spaces counts as a word.
 */
fun plainWords(text: String): List<IntRange> =
    Regex("""\S+""").findAll(text).map { it.range.first until it.range.last + 1 }.toList()

/**
 * The passage between two words of [text], whichever comes first: from the start of the first
 * to the end of the last, stretched over the punctuation touching them ("“Well," → the quote and
 * the comma too), so a highlighted sentence keeps its full stop. Returns [start, end).
 */
fun passageRange(text: String, words: List<IntRange>, anchor: Int, focus: Int): IntRange {
    val first = words[minOf(anchor, focus)]
    val last = words[maxOf(anchor, focus)]
    var start = first.first
    var end = last.last + 1
    while (start > 0 && !text[start - 1].isWhitespace()) start--
    while (end < text.length && !text[end].isWhitespace()) end++
    return start until end
}
