package br.guaranalabs.leitura_android.dictionary.presentation.components

import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SuggestionChip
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
import androidx.compose.ui.text.font.FontWeight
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

/** Senses shown per entry before "Mais N sentidos": "be" alone has 16. */
private const val COLLAPSED_SENSES = 3

/**
 * The dictionary part of the word sheet: what the dictionary has for the tapped word, with each
 * translation as a chip ([onTranslationClick] puts it in the meaning field). [lookup] is null while
 * the search runs. Shows nothing for languages without a dictionary.
 */
@Composable
fun DictionarySection(
    lookup: DictionaryLookup?,
    onTranslationClick: (String) -> Unit,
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
                lookup.entries.forEach { entry ->
                    EntryCard(entry = entry, onTranslationClick = onTranslationClick)
                }
                Text(
                    text = stringResource(R.string.dictionary_section_hint),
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

@Composable
private fun EntryCard(
    entry: DictionaryEntry,
    onTranslationClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var isExpanded by rememberSaveable(entry.headword, entry.baseOf) { mutableStateOf(false) }
    val senses = if (isExpanded) entry.senses else entry.senses.take(COLLAPSED_SENSES)
    val hiddenCount = entry.senses.size - senses.size

    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(start = 14.dp, end = 14.dp, top = 12.dp, bottom = if (hiddenCount > 0) 4.dp else 12.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = entry.headword,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                entry.baseOf?.let { form ->
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = MaterialTheme.colorScheme.tertiaryContainer,
                    ) {
                        Text(
                            text = stringResource(R.string.dictionary_base_form_of, form),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        )
                    }
                }
            }
            senses.forEach { sense ->
                SenseRow(sense = sense, onTranslationClick = onTranslationClick)
            }
            if (hiddenCount > 0) {
                TextButton(onClick = { isExpanded = true }) {
                    Text(pluralStringResource(R.plurals.dictionary_more_senses, hiddenCount, hiddenCount))
                }
            }
        }
    }
}

@Composable
private fun SenseRow(
    sense: DictionarySense,
    onTranslationClick: (String) -> Unit,
) {
    Column {
        val label = listOfNotNull(
            sense.partOfSpeech?.let { stringResource(it.labelRes) },
            sense.gloss.ifBlank { null },
        ).joinToString(" · ")
        if (label.isNotEmpty()) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            sense.translations.forEach { translation ->
                SuggestionChip(
                    onClick = { onTranslationClick(translation) },
                    label = { Text(translation) },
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
            DictionarySection(lookup = previewLookup, onTranslationClick = {}, modifier = Modifier.padding(16.dp))
        }
    }
}
