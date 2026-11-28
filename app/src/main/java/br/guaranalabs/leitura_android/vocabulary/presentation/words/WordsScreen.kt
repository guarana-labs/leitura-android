@file:OptIn(ExperimentalMaterial3Api::class)

package br.guaranalabs.leitura_android.vocabulary.presentation.words

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.guaranalabs.leitura_android.R
import br.guaranalabs.leitura_android.core.domain.model.BookLanguage
import br.guaranalabs.leitura_android.core.presentation.components.LanguageFlag
import br.guaranalabs.leitura_android.core.presentation.components.MainNavigationBar
import br.guaranalabs.leitura_android.core.presentation.components.MainTab
import br.guaranalabs.leitura_android.core.presentation.components.SearchField
import br.guaranalabs.leitura_android.ui.theme.LeituraTheme
import br.guaranalabs.leitura_android.vocabulary.domain.model.SavedWord
import br.guaranalabs.leitura_android.vocabulary.domain.model.WordEntry
import br.guaranalabs.leitura_android.vocabulary.domain.model.WordStatus
import br.guaranalabs.leitura_android.vocabulary.presentation.components.StatusDot
import br.guaranalabs.leitura_android.vocabulary.presentation.components.WordSheet
import br.guaranalabs.leitura_android.vocabulary.presentation.components.labelRes
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun WordsScreenRoot(
    onNavigateToSection: (MainTab) -> Unit,
    viewModel: WordsViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    WordsScreen(
        state = state,
        onAction = viewModel::onAction,
        bottomBar = {
            MainNavigationBar(
                selectedTab = MainTab.WORDS,
                onTabSelected = onNavigateToSection,
            )
        },
    )
}

/** "Palavras": the words marked while reading, to filter by status, search and edit. */
@Composable
fun WordsScreen(
    state: WordsState,
    onAction: (WordsAction) -> Unit,
    modifier: Modifier = Modifier,
    bottomBar: @Composable () -> Unit = {},
) {
    Scaffold(
        topBar = {
            Column(modifier = Modifier.background(MaterialTheme.colorScheme.surface)) {
                TopAppBar(
                    title = {
                        Text(
                            text = stringResource(R.string.words_title),
                            style = MaterialTheme.typography.headlineMedium,
                        )
                    },
                )
                if (state.words.isNotEmpty()) {
                    SearchField(
                        query = state.searchQuery,
                        onQueryChange = { onAction(WordsAction.OnSearchQueryChanged(it)) },
                        placeholder = stringResource(R.string.words_search_placeholder),
                        modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 8.dp),
                    )
                    StatusFilters(
                        selected = state.statusFilter,
                        total = state.words.size,
                        countByStatus = state.countByStatus,
                        onSelect = { onAction(WordsAction.OnStatusFilterSelected(it)) },
                    )
                }
            }
        },
        bottomBar = bottomBar,
        modifier = modifier.fillMaxSize(),
    ) { innerPadding ->
        val words = state.visibleWords
        when {
            state.isLoading -> Box(Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }

            state.words.isEmpty() -> EmptyWords(Modifier.fillMaxSize().padding(innerPadding))

            words.isEmpty() -> Box(Modifier.fillMaxSize().padding(innerPadding)) {
                Text(
                    text = stringResource(R.string.words_none_found),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 48.dp),
                )
            }

            else -> LazyColumn(
                contentPadding = innerPadding,
                modifier = Modifier.fillMaxSize(),
            ) {
                items(words, key = { "${it.language.code}:${it.word}" }) { entry ->
                    WordRow(
                        entry = entry,
                        showLanguage = state.showsLanguages,
                        onClick = { onAction(WordsAction.OnWordClicked(entry)) },
                        modifier = Modifier.animateItem(),
                    )
                    HorizontalDivider()
                }
            }
        }
    }

    val selected = state.selectedWord
    val selectedSaved = state.selectedSavedWord
    if (selected != null && selectedSaved != null) {
        WordSheet(
            word = selected.word,
            savedWord = selectedSaved,
            dictionary = state.dictionaryLookup,
            onStatusSelected = { onAction(WordsAction.OnWordStatusSelected(it)) },
            onSaveMeaning = { onAction(WordsAction.OnWordMeaningSaved(it)) },
            onDismiss = { onAction(WordsAction.OnDismissWord) },
        )
    }
}

