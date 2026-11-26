package br.guaranalabs.leitura_android.import_book.presentation.import_book.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import br.guaranalabs.leitura_android.R
import br.guaranalabs.leitura_android.core.presentation.util.formatNumber
import br.guaranalabs.leitura_android.import_book.domain.MAX_WORDS_PER_PAGE
import br.guaranalabs.leitura_android.import_book.domain.MIN_WORDS_PER_PAGE
import br.guaranalabs.leitura_android.ui.theme.LeituraTheme

/** − 400 + : big touch targets instead of typing a number. */
@Composable
fun WordsPerPageStepper(
    wordsPerPage: Int,
    canDecrease: Boolean,
    canIncrease: Boolean,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier) {
        Text(
            text = stringResource(R.string.import_words_per_page),
            style = MaterialTheme.typography.titleSmall,
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(vertical = 8.dp),
        ) {
            FilledTonalIconButton(onClick = onDecrease, enabled = canDecrease) {
                Icon(painterResource(R.drawable.remove), stringResource(R.string.import_decrease_words))
            }
            Text(
                text = formatNumber(wordsPerPage),
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center,
                modifier = Modifier.widthIn(min = 88.dp),
            )
            FilledTonalIconButton(onClick = onIncrease, enabled = canIncrease) {
                Icon(painterResource(R.drawable.add), stringResource(R.string.import_increase_words))
            }
        }
        Text(
            text = stringResource(R.string.import_words_per_page_hint, MIN_WORDS_PER_PAGE, MAX_WORDS_PER_PAGE),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@PreviewLightDark
@Composable
private fun WordsPerPageStepperPreview() {
    LeituraTheme {
        Surface {
            WordsPerPageStepper(
                wordsPerPage = 400,
                canDecrease = true,
                canIncrease = true,
                onDecrease = {},
                onIncrease = {},
                modifier = Modifier.padding(16.dp),
            )
        }
    }
}
