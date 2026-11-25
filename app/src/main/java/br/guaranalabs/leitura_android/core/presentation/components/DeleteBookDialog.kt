package br.guaranalabs.leitura_android.core.presentation.components

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import br.guaranalabs.leitura_android.R
import br.guaranalabs.leitura_android.ui.theme.LeituraTheme

@Composable
fun DeleteBookDialog(
    bookTitle: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(painterResource(R.drawable.delete), contentDescription = null) },
        title = { Text(stringResource(R.string.book_delete_title)) },
        text = { Text(stringResource(R.string.book_delete_description, bookTitle)) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(
                    text = stringResource(R.string.book_action_delete),
                    color = MaterialTheme.colorScheme.error,
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.common_cancel))
            }
        },
        modifier = modifier,
    )
}

@PreviewLightDark
@Composable
private fun DeleteBookDialogPreview() {
    LeituraTheme {
        DeleteBookDialog(bookTitle = "Dom Casmurro", onConfirm = {}, onDismiss = {})
    }
}
