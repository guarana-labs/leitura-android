@file:OptIn(ExperimentalMaterial3Api::class)

package br.guaranalabs.leitura_android.library.presentation.library

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.guaranalabs.leitura_android.R
import br.guaranalabs.leitura_android.core.data.mock.MockBooks
import br.guaranalabs.leitura_android.core.presentation.components.DeleteBookDialog
import br.guaranalabs.leitura_android.core.presentation.util.ObserveAsEvents
import br.guaranalabs.leitura_android.library.domain.LibraryViewMode
import br.guaranalabs.leitura_android.library.presentation.library.components.BookActionsSheet
import br.guaranalabs.leitura_android.library.presentation.library.components.ContinueReadingCard
import br.guaranalabs.leitura_android.library.presentation.library.components.EmptyLibrary
import br.guaranalabs.leitura_android.library.presentation.library.components.LibraryGridItem
import br.guaranalabs.leitura_android.library.presentation.library.components.LibraryListItem
import br.guaranalabs.leitura_android.library.presentation.library.components.LibrarySkeleton
import br.guaranalabs.leitura_android.core.presentation.components.MainNavigationBar
import br.guaranalabs.leitura_android.core.presentation.components.MainTab
import br.guaranalabs.leitura_android.core.presentation.components.SearchField
import br.guaranalabs.leitura_android.ui.theme.LeituraTheme
import kotlinx.coroutines.launch
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun LibraryScreenRoot(
    onNavigateToBookDetail: (bookId: String) -> Unit,
    onNavigateToReader: (bookId: String, pageNumber: Int) -> Unit,
    onNavigateToEditBook: (bookId: String) -> Unit,
    onNavigateToImportBook: () -> Unit,
    onNavigateToSection: (MainTab) -> Unit,
    viewModel: LibraryViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val resources = LocalResources.current

    ObserveAsEvents(viewModel.events) { event ->
        when (event) {
            is LibraryEvent.Navigate2BookDetail -> onNavigateToBookDetail(event.bookId)
            is LibraryEvent.Navigate2Reader -> onNavigateToReader(event.bookId, event.pageNumber)
            is LibraryEvent.Navigate2EditBook -> onNavigateToEditBook(event.bookId)
            LibraryEvent.Navigate2ImportBook -> onNavigateToImportBook()
            is LibraryEvent.ShowBookDeleted -> scope.launch {
                snackbarHostState.showSnackbar(resources.getString(R.string.library_book_deleted, event.title))
            }
        }
    }

    LibraryScreen(
        state = state,
        onAction = viewModel::onAction,
        snackbarHostState = snackbarHostState,
        bottomBar = {
            MainNavigationBar(
                selectedTab = MainTab.LIBRARY,
                onTabSelected = onNavigateToSection,
            )
        },
    )
}

@Composable
fun LibraryScreen(
    state: LibraryState,
    onAction: (LibraryAction) -> Unit,
    modifier: Modifier = Modifier,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    bottomBar: @Composable () -> Unit = {},
) {
    val gridState = rememberLazyGridState()
    // The FAB shrinks to an icon while scrolling down the library, so it covers fewer books.
    val isFabExpanded by remember { derivedStateOf { gridState.firstVisibleItemIndex == 0 } }

    Scaffold(
        topBar = {
            // Title and the grid/list toggle share one row; the search stays pinned right below them.
            Column(modifier = Modifier.background(MaterialTheme.colorScheme.surface)) {
                TopAppBar(
                    title = {
                        Text(
                            text = stringResource(R.string.library_title),
                            style = MaterialTheme.typography.headlineMedium,
                        )
                    },
                    actions = {
                        if (state.books.isNotEmpty()) {
                            val isGrid = state.viewMode == LibraryViewMode.GRID
                            IconButton(onClick = { onAction(LibraryAction.OnViewModeToggled) }) {
                                Icon(
                                    painter = painterResource(if (isGrid) R.drawable.view_list else R.drawable.grid_view),
                                    contentDescription = stringResource(
                                        if (isGrid) R.string.library_show_list else R.string.library_show_grid,
                                    ),
                                )
                            }
                        }
                    },
                )
                if (state.books.isNotEmpty()) {
                    SearchField(
                        query = state.searchQuery,
                        onQueryChange = { onAction(LibraryAction.OnSearchQueryChanged(it)) },
                        placeholder = stringResource(R.string.library_search_placeholder),
                        modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 8.dp),
                    )
                }
            }
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                text = { Text(stringResource(R.string.library_import_book)) },
                icon = { Icon(painterResource(R.drawable.add), contentDescription = null) },
                onClick = { onAction(LibraryAction.OnImportClicked) },
                expanded = isFabExpanded || state.books.isEmpty(),
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = bottomBar,
        modifier = modifier.fillMaxSize(),
    ) { innerPadding ->
        when {
            state.isLoading -> LibrarySkeleton(
                viewMode = state.viewMode,
                contentPadding = PaddingValues(
                    start = if (state.viewMode == LibraryViewMode.GRID) 12.dp else 0.dp,
                    end = if (state.viewMode == LibraryViewMode.GRID) 12.dp else 0.dp,
                    top = innerPadding.calculateTopPadding(),
                    bottom = innerPadding.calculateBottomPadding(),
                ),
            )

            state.books.isEmpty() -> EmptyLibrary(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            )

            else -> LazyVerticalGrid(
                state = gridState,
                columns = if (state.viewMode == LibraryViewMode.GRID) GridCells.Adaptive(108.dp) else GridCells.Fixed(1),
                horizontalArrangement = Arrangement.spacedBy(if (state.viewMode == LibraryViewMode.GRID) 8.dp else 0.dp),
                verticalArrangement = Arrangement.spacedBy(if (state.viewMode == LibraryViewMode.GRID) 16.dp else 0.dp),
                contentPadding = PaddingValues(
                    start = if (state.viewMode == LibraryViewMode.GRID) 12.dp else 0.dp,
                    end = if (state.viewMode == LibraryViewMode.GRID) 12.dp else 0.dp,
                    top = innerPadding.calculateTopPadding(),
                    // Room for the FAB, so it never covers the last row.
                    bottom = innerPadding.calculateBottomPadding() + 88.dp,
                ),
                modifier = Modifier.fillMaxSize(),
            ) {
                libraryContent(state = state, onAction = onAction)
            }
        }
    }

    state.selectedBook?.let { book ->
        BookActionsSheet(
            book = book,
            onReadClick = { onAction(LibraryAction.OnReadClicked(book)) },
            onEditClick = { onAction(LibraryAction.OnEditClicked(book)) },
            onDeleteClick = { onAction(LibraryAction.OnDeleteClicked(book)) },
            onDismiss = { onAction(LibraryAction.OnDismissBookActions) },
        )
    }

    state.bookToDelete?.let { book ->
        DeleteBookDialog(
            bookTitle = book.title,
            onConfirm = { onAction(LibraryAction.OnConfirmDelete) },
            onDismiss = { onAction(LibraryAction.OnDismissDelete) },
        )
    }
}

