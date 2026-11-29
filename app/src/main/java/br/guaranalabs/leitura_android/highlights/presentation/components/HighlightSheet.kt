@file:OptIn(ExperimentalMaterial3Api::class)

package br.guaranalabs.leitura_android.highlights.presentation.components

import android.content.ClipData
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import br.guaranalabs.leitura_android.R
import br.guaranalabs.leitura_android.reader.domain.model.ReaderTheme
import br.guaranalabs.leitura_android.reader.presentation.util.colorScheme
import br.guaranalabs.leitura_android.ui.theme.Literata
import br.guaranalabs.leitura_android.ui.theme.Shapes
import br.guaranalabs.leitura_android.ui.theme.Typography
import kotlinx.coroutines.launch

/** Long passages scroll inside the card instead of pushing the buttons off screen. */
private val MaxQuoteHeight = 320.dp

/** The room the big quote mark takes: enough for the glyph itself. */
private val QuoteMarkHeight = 44.dp

/** Quote marks the passage may already have: the card draws its own. */
private const val QUOTE_MARKS = "“”\"'‘’«»„"

/**
 * Shown when the user taps "Destacar" over a selection: the passage set as a quote card, so they
 * can see what they're keeping, with "Cancelar" (back to the selection, to adjust it) and "Salvar".
 */
@Composable
fun HighlightPreviewSheet(
    text: String,
    author: String?,
    bookTitle: String,
    fontFamily: FontFamily,
    onSave: () -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
        SheetColumn {
            QuoteCard(text = text, author = author, bookTitle = bookTitle, fontFamily = fontFamily)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f)) {
                    Text(stringResource(R.string.highlight_cancel))
                }
                Button(onClick = onSave, modifier = Modifier.weight(1f)) {
                    Text(stringResource(R.string.highlight_confirm))
                }
            }
        }
    }
}

/**
 * A saved highlight, opened with a long press on it: the same quote card, "Copiar" and
 * "Remover destaque".
 */
@Composable
fun HighlightSheet(
    text: String,
    author: String?,
    bookTitle: String,
    fontFamily: FontFamily,
    onDelete: () -> Unit,
    onDismiss: () -> Unit,
) {
    val clipboard = LocalClipboard.current
    val scope = rememberCoroutineScope()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
        SheetColumn {
            QuoteCard(text = text, author = author, bookTitle = bookTitle, fontFamily = fontFamily)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(
                    onClick = { scope.launch { clipboard.setClipEntry(ClipEntry(ClipData.newPlainText(text, text))) } },
                    modifier = Modifier.weight(1f),
                ) {
                    Text(stringResource(R.string.highlight_copy))
                }
                // The theme's "error" colours: removing is the one destructive action here.
                Button(
                    onClick = onDelete,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer,
                        contentColor = MaterialTheme.colorScheme.onErrorContainer,
                    ),
                    modifier = Modifier.weight(1f),
                ) {
                    Text(stringResource(R.string.highlight_delete))
                }
            }
        }
    }
}

@Composable
private fun SheetColumn(content: @Composable () -> Unit) {
    Column(
        verticalArrangement = Arrangement.spacedBy(20.dp),
        modifier = Modifier
            .navigationBarsPadding()
            .padding(start = 24.dp, end = 24.dp, bottom = 24.dp),
    ) {
        content()
    }
}

/**
 * The passage as a quote, like a page from a book of quotations: a large opening mark, the
 * text in the reader's font ([fontFamily]: it's the book's words), and "— Author" with the book's
 * title at the bottom right.
 */
@Composable
private fun QuoteCard(
    text: String,
    author: String?,
    bookTitle: String,
    fontFamily: FontFamily,
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 24.dp, bottom = 24.dp)) {
            // A big mark, cropped to the glyph: a serif's line box is far taller than the "“"
            // (which sits at its top), and would leave a large gap above the passage.
            Text(
                text = "“",
                fontFamily = fontFamily,
                fontSize = 64.sp,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.layout { measurable, constraints ->
                    val placeable = measurable.measure(constraints)
                    val height = QuoteMarkHeight.roundToPx().coerceAtMost(placeable.height)
                    layout(placeable.width, height) { placeable.place(0, 0) }
                },
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = text.trim().trim { it in QUOTE_MARKS },
                fontFamily = fontFamily,
                fontSize = 20.sp,
                lineHeight = 1.5.em,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier
                    .heightIn(max = MaxQuoteHeight)
                    .verticalScroll(rememberScrollState()),
            )
            Spacer(Modifier.height(16.dp))
            Column(modifier = Modifier.fillMaxWidth()) {
                if (author != null) {
                    Text(
                        text = "— $author",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.End,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                Text(
                    text = bookTitle,
                    style = MaterialTheme.typography.bodySmall,
                    fontFamily = fontFamily,
                    fontStyle = FontStyle.Italic,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.End,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Preview
@Composable
private fun QuoteCardPreview() {
    MaterialTheme(colorScheme = ReaderTheme.SEPIA.colorScheme(), typography = Typography, shapes = Shapes) {
        Surface {
            Column(Modifier.padding(24.dp)) {
                QuoteCard(
                    text = "“I never saw anything like it,” said Alice, and she went on, half to herself.",
                    author = "Lewis Carroll",
                    bookTitle = "Alice's Adventures in Wonderland",
                    fontFamily = Literata,
                )
            }
        }
    }
}