/** "Todas" plus one chip per status, each with how many words have it. */
@Composable
private fun StatusFilters(
    selected: WordStatus?,
    total: Int,
    countByStatus: Map<WordStatus, Int>,
    onSelect: (WordStatus?) -> Unit,
) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(horizontal = 16.dp),
        modifier = Modifier.padding(bottom = 8.dp),
    ) {
        item {
            FilterChip(
                selected = selected == null,
                onClick = { onSelect(null) },
                label = { Text("${stringResource(R.string.words_filter_all)}  $total") },
            )
        }
        items(WordStatus.entries) { status ->
            FilterChip(
                selected = selected == status,
                onClick = { onSelect(if (selected == status) null else status) },
                leadingIcon = { StatusDot(status, size = 8.dp) },
                label = { Text("${stringResource(status.labelRes)}  ${countByStatus[status] ?: 0}") },
            )
        }
    }
}

@Composable
private fun WordRow(
    entry: WordEntry,
    showLanguage: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ListItem(
        headlineContent = {
            Text(
                text = entry.word,
                style = MaterialTheme.typography.titleMedium,
            )
        },
        supportingContent = entry.saved.meaning?.let { meaning ->
            {
                Text(
                    text = meaning,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        },
        leadingContent = { StatusDot(entry.saved.status) },
        trailingContent = if (showLanguage) {
            { LanguageFlag(entry.language, Modifier.size(18.dp)) }
        } else {
            null
        },
        colors = ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = modifier.clickable(onClick = onClick),
    )
}

@Composable
private fun EmptyWords(modifier: Modifier = Modifier) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier.padding(horizontal = 32.dp),
    ) {
        Icon(
            painter = painterResource(R.drawable.dictionary),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(48.dp),
        )
        Text(
            text = stringResource(R.string.words_empty_title),
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 16.dp),
        )
        Text(
            text = stringResource(R.string.words_empty_description),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 8.dp),
        )
    }
}

private val previewWords = listOf(
    WordEntry(BookLanguage.EN, "rabbit-hole", SavedWord(WordStatus.FAMILIAR, "toca do coelho"), 6),
    WordEntry(BookLanguage.EN, "curiouser", SavedWord(WordStatus.NEW, "mais curioso (forma errada, de propósito)"), 5),
    WordEntry(BookLanguage.EN, "beginning", SavedWord(WordStatus.LEARNED, "começando"), 4),
    WordEntry(BookLanguage.EN, "pillion", SavedWord(WordStatus.FAMILIAR, null), 3),
    WordEntry(BookLanguage.EN, "alice", SavedWord(WordStatus.IGNORED, null), 2),
    WordEntry(BookLanguage.EN, "rebuked", SavedWord(WordStatus.NEW, "repreendido"), 1),
)

@PreviewLightDark
@Composable
private fun WordsScreenPreview() {
    LeituraTheme {
        WordsScreen(
            state = WordsState(isLoading = false, words = previewWords),
            onAction = {},
            bottomBar = { MainNavigationBar(selectedTab = MainTab.WORDS, onTabSelected = {}) },
        )
    }
}

@PreviewLightDark
@Composable
private fun WordsScreenFilteredPreview() {
    LeituraTheme {
        WordsScreen(
            state = WordsState(isLoading = false, words = previewWords, statusFilter = WordStatus.FAMILIAR),
            onAction = {},
            bottomBar = { MainNavigationBar(selectedTab = MainTab.WORDS, onTabSelected = {}) },
        )
    }
}

@PreviewLightDark
@Composable
private fun WordsScreenEmptyPreview() {
    LeituraTheme {
        WordsScreen(
            state = WordsState(isLoading = false),
            onAction = {},
            bottomBar = { MainNavigationBar(selectedTab = MainTab.WORDS, onTabSelected = {}) },
        )
    }
}