private fun LazyGridScope.libraryContent(
    state: LibraryState,
    onAction: (LibraryAction) -> Unit,
) {
    val headerPadding = if (state.viewMode == LibraryViewMode.GRID) {
        Modifier.padding(start = 4.dp, end = 4.dp, top = 8.dp)
    } else {
        Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 8.dp)
    }

    // While searching, only the matching books are shown.
    if (!state.isSearching) state.continueReading?.let { book ->
        item(key = "continue-header", span = { GridItemSpan(maxLineSpan) }) {
            SectionHeader(text = stringResource(R.string.library_continue_reading), modifier = headerPadding)
        }
        item(key = "continue-card", span = { GridItemSpan(maxLineSpan) }) {
            ContinueReadingCard(
                book = book,
                onClick = { onAction(LibraryAction.OnBookClicked(book)) },
                onContinueClick = { onAction(LibraryAction.OnReadClicked(book)) },
                modifier = if (state.viewMode == LibraryViewMode.GRID) {
                    Modifier.padding(horizontal = 4.dp)
                } else {
                    Modifier.padding(horizontal = 16.dp)
                },
            )
        }
    }

    val books = state.visibleBooks

    item(key = "all-header", span = { GridItemSpan(maxLineSpan) }) {
        SectionHeader(
            text = stringResource(if (state.isSearching) R.string.library_search_results else R.string.library_all_books),
            trailing = pluralStringResource(R.plurals.library_book_count, books.size, books.size),
            modifier = headerPadding.padding(top = 8.dp),
        )
    }

    if (books.isEmpty()) {
        item(key = "search-empty", span = { GridItemSpan(maxLineSpan) }) {
            Text(
                text = stringResource(R.string.library_search_empty, state.searchQuery.trim()),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 48.dp),
            )
        }
    }

    items(books, key = { it.id }) { book ->
        when (state.viewMode) {
            LibraryViewMode.GRID -> LibraryGridItem(
                book = book,
                onClick = { onAction(LibraryAction.OnBookClicked(book)) },
                onLongClick = { onAction(LibraryAction.OnBookLongPressed(book)) },
                modifier = Modifier.animateItem(),
            )
            LibraryViewMode.LIST -> LibraryListItem(
                book = book,
                onClick = { onAction(LibraryAction.OnBookClicked(book)) },
                onLongClick = { onAction(LibraryAction.OnBookLongPressed(book)) },
                modifier = Modifier.animateItem(),
            )
        }
    }
}

@Composable
private fun SectionHeader(
    text: String,
    modifier: Modifier = Modifier,
    trailing: String? = null,
) {
    Row(
        verticalAlignment = Alignment.Bottom,
        modifier = modifier,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleSmall,
            modifier = Modifier.weight(1f),
        )
        if (trailing != null) {
            Text(
                text = trailing,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun LibraryScreenGridPreview() {
    LeituraTheme {
        LibraryScreen(
            state = LibraryState(books = MockBooks.books, isLoading = false),
            onAction = {},
        )
    }
}

@PreviewLightDark
@Composable
private fun LibraryScreenListPreview() {
    LeituraTheme {
        LibraryScreen(
            state = LibraryState(books = MockBooks.books, isLoading = false, viewMode = LibraryViewMode.LIST),
            onAction = {},
        )
    }
}

@PreviewLightDark
@Composable
private fun LibraryScreenSearchPreview() {
    LeituraTheme {
        LibraryScreen(
            state = LibraryState(books = MockBooks.books, isLoading = false, searchQuery = "machado"),
            onAction = {},
        )
    }
}

@PreviewLightDark
@Composable
private fun LibraryScreenEmptyPreview() {
    LeituraTheme {
        LibraryScreen(
            state = LibraryState(books = emptyList(), isLoading = false),
            onAction = {},
        )
    }
}
