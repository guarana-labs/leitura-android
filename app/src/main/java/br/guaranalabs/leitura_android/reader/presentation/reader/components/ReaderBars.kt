@file:OptIn(ExperimentalLayoutApi::class)

package br.guaranalabs.leitura_android.reader.presentation.reader.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsIgnoringVisibility
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsIgnoringVisibility
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import br.guaranalabs.leitura_android.R
import br.guaranalabs.leitura_android.reader.domain.model.ReaderTheme
import br.guaranalabs.leitura_android.reader.presentation.util.colorScheme
import br.guaranalabs.leitura_android.ui.theme.Shapes
import br.guaranalabs.leitura_android.ui.theme.Typography
import kotlin.math.roundToInt

/** Back to the book, the title, the index and the reading settings. */
@Composable
fun ReaderTopBar(
    bookTitle: String,
    onBackClick: () -> Unit,
    onIndexClick: () -> Unit,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = modifier.fillMaxWidth(),
    ) {
        Column {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    // Ignoring visibility: the bar keeps its height while the status bar hides and shows.
                    .windowInsetsPadding(WindowInsets.statusBarsIgnoringVisibility)
                    .height(64.dp)
                    .padding(horizontal = 4.dp),
            ) {
                IconButton(onClick = onBackClick) {
                    Icon(painterResource(R.drawable.arrow_back), stringResource(R.string.reader_back))
                }
                Text(
                    text = bookTitle,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 8.dp),
                )
                IconButton(onClick = onIndexClick) {
                    Icon(painterResource(R.drawable.toc), stringResource(R.string.book_index_title))
                }
                IconButton(onClick = onSettingsClick) {
                    Icon(painterResource(R.drawable.tune), stringResource(R.string.reader_settings))
                }
            }
            HorizontalDivider()
        }
    }
}

/** Where you are in the book, with a slider to jump anywhere. */
@Composable
fun ReaderBottomBar(
    currentPage: Int,
    totalPages: Int,
    progressPercent: Int,
    onJumpToPage: (Int) -> Unit,
    onPreviousClick: () -> Unit,
    onNextClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // While dragging, only the label follows the thumb; the page changes on release.
    var isDragging by remember { mutableStateOf(false) }
    var dragValue by remember { mutableFloatStateOf(currentPage.toFloat()) }
    val shownPage = if (isDragging) dragValue.roundToInt() else currentPage

    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(Modifier.windowInsetsPadding(WindowInsets.navigationBarsIgnoringVisibility)) {
            HorizontalDivider()
            Text(
                text = "${stringResource(R.string.page_of, shownPage, totalPages)} · $progressPercent%",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(top = 12.dp),
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp),
            ) {
                IconButton(onClick = onPreviousClick, enabled = currentPage > 1) {
                    Icon(painterResource(R.drawable.chevron_left), stringResource(R.string.reader_previous))
                }
                if (totalPages > 1) {
                    Slider(
                        value = if (isDragging) dragValue else currentPage.toFloat(),
                        onValueChange = {
                            isDragging = true
                            dragValue = it
                        },
                        onValueChangeFinished = {
                            isDragging = false
                            onJumpToPage(dragValue.roundToInt())
                        },
                        valueRange = 1f..totalPages.toFloat(),
                        modifier = Modifier.weight(1f),
                    )
                } else {
                    Spacer(Modifier.weight(1f))
                }
                IconButton(onClick = onNextClick, enabled = currentPage < totalPages) {
                    Icon(painterResource(R.drawable.chevron_right), stringResource(R.string.reader_next))
                }
            }
        }
    }
}

@Preview
@Composable
private fun ReaderBarsPreview() {
    MaterialTheme(colorScheme = ReaderTheme.PAPER.colorScheme(), typography = Typography, shapes = Shapes) {
        Column {
            ReaderTopBar(bookTitle = "Alice's Adventures in Wonderland", onBackClick = {}, onIndexClick = {}, onSettingsClick = {})
            ReaderBottomBar(
                currentPage = 12,
                totalPages = 68,
                progressPercent = 18,
                onJumpToPage = {},
                onPreviousClick = {},
                onNextClick = {},
                modifier = Modifier.padding(top = 24.dp),
            )
        }
    }
}
