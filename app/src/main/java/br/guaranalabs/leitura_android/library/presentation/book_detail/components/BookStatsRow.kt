package br.guaranalabs.leitura_android.library.presentation.book_detail.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import br.guaranalabs.leitura_android.R
import br.guaranalabs.leitura_android.core.data.mock.MockBooks
import br.guaranalabs.leitura_android.core.domain.model.Book
import br.guaranalabs.leitura_android.core.presentation.components.LanguageFlag
import br.guaranalabs.leitura_android.core.presentation.components.label
import br.guaranalabs.leitura_android.core.presentation.util.formatNumber
import br.guaranalabs.leitura_android.ui.theme.LeituraTheme

/** Language, pages and progress side by side, split by thin dividers. */
@Composable
fun BookStatsRow(
    book: Book,
    modifier: Modifier = Modifier,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min),
    ) {
        StatCell(
            text = book.language.label(),
            icon = { LanguageFlag(book.language, Modifier.size(22.dp)) },
            modifier = Modifier.weight(1f),
        )
        StatDivider()
        StatCell(
            text = pluralStringResource(R.plurals.book_pages, book.totalPages, formatNumber(book.totalPages)),
            icon = { Icon(painterResource(R.drawable.book), contentDescription = null, Modifier.size(22.dp)) },
            modifier = Modifier.weight(1f),
        )
        StatDivider()
        StatCell(
            text = when {
                !book.isStarted -> stringResource(R.string.book_progress_not_started)
                book.currentPage == book.totalPages -> stringResource(R.string.book_progress_finished)
                else -> stringResource(R.string.book_progress_read, book.progressPercent)
            },
            icon = {
                CircularProgressIndicator(
                    progress = { book.progressPercent / 100f },
                    strokeWidth = 3.dp,
                    trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                    gapSize = 0.dp,
                    modifier = Modifier.size(20.dp),
                )
            },
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun StatCell(
    text: String,
    icon: @Composable () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier.padding(horizontal = 4.dp, vertical = 4.dp),
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(24.dp)) {
            icon()
        }
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun StatDivider() {
    VerticalDivider(Modifier.fillMaxHeight().padding(vertical = 6.dp))
}

@PreviewLightDark
@Composable
private fun BookStatsRowPreview() {
    LeituraTheme {
        Surface {
            BookStatsRow(book = MockBooks.book, modifier = Modifier.padding(16.dp))
        }
    }
}
