package br.guaranalabs.leitura_android.reader.presentation.reader.components

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import br.guaranalabs.leitura_android.R
import br.guaranalabs.leitura_android.core.data.mock.MockBooks
import br.guaranalabs.leitura_android.core.domain.model.BookPage
import br.guaranalabs.leitura_android.core.domain.model.PageBlock
import br.guaranalabs.leitura_android.core.domain.model.blocks
import br.guaranalabs.leitura_android.core.presentation.components.BookImage
import br.guaranalabs.leitura_android.reader.domain.model.ReaderFont
import br.guaranalabs.leitura_android.reader.domain.model.ReaderLineSpacing
import br.guaranalabs.leitura_android.reader.domain.model.ReaderMargin
import br.guaranalabs.leitura_android.reader.domain.model.ReaderTheme
import br.guaranalabs.leitura_android.reader.presentation.util.colorScheme
import br.guaranalabs.leitura_android.reader.presentation.util.fontFamily
import br.guaranalabs.leitura_android.ui.theme.Shapes
import br.guaranalabs.leitura_android.ui.theme.Typography

/** Where a tap on the page landed: the edges turn the page, the middle shows or hides the bars. */
enum class TapZone { PREVIOUS, CENTER, NEXT }

/** The text of one page, set for comfortable reading. Long pages scroll vertically. */
@Composable
fun ReaderPageContent(
    page: BookPage,
    isLastPage: Boolean,
    fontSize: Int,
    font: ReaderFont,
    onTap: (TapZone) -> Unit,
    modifier: Modifier = Modifier,
    lineSpacing: ReaderLineSpacing = ReaderLineSpacing.NORMAL,
    margin: ReaderMargin = ReaderMargin.NORMAL,
    contentPadding: PaddingValues = PaddingValues(),
) {
    Box(
        contentAlignment = Alignment.TopCenter,
        modifier = modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    val zone = when {
                        offset.x < size.width * 0.25f -> TapZone.PREVIOUS
                        offset.x > size.width * 0.75f -> TapZone.NEXT
                        else -> TapZone.CENTER
                    }
                    onTap(zone)
                }
            }
            .verticalScroll(rememberScrollState())
            .padding(contentPadding),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy((fontSize).dp),
            modifier = Modifier
                // About 65 characters per line on tablets; phones are narrower anyway.
                .widthIn(max = (fontSize * 34).dp)
                .fillMaxWidth()
                .padding(horizontal = margin.horizontalDp.dp, vertical = 32.dp),
        ) {
            page.blocks().forEach { block ->
                when (block) {
                    is PageBlock.Paragraph -> Text(
                        text = block.text,
                        fontFamily = font.fontFamily,
                        fontSize = fontSize.sp,
                        lineHeight = lineSpacing.multiplier.em,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    is PageBlock.Image -> BookImage(image = block.image)
                }
            }
            if (isLastPage) {
                Text(
                    text = stringResource(R.string.reader_end).uppercase(),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 0.2.em,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 32.dp),
                )
            }
        }
    }
}

@Preview
@Composable
private fun ReaderPageContentPreview() {
    MaterialTheme(colorScheme = ReaderTheme.SEPIA.colorScheme(), typography = Typography, shapes = Shapes) {
        ReaderPageContent(
            page = MockBooks.pagesFor(MockBooks.book).first(),
            isLastPage = true,
            fontSize = 18,
            font = ReaderFont.SERIF,
            onTap = {},
            modifier = Modifier.background(MaterialTheme.colorScheme.background),
        )
    }
}
