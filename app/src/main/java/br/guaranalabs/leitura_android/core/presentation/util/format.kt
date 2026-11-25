package br.guaranalabs.leitura_android.core.presentation.util

import java.text.NumberFormat
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale

// The interface is in Brazilian Portuguese, so numbers and dates are too: 1.234, 21 de nov. de 2026.
private val ptBr = Locale.forLanguageTag("pt-BR")

private val numberFormat = NumberFormat.getIntegerInstance(ptBr)
private val dateFormatter = DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).withLocale(ptBr)

fun formatNumber(value: Int): String = numberFormat.format(value)

fun formatDate(epochMillis: Long): String {
    return Instant.ofEpochMilli(epochMillis).atZone(ZoneId.systemDefault()).format(dateFormatter)
}
