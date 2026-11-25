package br.guaranalabs.leitura_android.core.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import br.guaranalabs.leitura_android.R
import br.guaranalabs.leitura_android.core.data.mock.MockBooks
import br.guaranalabs.leitura_android.core.domain.model.Book
import br.guaranalabs.leitura_android.ui.theme.LeituraTheme

/** A thin progress bar with the percentage, or "Não iniciado" for books never opened. */
@Composable
fun BookProgress(
    book: Book,
    modifier: Modifier = Modifier,
) {
    if (!book.isStarted) {
        Text(
            text = stringResource(R.string.book_progress_not_started),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = modifier,
        )
        return
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier,
    ) {
        LinearProgressIndicator(
            progress = { book.progressPercent / 100f },
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
            trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
            gapSize = 0.dp,
            drawStopIndicator = {},
            modifier = Modifier.weight(1f),
        )
        Text(
            text = stringResource(R.string.book_progress_percent, book.progressPercent),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.End,
            modifier = Modifier.width(32.dp),
        )
    }
}

@PreviewLightDark
@Composable
private fun BookProgressPreview() {
    LeituraTheme {
        Surface {
            Column(Modifier.padding(16.dp)) {
                MockBooks.books.take(3).forEach { book ->
                    BookProgress(book = book, modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp))
                }
            }
        }
    }
}
