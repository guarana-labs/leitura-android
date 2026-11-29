@file:OptIn(ExperimentalMaterial3Api::class)

package br.guaranalabs.leitura_android.library.presentation.book_detail

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.guaranalabs.leitura_android.R
import br.guaranalabs.leitura_android.core.data.mock.MockBooks
import br.guaranalabs.leitura_android.core.domain.model.Book
import br.guaranalabs.leitura_android.core.presentation.components.BookCover
import br.guaranalabs.leitura_android.core.presentation.components.DeleteBookDialog
import br.guaranalabs.leitura_android.core.presentation.components.PageIndexItem
import br.guaranalabs.leitura_android.core.presentation.util.ObserveAsEvents
import br.guaranalabs.leitura_android.core.presentation.util.formatDate
import br.guaranalabs.leitura_android.core.presentation.util.formatNumber
import br.guaranalabs.leitura_android.library.presentation.book_detail.components.BookStatTiles
import br.guaranalabs.leitura_android.library.presentation.book_detail.components.ExpandableText
import br.guaranalabs.leitura_android.library.presentation.book_detail.components.HighlightItem
import br.guaranalabs.leitura_android.ui.theme.LeituraTheme
import org.koin.compose.viewmodel.koinViewModel

/** Material's small top app bar height; the list starts below it. */
private val TopBarHeight = 64.dp

/** Share of the row the cover takes; the language/pages/progress tiles take the rest. */
private const val CoverWidthFraction = 0.58f
private val CoverTileGap = 12.dp

@Composable
fun BookDetailScreenRoot(
    onNavigateBack: () -> Unit,
    onNavigateToReader: (bookId: String, pageNumber: Int) -> Unit,
    onNavigateToEditBook: (bookId: String) -> Unit,
    viewModel: BookDetailViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    ObserveAsEvents(viewModel.events) { event ->
        when (event) {
            BookDetailEvent.NavigateBack -> onNavigateBack()
            is BookDetailEvent.Navigate2Reader -> onNavigateToReader(event.bookId, event.pageNumber)
            is BookDetailEvent.Navigate2EditBook -> onNavigateToEditBook(event.bookId)
        }
    }

    BookDetailScreen(
        state = state,
        onAction = viewModel::onAction,
    )
}

@Composable
fun BookDetailScreen(
    state: BookDetailState,
    onAction: (BookDetailAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val listState = rememberLazyListState()
    // Once the title, cover and tiles scroll away, the top bar shows the title.
    val isHeaderGone by remember { derivedStateOf { listState.firstVisibleItemIndex > 0 } }
    val book = state.book
    val systemBars = WindowInsets.systemBars.asPaddingValues()

    // A Surface (not just a background) so texts without an explicit colour get the theme's onSurface.
    Surface(
        color = MaterialTheme.colorScheme.surface,
        modifier = modifier.fillMaxSize(),
    ) {
        Box(Modifier.fillMaxSize()) {
            when {
                state.isLoading -> CircularProgressIndicator(Modifier.align(Alignment.Center))

                book == null -> Text(
                    text = stringResource(R.string.book_not_found),
                    modifier = Modifier.align(Alignment.Center),
                )

                else -> {
                    LazyColumn(
                        state = listState,
                        // Starts below the top bar, which is drawn over the list.
                        contentPadding = PaddingValues(
                            top = systemBars.calculateTopPadding() + TopBarHeight,
                            bottom = systemBars.calculateBottomPadding(),
                        ),
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        item(key = "info") {
                            BookInfo(
                                book = book,
                                onReadClick = { onAction(BookDetailAction.OnReadClicked) },
                                modifier = Modifier.padding(horizontal = 16.dp),
                            )
                        }

                        item(key = "tabs") {
                            BookDetailTabs(
                                selectedTab = state.selectedTab,
                                onTabSelected = { onAction(BookDetailAction.OnTabSelected(it)) },
                                modifier = Modifier.padding(top = 24.dp),
                            )
                        }

                        when (state.selectedTab) {
                            BookDetailTab.ABOUT -> item(key = "about") {
                                BookAbout(book = book, modifier = Modifier.padding(16.dp))
                            }

                            BookDetailTab.INDEX -> items(state.pages, key = { it.pageNumber }) { page ->
                                PageIndexItem(
                                    page = page,
                                    isCurrent = page.pageNumber == book.currentPage,
                                    onClick = { onAction(BookDetailAction.OnPageClicked(page.pageNumber)) },
                                )
                                HorizontalDivider()
                            }

                            BookDetailTab.HIGHLIGHTS -> if (state.highlights.isEmpty()) {
                                item(key = "highlights-empty") {
                                    Text(
                                        text = stringResource(R.string.book_highlights_empty),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 24.dp),
                                    )
                                }
                            } else {
                                items(state.highlights, key = { it.id }) { highlight ->
                                    HighlightItem(
                                        highlight = highlight,
                                        onClick = { onAction(BookDetailAction.OnHighlightClicked(highlight.location.pageNumber)) },
                                        onDelete = { onAction(BookDetailAction.OnDeleteHighlight(highlight.id)) },
                                        modifier = Modifier.animateItem(),
                                    )
                                    HorizontalDivider()
                                }
                            }
                        }
                    }
                }
            }

            BookDetailTopBar(
                title = book?.title.takeIf { isHeaderGone },
                showActions = book != null,
                onAction = onAction,
            )
        }
    }

    if (state.showDeleteDialog && state.book != null) {
        DeleteBookDialog(
            bookTitle = state.book.title,
            onConfirm = { onAction(BookDetailAction.OnConfirmDelete) },
            onDismiss = { onAction(BookDetailAction.OnDismissDelete) },
        )
    }
}

