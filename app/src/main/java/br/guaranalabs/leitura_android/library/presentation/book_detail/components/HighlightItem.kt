package br.guaranalabs.leitura_android.library.presentation.book_detail.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import br.guaranalabs.leitura_android.R
import br.guaranalabs.leitura_android.highlights.domain.model.Highlight
import br.guaranalabs.leitura_android.highlights.domain.model.PassageLocation
import br.guaranalabs.leitura_android.highlights.presentation.components.HighlightMarkColor
import br.guaranalabs.leitura_android.ui.theme.LeituraTheme

/** Long passages are cut in the list; the reader shows them whole. */
private const val MAX_LINES = 6

/**
 * A highlighted passage in the book's "Destaques" tab: the text with a green mark beside it and
 * its page. Tapping opens the reader there; the ⋮ menu removes it.
 */
@Composable
fun HighlightItem(
    highlight: Highlight,
    onClick: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var isMenuOpen by remember { mutableStateOf(false) }

    Row(
        verticalAlignment = Alignment.Top,
        modifier = modifier
            .clickable(onClick = onClick)
            .padding(start = 16.dp, top = 12.dp, bottom = 12.dp, end = 4.dp),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier
                .weight(1f)
                .drawBehind {
                    drawRoundRect(
                        color = HighlightMarkColor,
                        size = Size(3.dp.toPx(), size.height),
                        cornerRadius = CornerRadius(2.dp.toPx()),
                    )
                }
                .padding(start = 14.dp),
        ) {
            Text(
                text = highlight.text,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = MAX_LINES,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = stringResource(R.string.book_highlight_page, highlight.location.pageNumber),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Box {
            IconButton(onClick = { isMenuOpen = true }) {
                Icon(painterResource(R.drawable.more_vert), stringResource(R.string.common_more_options))
            }
            DropdownMenu(expanded = isMenuOpen, onDismissRequest = { isMenuOpen = false }) {
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.highlight_delete), color = MaterialTheme.colorScheme.error) },
                    leadingIcon = {
                        Icon(painterResource(R.drawable.delete), contentDescription = null, tint = MaterialTheme.colorScheme.error)
                    },
                    onClick = {
                        isMenuOpen = false
                        onDelete()
                    },
                )
            }
        }
    }
}
@PreviewLightDark
@Composable
private fun HighlightItemPreview() {
    LeituraTheme {
        Surface {
            HighlightItem(
                highlight = Highlight(
                    id = 1,
                    location = PassageLocation(pageNumber = 12, paragraphIndex = 2, start = 0, end = 80),
                    text = "“I never saw anything like it,” said Alice, and she went on, half to herself.",
                    createdAt = 0,
                ),
                onClick = {},
                onDelete = {},
            )
        }
    }
}
