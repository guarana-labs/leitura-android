package br.guaranalabs.leitura_android.dictionary.presentation.components

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import br.guaranalabs.leitura_android.R
import br.guaranalabs.leitura_android.dictionary.domain.DictionaryEntry
import br.guaranalabs.leitura_android.dictionary.domain.DictionaryLookup
import br.guaranalabs.leitura_android.dictionary.domain.DictionarySense
import br.guaranalabs.leitura_android.dictionary.domain.PartOfSpeech
import br.guaranalabs.leitura_android.reader.domain.model.ReaderTheme
import br.guaranalabs.leitura_android.reader.presentation.util.colorScheme
import br.guaranalabs.leitura_android.ui.theme.Shapes
import br.guaranalabs.leitura_android.ui.theme.Typography

/** Translations per part of speech in the short view; the rest are behind "Ver os N sentidos". */
private const val SUMMARY_TRANSLATIONS = 6

/**
 * The dictionary part of the word sheet: what the dictionary has for the tapped word, as plain
 * text (the reader writes the meaning in their own words). [lookup] is null while the search runs.
 * Shows nothing for languages without a dictionary.
 */
@Composable
fun DictionarySection(
    lookup: DictionaryLookup?,
    modifier: Modifier = Modifier,
) {
    if (lookup == DictionaryLookup.Unsupported) return

    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier,
    ) {
        Text(
            text = stringResource(R.string.dictionary_section_title),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        when (lookup) {
            // Lookups take milliseconds: a small spinner, so the sheet doesn't jump much.
            null -> CircularProgressIndicator(
                strokeWidth = 2.dp,
                modifier = Modifier
                    .padding(vertical = 4.dp)
                    .size(20.dp),
            )

            DictionaryLookup.NotInstalled -> SectionMessage(R.string.dictionary_section_not_installed)

            is DictionaryLookup.Found -> if (lookup.entries.isEmpty()) {
                SectionMessage(R.string.dictionary_section_nothing_found)
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    // With one entry the headword just repeats the sheet's title; with several
                    // ("see" for "saw", then "saw" itself) it tells them apart.
                    val showHeadword = lookup.entries.size > 1
                    lookup.entries.forEach { entry -> Entry(entry = entry, showHeadword = showHeadword) }
                }
                Text(
                    text = stringResource(R.string.dictionary_section_credit),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            DictionaryLookup.Unsupported -> Unit
        }
    }
}

@Composable
private fun SectionMessage(@StringRes text: Int) {
    Text(
        text = stringResource(text),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

/**
 * One entry, short first: a line per part of speech with its translations, each once
 * ("substantivo  luz, fogo, visão"). "Ver os N sentidos" adds what each translation means.
 */
@Composable
private fun Entry(entry: DictionaryEntry, showHeadword: Boolean) {
    var isExpanded by rememberSaveable(entry.headword, entry.baseOf) { mutableStateOf(false) }
    // WikDict orders senses by strength, mixing parts of speech: group them, each group where it
    // first appears.
    val groups = entry.senses.groupBy { it.partOfSpeech }
    val hasHints = entry.senses.any { it.gloss.isNotBlank() }

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        if (showHeadword || entry.baseOf != null) {
            EntryHeader(headword = entry.headword, baseOf = entry.baseOf)
        }
        groups.forEach { (partOfSpeech, senses) ->
            Text(
                text = if (isExpanded) detailLine(partOfSpeech, senses) else summaryLine(partOfSpeech, senses),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (hasHints) {
            TextButton(
                onClick = { isExpanded = !isExpanded },
                contentPadding = PaddingValues(horizontal = 0.dp, vertical = 4.dp),
                modifier = Modifier.heightIn(min = 32.dp),
            ) {
                Text(
                    text = if (isExpanded) {
                        stringResource(R.string.dictionary_fewer_senses)
                    } else {
                        pluralStringResource(R.plurals.dictionary_all_senses, entry.senses.size, entry.senses.size)
                    },
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
    }
}

/** "substantivo  luz, fogo, visão, semáforo": each translation once, strongest first. */
@Composable
private fun summaryLine(partOfSpeech: PartOfSpeech?, senses: List<DictionarySense>): AnnotatedString {
    val translations = senses.flatMap { it.translations }.distinct()
    val shown = translations.take(SUMMARY_TRANSLATIONS)
    val translationStyle = translationStyle()
    return buildAnnotatedString {
        appendPartOfSpeech(partOfSpeech)
        withStyle(translationStyle) { append(shown.joinToString(", ")) }
        if (translations.size > shown.size) append(", …")
    }
}

/**
 * "substantivo  luz electromagnetic waves; source of illumination · fogo flame…": senses with
 * the same translations are merged, so "luz" appears once with all it covers.
 */
@Composable
private fun detailLine(partOfSpeech: PartOfSpeech?, senses: List<DictionarySense>): AnnotatedString {
    val merged = senses.groupBy { it.translations }
    val translationStyle = translationStyle()
    return buildAnnotatedString {
        appendPartOfSpeech(partOfSpeech)
        merged.entries.forEachIndexed { i, (translations, sameSenses) ->
            if (i > 0) append("  ·  ")
            withStyle(translationStyle) { append(translations.joinToString(", ")) }
            val hints = sameSenses.map { it.gloss }.filter { it.isNotBlank() }.distinct()
            if (hints.isNotEmpty()) append(" " + hints.joinToString(" ✦ "))
        }
    }
}

@Composable
private fun translationStyle() = SpanStyle(fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)

@Composable
private fun AnnotatedString.Builder.appendPartOfSpeech(partOfSpeech: PartOfSpeech?) {
    if (partOfSpeech == null) return
    withStyle(SpanStyle(fontStyle = FontStyle.Italic)) { append(stringResource(partOfSpeech.labelRes)) }
    append("  ")
}

/** The headword, plus "forma base de saw" when it is the tapped word's base form. */
@Composable
private fun EntryHeader(headword: String, baseOf: String?) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = headword,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
        )
        if (baseOf != null) {
            Surface(
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.tertiaryContainer,
            ) {
                Text(
                    text = stringResource(R.string.dictionary_base_form_of, baseOf),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp),
                )
            }
        }
    }
}

@get:StringRes
private val PartOfSpeech.labelRes: Int
    get() = when (this) {
        PartOfSpeech.NOUN -> R.string.pos_noun
        PartOfSpeech.PROPER_NOUN -> R.string.pos_proper_noun
        PartOfSpeech.VERB -> R.string.pos_verb
        PartOfSpeech.ADJECTIVE -> R.string.pos_adjective
        PartOfSpeech.ADVERB -> R.string.pos_adverb
        PartOfSpeech.PRONOUN -> R.string.pos_pronoun
        PartOfSpeech.PREPOSITION -> R.string.pos_preposition
        PartOfSpeech.CONJUNCTION -> R.string.pos_conjunction
        PartOfSpeech.INTERJECTION -> R.string.pos_interjection
        PartOfSpeech.DETERMINER -> R.string.pos_determiner
        PartOfSpeech.ARTICLE -> R.string.pos_article
        PartOfSpeech.NUMERAL -> R.string.pos_numeral
        PartOfSpeech.PARTICLE -> R.string.pos_particle
        PartOfSpeech.PHRASE -> R.string.pos_phrase
        PartOfSpeech.PROVERB -> R.string.pos_proverb
        PartOfSpeech.PREFIX -> R.string.pos_prefix
        PartOfSpeech.SUFFIX -> R.string.pos_suffix
    }

private val previewLookup = DictionaryLookup.Found(
    listOf(
        DictionaryEntry(
            headword = "see",
            baseOf = "saw",
            senses = listOf(
                DictionarySense(PartOfSpeech.VERB, "perceive with the eyes", listOf("ver", "enxergar", "olhar")),
                DictionarySense(PartOfSpeech.VERB, "understand", listOf("ver", "entender")),
                DictionarySense(PartOfSpeech.VERB, "to meet, to visit", listOf("ver")),
                DictionarySense(PartOfSpeech.VERB, "to date", listOf("sair")),
            ),
        ),
        DictionaryEntry(
            headword = "saw",
            senses = listOf(
                DictionarySense(PartOfSpeech.NOUN, "tool", listOf("serra", "serrote")),
                DictionarySense(PartOfSpeech.VERB, "cut with a saw", listOf("serrar")),
            ),
        ),
    ),
)

@Preview
@Composable
private fun DictionarySectionPreview() {
    MaterialTheme(colorScheme = ReaderTheme.PAPER.colorScheme(), typography = Typography, shapes = Shapes) {
        Surface(color = MaterialTheme.colorScheme.surfaceContainerLow) {
            DictionarySection(lookup = previewLookup, modifier = Modifier.padding(16.dp))
        }
    }
}