/** Back, edit and more; shows the book title once the one in the page scrolls away. */
@Composable
private fun BookDetailTopBar(
    title: String?,
    showActions: Boolean,
    onAction: (BookDetailAction) -> Unit,
) {
    var isMenuOpen by remember { mutableStateOf(false) }

    TopAppBar(
        title = {
            AnimatedVisibility(visible = title != null, enter = fadeIn(), exit = fadeOut()) {
                Text(
                    text = title.orEmpty(),
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        },
        navigationIcon = {
            IconButton(onClick = { onAction(BookDetailAction.OnBackClicked) }) {
                Icon(painterResource(R.drawable.arrow_back), stringResource(R.string.common_back))
            }
        },
        actions = {
            if (showActions) {
                IconButton(onClick = { onAction(BookDetailAction.OnEditClicked) }) {
                    Icon(painterResource(R.drawable.edit), stringResource(R.string.book_action_edit))
                }
                Box {
                    IconButton(onClick = { isMenuOpen = true }) {
                        Icon(painterResource(R.drawable.more_vert), stringResource(R.string.common_more_options))
                    }
                    DropdownMenu(expanded = isMenuOpen, onDismissRequest = { isMenuOpen = false }) {
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = stringResource(R.string.book_action_delete),
                                    color = MaterialTheme.colorScheme.error,
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    painter = painterResource(R.drawable.delete),
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error,
                                )
                            },
                            onClick = {
                                isMenuOpen = false
                                onAction(BookDetailAction.OnDeleteClicked)
                            },
                        )
                    }
                }
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface,
            titleContentColor = MaterialTheme.colorScheme.onSurface,
            navigationIconContentColor = MaterialTheme.colorScheme.onSurface,
            actionIconContentColor = MaterialTheme.colorScheme.onSurface,
        ),
    )
}

