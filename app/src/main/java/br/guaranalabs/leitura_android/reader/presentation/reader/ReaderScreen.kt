@file:OptIn(ExperimentalLayoutApi::class)

package br.guaranalabs.leitura_android.reader.presentation.reader

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.systemBarsIgnoringVisibility
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.guaranalabs.leitura_android.core.data.mock.MockBooks
import br.guaranalabs.leitura_android.core.presentation.util.ObserveAsEvents
import br.guaranalabs.leitura_android.highlights.presentation.components.HighlightPreviewSheet
import br.guaranalabs.leitura_android.highlights.presentation.components.HighlightSheet
import br.guaranalabs.leitura_android.highlights.presentation.components.SelectionMenu
import android.content.ClipData
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.LocalClipboard
import kotlinx.coroutines.launch
import br.guaranalabs.leitura_android.reader.presentation.util.fontFamily
import br.guaranalabs.leitura_android.reader.domain.model.ReaderLineSpacing
import br.guaranalabs.leitura_android.reader.domain.model.ReaderMargin
import br.guaranalabs.leitura_android.reader.domain.model.ReaderThemeMode
import br.guaranalabs.leitura_android.reader.presentation.reader.components.KeepScreenOnEffect
import br.guaranalabs.leitura_android.reader.presentation.reader.components.ReaderBottomBar
import br.guaranalabs.leitura_android.reader.presentation.reader.components.ReaderIndexSheet
import br.guaranalabs.leitura_android.reader.presentation.reader.components.ReaderPageContent
import br.guaranalabs.leitura_android.reader.presentation.reader.components.ReaderSettingsSheet
import br.guaranalabs.leitura_android.reader.presentation.reader.components.ReaderTopBar
import br.guaranalabs.leitura_android.reader.presentation.reader.components.SystemBarsEffect
import br.guaranalabs.leitura_android.vocabulary.presentation.components.WordSheet
import br.guaranalabs.leitura_android.reader.presentation.util.WordHighlightColors
import br.guaranalabs.leitura_android.reader.presentation.util.colorScheme
import br.guaranalabs.leitura_android.reader.presentation.util.wordColors
import br.guaranalabs.leitura_android.ui.theme.LeituraTheme
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun ReaderScreenRoot(
    onNavigateBack: () -> Unit,
    viewModel: ReaderViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    ObserveAsEvents(viewModel.events) { event ->
        when (event) {
            ReaderEvent.NavigateBack -> onNavigateBack()
        }
    }

    ReaderScreen(
        state = state,
        onAction = viewModel::onAction,
    )
}

/**
 * Swipe (or tap the edges) to turn the page, tap the middle to show or hide the bars.
 * The whole screen, sheets included, takes the reader theme's colours.
 */
