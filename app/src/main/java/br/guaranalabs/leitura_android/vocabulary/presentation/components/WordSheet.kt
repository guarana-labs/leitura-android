@file:OptIn(ExperimentalMaterial3Api::class)

package br.guaranalabs.leitura_android.vocabulary.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import br.guaranalabs.leitura_android.R
import br.guaranalabs.leitura_android.dictionary.domain.DictionaryEntry
import br.guaranalabs.leitura_android.dictionary.domain.DictionaryLookup
import br.guaranalabs.leitura_android.dictionary.domain.DictionarySense
import br.guaranalabs.leitura_android.dictionary.domain.PartOfSpeech
import br.guaranalabs.leitura_android.dictionary.presentation.components.DictionarySection
import br.guaranalabs.leitura_android.reader.domain.model.ReaderTheme
import br.guaranalabs.leitura_android.reader.presentation.util.colorScheme
import br.guaranalabs.leitura_android.ui.theme.Shapes
import br.guaranalabs.leitura_android.ui.theme.Typography
import br.guaranalabs.leitura_android.vocabulary.domain.model.SavedWord
import br.guaranalabs.leitura_android.vocabulary.domain.model.WordStatus
import kotlinx.coroutines.launch

private const val MAX_MEANING_LENGTH = 2000

/**
 * The sheet of a tapped word, like the website's word box: its status (saved at once, the sheet
 * stays open), what the dictionary says ([dictionary], null while loading) and the user's own
 * meaning ("Salvar significado" saves it and closes the sheet). Tapping a translation fills the
 * meaning field; nothing is saved until the button.
 */
@Composable
fun WordSheet(
    word: String,
    savedWord: SavedWord,
    dictionary: DictionaryLookup?,
    onStatusSelected: (WordStatus) -> Unit,
    onSaveMeaning: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        // Open all the way: half-open, the meaning field was below the fold (in landscape above all).
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
        WordSheetContent(
            word = word,
            savedWord = savedWord,
            dictionary = dictionary,
            onStatusSelected = onStatusSelected,
            onSaveMeaning = onSaveMeaning,
        )
    }
}

@Composable
private fun WordSheetContent(
    word: String,
    savedWord: SavedWord,
    dictionary: DictionaryLookup?,
    onStatusSelected: (WordStatus) -> Unit,
    onSaveMeaning: (String) -> Unit,
) {
    val savedMeaning = savedWord.meaning.orEmpty()
    // A new word starts with its own text (the sheet can switch words without closing).
    var meaning by rememberSaveable(word) { mutableStateOf(savedMeaning) }
    val meaningArea = remember { BringIntoViewRequester() }
    val scope = rememberCoroutineScope()

    Column(
        verticalArrangement = Arrangement.spacedBy(20.dp),
        modifier = Modifier
            // Short screens (landscape, keyboard open): the sheet scrolls instead of cutting the field off.
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
            .imePadding()
            .padding(start = 24.dp, end = 24.dp, bottom = 24.dp),
    ) {
        Text(
            text = word,
            style = MaterialTheme.typography.headlineSmall,
        )

        // Status: two by two, like the website.
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.selectableGroup(),
        ) {
            WordStatus.entries.chunked(2).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    row.forEach { status ->
                        StatusOption(
                            status = status,
                            isSelected = status == savedWord.status,
                            onClick = { onStatusSelected(status) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }

        DictionarySection(
            lookup = dictionary,
            onTranslationClick = { translation ->
                meaning = translation
                // Long entries push the field below the fold: show it, so the tap visibly did something.
                scope.launch { meaningArea.bringIntoView() }
            },
        )

        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.bringIntoViewRequester(meaningArea),
        ) {
            OutlinedTextField(
                value = meaning,
                onValueChange = { if (it.length <= MAX_MEANING_LENGTH) meaning = it },
                label = { Text(stringResource(R.string.word_meaning)) },
                placeholder = { Text(stringResource(R.string.word_meaning_placeholder)) },
                minLines = 2,
                maxLines = 5,
                modifier = Modifier.fillMaxWidth(),
            )
            Button(
                onClick = { onSaveMeaning(meaning) },
                enabled = meaning.trim() != savedMeaning.trim(),
                modifier = Modifier.align(Alignment.End),
            ) {
                Text(stringResource(R.string.word_save_meaning))
            }
        }
    }
}

@Composable
private fun StatusOption(
    status: WordStatus,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = MaterialTheme.shapes.small,
        color = if (isSelected) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 1.dp,
            color = if (isSelected) MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outlineVariant,
        ),
        modifier = modifier.selectable(selected = isSelected, onClick = onClick, role = Role.RadioButton),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
        ) {
            StatusDot(status)
            Text(
                text = stringResource(status.labelRes),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
            )
        }
    }
}


@Preview
@Composable
private fun WordSheetContentPreview() {
    MaterialTheme(colorScheme = ReaderTheme.PAPER.colorScheme(), typography = Typography, shapes = Shapes) {
        Surface(color = MaterialTheme.colorScheme.surfaceContainerLow) {
            WordSheetContent(
                word = "beginning",
                savedWord = SavedWord(WordStatus.FAMILIAR, meaning = "começando"),
                dictionary = DictionaryLookup.Found(
                    listOf(
                        DictionaryEntry(
                            headword = "beginning",
                            senses = listOf(DictionarySense(PartOfSpeech.NOUN, "act of doing that which begins anything", listOf("começo", "início"))),
                        ),
                    ),
                ),
                onStatusSelected = {},
                onSaveMeaning = {},
            )
        }
    }
}

@Preview
@Composable
private fun WordSheetContentNightPreview() {
    MaterialTheme(colorScheme = ReaderTheme.NIGHT.colorScheme(), typography = Typography, shapes = Shapes) {
        Surface(color = MaterialTheme.colorScheme.surfaceContainerLow) {
            WordSheetContent(
                word = "Curiouser",
                savedWord = SavedWord(WordStatus.NEW, meaning = null),
                dictionary = DictionaryLookup.NotInstalled,
                onStatusSelected = {},
                onSaveMeaning = {},
            )
        }
    }
}
