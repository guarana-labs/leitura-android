package br.guaranalabs.leitura_android.import_book.presentation.import_book.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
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
import br.guaranalabs.leitura_android.import_book.presentation.import_book.ImportError
import br.guaranalabs.leitura_android.ui.theme.LeituraTheme

@Composable
fun ImportSelectContent(
    error: ImportError?,
    onChooseFileClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier.padding(24.dp),
    ) {
        if (error != null) {
            ErrorBanner(
                text = stringResource(error.messageRes()),
                modifier = Modifier.padding(bottom = 32.dp),
            )
        }
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(72.dp)
                .background(MaterialTheme.colorScheme.surfaceContainerHigh, RoundedCornerShape(22.dp)),
        ) {
            Icon(
                painter = painterResource(R.drawable.file_upload),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(32.dp),
            )
        }
        Spacer(Modifier.height(20.dp))
        Text(
            text = stringResource(R.string.import_select_title),
            style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.import_select_description),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(28.dp))
        Button(
            onClick = onChooseFileClick,
            modifier = Modifier.height(52.dp),
        ) {
            Text(stringResource(R.string.import_choose_file))
        }
    }
}

@Composable
fun ErrorBanner(
    text: String,
    modifier: Modifier = Modifier,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.error.copy(alpha = 0.1f), RoundedCornerShape(12.dp))
            .padding(16.dp),
    ) {
        Icon(
            painter = painterResource(R.drawable.error),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.error,
            modifier = Modifier.size(20.dp),
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.error,
        )
    }
}

private fun ImportError.messageRes(): Int = when (this) {
    ImportError.UNSUPPORTED -> R.string.import_error_unsupported
    ImportError.PROTECTED -> R.string.import_error_protected
    ImportError.NO_TEXT -> R.string.import_error_no_text
    ImportError.UNREADABLE -> R.string.import_error_unreadable
}

@PreviewLightDark
@Composable
private fun ImportSelectContentPreview() {
    LeituraTheme {
        Surface {
            ImportSelectContent(error = null, onChooseFileClick = {}, modifier = Modifier.fillMaxSize())
        }
    }
}

@PreviewLightDark
@Composable
private fun ImportSelectContentErrorPreview() {
    LeituraTheme {
        Surface {
            ImportSelectContent(
                error = ImportError.UNSUPPORTED,
                onChooseFileClick = {},
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}
