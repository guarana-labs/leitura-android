@file:OptIn(ExperimentalMaterial3Api::class)

package br.guaranalabs.leitura_android.library.presentation.library.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import br.guaranalabs.leitura_android.R
import br.guaranalabs.leitura_android.core.data.mock.MockBooks
import br.guaranalabs.leitura_android.core.domain.model.Book
import br.guaranalabs.leitura_android.core.presentation.components.BookCover
import br.guaranalabs.leitura_android.ui.theme.LeituraTheme

/** Bottom sheet with what can be done with a book: the mobile version of the web's ⋮ menu. */
@Composable
fun BookActionsSheet(
    book: Book,
    onReadClick: () -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
        BookActionsContent(
            book = book,
            onReadClick = onReadClick,
            onEditClick = onEditClick,
            onDeleteClick = onDeleteClick,
        )
    }
}

@Composable
private fun BookActionsContent(
    book: Book,
    onReadClick: () -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit,
) {
    val itemColors = ListItemDefaults.colors(containerColor = Color.Transparent)

    Column(Modifier.navigationBarsPadding()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(start = 24.dp, end = 24.dp, bottom = 16.dp),
        ) {
            BookCover(
                title = book.title,
                author = book.author,
                coverPath = book.coverPath,
                modifier = Modifier.width(40.dp),
            )
            Column(Modifier.padding(start = 16.dp)) {
                Text(
                    text = book.title,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = book.author ?: stringResource(R.string.common_unknown_author),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        HorizontalDivider()
        ListItem(
            headlineContent = {
                Text(stringResource(if (book.isStarted) R.string.book_action_continue else R.string.book_action_start))
            },
            leadingContent = { Icon(painterResource(R.drawable.book), contentDescription = null) },
            colors = itemColors,
            modifier = Modifier.fillMaxWidth().clickableItem(onReadClick),
        )
        ListItem(
            headlineContent = { Text(stringResource(R.string.book_action_edit)) },
            leadingContent = { Icon(painterResource(R.drawable.edit), contentDescription = null) },
            colors = itemColors,
            modifier = Modifier.fillMaxWidth().clickableItem(onEditClick),
        )
        ListItem(
            headlineContent = {
                Text(stringResource(R.string.book_action_delete), color = MaterialTheme.colorScheme.error)
            },
            leadingContent = {
                Icon(
                    painter = painterResource(R.drawable.delete),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                )
            },
            colors = itemColors,
            modifier = Modifier.fillMaxWidth().clickableItem(onDeleteClick),
        )
    }
}

private fun Modifier.clickableItem(onClick: () -> Unit): Modifier = this.clickable(onClick = onClick)

@PreviewLightDark
@Composable
private fun BookActionsContentPreview() {
    LeituraTheme {
        Surface {
            BookActionsContent(book = MockBooks.book, onReadClick = {}, onEditClick = {}, onDeleteClick = {})
        }
    }
}
