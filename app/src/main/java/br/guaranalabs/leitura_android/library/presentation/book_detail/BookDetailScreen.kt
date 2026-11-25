@file:OptIn(ExperimentalMaterial3Api::class)

package br.guaranalabs.leitura_android.library.presentation.book_detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.guaranalabs.leitura_android.R
import br.guaranalabs.leitura_android.core.data.mock.MockBooks
import br.guaranalabs.leitura_android.core.domain.model.Book
import br.guaranalabs.leitura_android.core.presentation.components.BookCover
import br.guaranalabs.leitura_android.core.presentation.components.BookProgress
import br.guaranalabs.leitura_android.core.presentation.components.DeleteBookDialog
import br.guaranalabs.leitura_android.core.presentation.components.LanguageFlag
import br.guaranalabs.leitura_android.core.presentation.components.PageIndexItem
import br.guaranalabs.leitura_android.core.presentation.components.label
import br.guaranalabs.leitura_android.core.presentation.util.ObserveAsEvents
import br.guaranalabs.leitura_android.core.presentation.util.formatDate
import br.guaranalabs.leitura_android.core.presentation.util.formatNumber
import br.guaranalabs.leitura_android.library.presentation.book_detail.components.ExpandableText
import br.guaranalabs.leitura_android.ui.theme.LeituraTheme
import org.koin.compose.viewmodel.koinViewModel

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
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    var isMenuOpen by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {},
                navigationIcon = {
                    IconButton(onClick = { onAction(BookDetailAction.OnBackClicked) }) {
                        Icon(painterResource(R.drawable.arrow_back), stringResource(R.string.common_back))
                    }
                },
                actions = {
                    if (state.book != null) {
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
                scrollBehavior = scrollBehavior,
            )
        },
        modifier = modifier
            .fillMaxSize()
            .nestedScroll(scrollBehavior.nestedScrollConnection),
    ) { innerPadding ->
        val book = state.book
        when {
            state.isLoading -> Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                CircularProgressIndicator()
            }

            book == null -> Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                Text(stringResource(R.string.book_not_found))
            }

            else -> LazyColumn(
                contentPadding = PaddingValues(
                    top = innerPadding.calculateTopPadding(),
                    bottom = innerPadding.calculateBottomPadding() + 16.dp,
                ),
                modifier = Modifier.fillMaxSize(),
            ) {
                item(key = "header") {
                    BookHeader(
                        book = book,
                        onReadClick = { onAction(BookDetailAction.OnReadClicked) },
                        modifier = Modifier.padding(horizontal = 16.dp),
                    )
                }

                if (!book.description.isNullOrBlank()) {
                    item(key = "description") {
                        Column(Modifier.padding(start = 16.dp, end = 16.dp, top = 24.dp)) {
                            Text(
                                text = stringResource(R.string.book_description),
                                style = MaterialTheme.typography.titleSmall,
                            )
                            Spacer(Modifier.height(8.dp))
                            ExpandableText(text = book.description)
                        }
                    }
                }

                item(key = "index-header") {
                    Row(
                        verticalAlignment = Alignment.Bottom,
                        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 28.dp, bottom = 8.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.book_index_title),
                            style = MaterialTheme.typography.titleSmall,
                            modifier = Modifier.weight(1f),
                        )
                        Text(
                            text = pluralStringResource(R.plurals.book_pages, book.totalPages, formatNumber(book.totalPages)),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    HorizontalDivider()
                }

                items(state.pages, key = { it.pageNumber }) { page ->
                    PageIndexItem(
                        page = page,
                        isCurrent = page.pageNumber == book.currentPage,
                        onClick = { onAction(BookDetailAction.OnPageClicked(page.pageNumber)) },
                    )
                    HorizontalDivider()
                }
            }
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

/** Cover, title, author, facts, progress and the main "read" button. */
@Composable
private fun BookHeader(
    book: Book,
    onReadClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier) {
        Row {
            BookCover(
                title = book.title,
                author = book.author,
                modifier = Modifier.width(116.dp),
            )
            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 16.dp),
            ) {
                Text(
                    text = book.title,
                    style = MaterialTheme.typography.headlineSmall,
                )
                Text(
                    text = book.author ?: stringResource(R.string.common_unknown_author),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    LanguageFlag(book.language, Modifier.size(14.dp))
                    Text(
                        text = book.language.label(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                val facts = listOf(
                    pluralStringResource(R.plurals.book_pages, book.totalPages, formatNumber(book.totalPages)),
                    pluralStringResource(R.plurals.book_words, book.totalWords, formatNumber(book.totalWords)),
                    stringResource(R.string.book_added_at, formatDate(book.createdAt)),
                )
                facts.forEach { fact ->
                    Text(
                        text = fact,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        Spacer(Modifier.height(20.dp))
        BookProgress(book = book, modifier = Modifier.fillMaxWidth())
        if (book.currentPage != null) {
            Text(
                text = if (book.currentPage == book.totalPages) {
                    stringResource(R.string.book_progress_finished)
                } else {
                    stringResource(R.string.page_of, book.currentPage, book.totalPages)
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp),
            )
        }

        Spacer(Modifier.height(16.dp))
        Button(
            onClick = onReadClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
        ) {
            Icon(
                painter = painterResource(R.drawable.book),
                contentDescription = null,
                modifier = Modifier.padding(end = 8.dp),
            )
            Text(stringResource(if (book.isStarted) R.string.book_action_continue else R.string.book_action_start))
        }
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