@Composable
fun ReaderScreen(
    state: ReaderState,
    onAction: (ReaderAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val theme = state.themeMode.resolve(isSystemDark = isSystemInDarkTheme())

    MaterialTheme(colorScheme = theme.colorScheme()) {
        SystemBarsEffect(isVisible = state.isOverlayVisible, isDarkTheme = theme.isDark)
        KeepScreenOnEffect()

        Box(
            modifier = modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
        ) {
            if (state.isLoading) {
                CircularProgressIndicator(Modifier.align(Alignment.Center))
            } else if (state.pages.isNotEmpty()) {
                ReaderPager(state = state, wordColors = theme.wordColors, onAction = onAction)
            }

            AnimatedVisibility(
                visible = state.isOverlayVisible && !state.isLoading,
                enter = slideInVertically { -it } + fadeIn(),
                exit = slideOutVertically { -it } + fadeOut(),
                modifier = Modifier.align(Alignment.TopCenter),
            ) {
                ReaderTopBar(
                    bookTitle = state.bookTitle,
                    onBackClick = { onAction(ReaderAction.OnBackClicked) },
                    onIndexClick = { onAction(ReaderAction.OnIndexClicked) },
                    onSettingsClick = { onAction(ReaderAction.OnSettingsClicked) },
                )
            }

            AnimatedVisibility(
                visible = state.isOverlayVisible && !state.isLoading,
                enter = slideInVertically { it } + fadeIn(),
                exit = slideOutVertically { it } + fadeOut(),
                modifier = Modifier.align(Alignment.BottomCenter),
            ) {
                ReaderBottomBar(
                    currentPage = state.currentPage,
                    totalPages = state.totalPages,
                    progressPercent = state.progressPercent,
                    onJumpToPage = { onAction(ReaderAction.OnJumpToPage(it)) },
                    onPreviousClick = { onAction(ReaderAction.OnJumpToPage(state.currentPage - 1)) },
                    onNextClick = { onAction(ReaderAction.OnJumpToPage(state.currentPage + 1)) },
                )
            }
        }

        if (state.showSettingsSheet) {
            ReaderSettingsSheet(state = state, onAction = onAction)
        }

        if (state.showIndexSheet) {
            ReaderIndexSheet(
                bookTitle = state.bookTitle,
                pages = state.pageSummaries,
                currentPage = state.currentPage,
                onPageClick = { onAction(ReaderAction.OnJumpToPage(it)) },
                onDismiss = { onAction(ReaderAction.OnDismissIndex) },
            )
        }

        state.selectedWord?.let { word ->
            WordSheet(
                word = word.text,
                savedWord = state.selectedSavedWord,
                dictionary = state.dictionaryLookup,
                onStatusSelected = { onAction(ReaderAction.OnWordStatusSelected(it)) },
                onSaveMeaning = { onAction(ReaderAction.OnWordMeaningSaved(it)) },
                onDismiss = { onAction(ReaderAction.OnDismissWord) },
            )
        }

        state.openHighlight?.let { highlight ->
            HighlightSheet(
                text = highlight.text,
                author = state.bookAuthor,
                bookTitle = state.bookTitle,
                fontFamily = state.font.fontFamily,
                onDelete = { onAction(ReaderAction.OnDeleteHighlight) },
                onDismiss = { onAction(ReaderAction.OnDismissHighlight) },
            )
        }

        val selection = state.selection
        if (state.showHighlightPreview && selection != null) {
            HighlightPreviewSheet(
                text = selection.text,
                author = state.bookAuthor,
                bookTitle = state.bookTitle,
                fontFamily = state.font.fontFamily,
                onSave = { onAction(ReaderAction.OnSaveSelection) },
                onDismiss = { onAction(ReaderAction.OnDismissHighlightPreview) },
            )
        }
    }
}

@Composable
private fun ReaderPager(
    state: ReaderState,
    wordColors: WordHighlightColors,
    onAction: (ReaderAction) -> Unit,
) {
    val pagerState = rememberPagerState(initialPage = state.currentPage - 1) { state.totalPages }
    val currentOnAction by rememberUpdatedState(onAction)

    // Pager → ViewModel: report the page once a swipe settles.
    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.settledPage }.collect { index ->
            currentOnAction(ReaderAction.OnPageSettled(index + 1))
        }
    }

    // ViewModel → pager: jumps from the slider, the index or the arrows.
    LaunchedEffect(state.currentPage) {
        val target = state.currentPage - 1
        if (pagerState.settledPage != target) pagerState.animateScrollToPage(target)
    }

    // Constant padding: the text doesn't jump when the system bars hide and show.
    val contentPadding = WindowInsets.systemBarsIgnoringVisibility.asPaddingValues()

    HorizontalPager(
        state = pagerState,
        beyondViewportPageCount = 1,
        key = { index -> state.pages[index].pageNumber },
        modifier = Modifier.fillMaxSize(),
    ) { index ->
        val page = state.pages[index]
        ReaderPageContent(
            page = page,
            isLastPage = index == state.pages.lastIndex,
            fontSize = state.fontSize,
            font = state.font,
            lineSpacing = state.lineSpacing,
            margin = state.margin,
            contentPadding = contentPadding,
            // Pages turn by swiping; a tap on a word opens it, anywhere else shows or hides the bars.
            onTap = { onAction(ReaderAction.OnPageTapped) },
            wordProfile = state.wordProfile,
            words = state.words,
            selectedWordKey = state.selectedWord?.key,
            wordColors = wordColors,
            onWordClick = { onAction(ReaderAction.OnWordClicked(it)) },
            highlights = state.highlightsByPage[page.pageNumber].orEmpty(),
            selection = state.selection?.location?.takeIf { it.pageNumber == page.pageNumber },
            // The quote card is open over the selection: no menu meanwhile.
            isSelectionMenuVisible = !state.showHighlightPreview,
            selectionMenu = {
                val clipboard = LocalClipboard.current
                val scope = rememberCoroutineScope()
                SelectionMenu(
                    onCopy = {
                        val text = state.selection?.text.orEmpty()
                        scope.launch { clipboard.setClipEntry(ClipEntry(ClipData.newPlainText(text, text))) }
                        onAction(ReaderAction.OnClearSelection)
                    },
                    onHighlight = { onAction(ReaderAction.OnHighlightSelectionClicked) },
                )
            },
            onSelectionChange = { paragraphIndex, range ->
                onAction(ReaderAction.OnSelectionChanged(page.pageNumber, paragraphIndex, range))
            },
            onHighlightPressed = { onAction(ReaderAction.OnHighlightPressed(it)) },
        )
    }
}

@Preview
@Composable
private fun ReaderScreenPreview() {
    val book = MockBooks.book
    ReaderPreview(
        state = ReaderState(
            isLoading = false,
            bookTitle = book.title,
            pages = MockBooks.pagesFor(book),
            pageSummaries = MockBooks.pageSummariesFor(book),
            currentPage = 12,
        ),
        onAction = {},
    )
}

/** In the app the reader sits inside LeituraTheme (fonts and shapes); previews need it too. */
@Composable
private fun ReaderPreview(state: ReaderState, onAction: (ReaderAction) -> Unit) {
    LeituraTheme {
        ReaderScreen(state = state, onAction = onAction)
    }
}

@Preview
@Composable
private fun ReaderScreenSepiaPreview() {
    val book = MockBooks.books[1]
    ReaderPreview(
        state = ReaderState(
            isLoading = false,
            bookTitle = book.title,
            pages = MockBooks.pagesFor(book),
            currentPage = 48,
            isOverlayVisible = false,
            themeMode = ReaderThemeMode.SEPIA,
            lineSpacing = ReaderLineSpacing.RELAXED,
            margin = ReaderMargin.WIDE,
        ),
        onAction = {},
    )
}

@Preview
@Composable
private fun ReaderScreenNightPreview() {
    val book = MockBooks.books[2]
    ReaderPreview(
        state = ReaderState(
            isLoading = false,
            bookTitle = book.title,
            pages = MockBooks.pagesFor(book),
            currentPage = 1,
            themeMode = ReaderThemeMode.NIGHT,
            fontSizeIndex = 3,
        ),
        onAction = {},
    )
}