/** Title and author, the cover with the language/pages/progress tiles beside it, and the "read" button. */
@Composable
private fun BookInfo(
    book: Book,
    onReadClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier) {
        Text(
            text = book.title,
            style = MaterialTheme.typography.headlineSmall,
        )
        Text(
            text = book.author ?: stringResource(R.string.common_unknown_author),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 4.dp),
        )

        BoxWithConstraints(
            Modifier
                .padding(top = 20.dp)
                .fillMaxWidth(),
        ) {
            // The cover keeps its 2:3 shape; the tiles take the rest of the width and its height.
            val coverWidth = (maxWidth - CoverTileGap) * CoverWidthFraction
            Row(horizontalArrangement = Arrangement.spacedBy(CoverTileGap)) {
                BookCover(
                    title = book.title,
                    author = book.author,
                    coverPath = book.coverPath,
                    modifier = Modifier.width(coverWidth),
                )
                BookStatTiles(
                    book = book,
                    modifier = Modifier
                        .weight(1f)
                        .height(coverWidth * 1.5f),
                )
            }
        }

        val currentPage = book.currentPage
        Button(
            onClick = onReadClick,
            modifier = Modifier
                .padding(top = 24.dp)
                .fillMaxWidth()
                .heightIn(min = 56.dp),
        ) {
            Icon(
                painter = painterResource(R.drawable.book),
                contentDescription = null,
                modifier = Modifier.padding(end = 12.dp),
            )
            Column {
                Text(stringResource(if (book.isStarted) R.string.book_action_continue else R.string.book_action_start))
                if (currentPage != null && currentPage != book.totalPages) {
                    Text(
                        text = stringResource(R.string.page_of, currentPage, book.totalPages),
                        style = MaterialTheme.typography.labelSmall,
                        color = LocalContentColor.current.copy(alpha = 0.7f),
                    )
                }
            }
        }
    }
}

@Composable
private fun BookDetailTabs(
    selectedTab: BookDetailTab,
    onTabSelected: (BookDetailTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    PrimaryTabRow(
        selectedTabIndex = selectedTab.ordinal,
        containerColor = MaterialTheme.colorScheme.surface,
        modifier = modifier,
    ) {
        BookDetailTab.entries.forEach { tab ->
            Tab(
                selected = tab == selectedTab,
                onClick = { onTabSelected(tab) },
                text = {
                    Text(
                        stringResource(
                            when (tab) {
                                BookDetailTab.ABOUT -> R.string.book_tab_about
                                BookDetailTab.INDEX -> R.string.book_index_title
                                BookDetailTab.HIGHLIGHTS -> R.string.book_tab_highlights
                            },
                        ),
                    )
                },
            )
        }
    }
}

/** The "Sobre" tab: description and the smaller facts. */
@Composable
private fun BookAbout(
    book: Book,
    modifier: Modifier = Modifier,
) {
    Column(modifier) {
        Text(
            text = stringResource(R.string.book_description),
            style = MaterialTheme.typography.titleSmall,
        )
        Spacer(Modifier.height(8.dp))
        if (book.description.isNullOrBlank()) {
            Text(
                text = stringResource(R.string.book_no_description),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            ExpandableText(text = book.description)
        }

        Spacer(Modifier.height(20.dp))
        Text(
            text = listOf(
                pluralStringResource(R.plurals.book_words, book.totalWords, formatNumber(book.totalWords)),
                stringResource(R.string.book_added_at, formatDate(book.createdAt)),
            ).joinToString(" · "),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@PreviewLightDark
@Composable
private fun BookDetailScreenPreview() {
    LeituraTheme {
        BookDetailScreen(
            state = BookDetailState(
                book = MockBooks.book,
                pages = MockBooks.pageSummariesFor(MockBooks.book),
                isLoading = false,
            ),
            onAction = {},
        )
    }
}

@PreviewLightDark
@Composable
private fun BookDetailScreenIndexPreview() {
    LeituraTheme {
        BookDetailScreen(
            state = BookDetailState(
                book = MockBooks.book,
                pages = MockBooks.pageSummariesFor(MockBooks.book),
                isLoading = false,
                selectedTab = BookDetailTab.INDEX,
            ),
            onAction = {},
        )
    }
}

@PreviewLightDark
@Composable
private fun BookDetailScreenNotStartedPreview() {
    val book = MockBooks.books.first { !it.isStarted }
    LeituraTheme {
        BookDetailScreen(
            state = BookDetailState(
                book = book,
                pages = MockBooks.pageSummariesFor(book),
                isLoading = false,
            ),
            onAction = {},
        )
    }
}
