package br.guaranalabs.leitura_android.library.presentation.library.components

import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import br.guaranalabs.leitura_android.R
import br.guaranalabs.leitura_android.core.data.mock.MockBooks
import br.guaranalabs.leitura_android.core.domain.model.Book
import br.guaranalabs.leitura_android.core.presentation.components.BookCover
import br.guaranalabs.leitura_android.core.presentation.components.BookProgress
import br.guaranalabs.leitura_android.ui.theme.LeituraTheme

/** A cover with the title, author and progress below. Long press opens the book's actions. */
@Composable
fun LibraryGridItem(
    book: Book,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = LocalHapticFeedback.current

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .combinedClickable(
                onClick = onClick,
                onLongClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    onLongClick()
                },
            )
            .padding(4.dp),
    ) {
        BookCover(
            title = book.title,
            author = book.author,
            coverPath = book.coverPath,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = book.title,
            style = MaterialTheme.typography.titleSmall,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = book.author ?: stringResource(R.string.common_unknown_author),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(6.dp))
        BookProgress(book = book, modifier = Modifier.fillMaxWidth())
    }
}

@PreviewLightDark
@Composable
private fun LibraryGridItemPreview() {
    LeituraTheme {
        Surface {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(12.dp),
            ) {
                MockBooks.books.take(3).forEach { book ->
                    LibraryGridItem(book = book, onClick = {}, onLongClick = {}, modifier = Modifier.width(112.dp))
                }
            }
        }
    }
}
