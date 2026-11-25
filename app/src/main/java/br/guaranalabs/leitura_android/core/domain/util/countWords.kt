package br.guaranalabs.leitura_android.core.domain.util

private val WHITESPACE = Regex("\\s+")

fun countWords(text: String): Int {
    val trimmed = text.trim()
    return if (trimmed.isEmpty()) 0 else trimmed.split(WHITESPACE).size
}
