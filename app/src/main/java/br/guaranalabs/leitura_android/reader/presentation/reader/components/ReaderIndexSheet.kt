@file:OptIn(ExperimentalMaterial3Api::class)

package br.guaranalabs.leitura_android.reader.presentation.reader.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import br.guaranalabs.leitura_android.R
import br.guaranalabs.leitura_android.core.domain.model.PageSummary
import br.guaranalabs.leitura_android.core.presentation.components.PageIndexItem

/** The book's index, to jump to another page while reading. Opens scrolled to the current page. */
@Composable
fun ReaderIndexSheet(
    bookTitle: String,
    pages: List<PageSummary>,
    currentPage: Int,
    onPageClick: (Int) -> Unit,
    onDismiss: () -> Unit,
) {
    // A couple of rows above the current page, so it isn't glued to the top.
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = (currentPage - 3).coerceAtLeast(0))

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(Modifier.padding(start = 24.dp, end = 24.dp, bottom = 12.dp)) {
            Text(
                text = stringResource(R.string.book_index_title),
                style = MaterialTheme.typography.titleLarge,
            )
            Text(
                text = bookTitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        HorizontalDivider()
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxWidth(),
        ) {
            items(pages, key = { it.pageNumber }) { page ->
                PageIndexItem(
                    page = page,
                    isCurrent = page.pageNumber == currentPage,
                    onClick = { onPageClick(page.pageNumber) },
                )
                HorizontalDivider()
            }
        }
    }
}
