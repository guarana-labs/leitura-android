package br.guaranalabs.leitura_android.core.data.local

import androidx.room.TypeConverter

// The ASCII "record separator". Imported text never contains it: control characters are
// removed when a book is read.
private const val SEPARATOR = "\u001E"

class Converters {

    @TypeConverter
    fun paragraphsToText(paragraphs: List<String>): String = paragraphs.joinToString(SEPARATOR)

    @TypeConverter
    fun textToParagraphs(text: String): List<String> = if (text.isEmpty()) emptyList() else text.split(SEPARATOR)
}
