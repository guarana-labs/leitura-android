package br.guaranalabs.leitura_android.library.presentation.book_detail.components

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import br.guaranalabs.leitura_android.R
import br.guaranalabs.leitura_android.core.data.mock.MockBooks
import br.guaranalabs.leitura_android.ui.theme.LeituraTheme

/** Long text cut to a few lines, expanded by tapping it. */
@Composable
fun ExpandableText(
    text: String,
    modifier: Modifier = Modifier,
    collapsedMaxLines: Int = 4,
) {
    var isExpanded by rememberSaveable { mutableStateOf(false) }
    var isOverflowing by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = modifier
            .animateContentSize()
            .clickable(enabled = isOverflowing || isExpanded) { isExpanded = !isExpanded },
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = if (isExpanded) Int.MAX_VALUE else collapsedMaxLines,
            overflow = TextOverflow.Ellipsis,
            onTextLayout = { result -> if (!isExpanded) isOverflowing = result.hasVisualOverflow },
        )
        if (isOverflowing || isExpanded) {
            Text(
                text = stringResource(if (isExpanded) R.string.book_show_less else R.string.book_show_more),
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.padding(top = 4.dp),
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun ExpandableTextPreview() {
    LeituraTheme {
        Surface {
            ExpandableText(
                text = MockBooks.englishParagraphs.joinToString(" "),
                modifier = Modifier.padding(16.dp),
            )
        }
    }
}
