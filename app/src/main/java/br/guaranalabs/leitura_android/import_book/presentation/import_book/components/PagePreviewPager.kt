package br.guaranalabs.leitura_android.import_book.presentation.import_book.components

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.guaranalabs.leitura_android.R
import br.guaranalabs.leitura_android.core.data.mock.MockBooks
import br.guaranalabs.leitura_android.core.domain.model.BookPage
import br.guaranalabs.leitura_android.core.domain.model.PageBlock
import br.guaranalabs.leitura_android.core.domain.model.blocks
import br.guaranalabs.leitura_android.core.presentation.components.BookImage
import br.guaranalabs.leitura_android.import_book.domain.paginate
import br.guaranalabs.leitura_android.ui.theme.LeituraTheme
import br.guaranalabs.leitura_android.ui.theme.Literata

/** Swipe through the pages before saving, to check how the text was extracted. */
@Composable
fun PagePreviewPager(
    pages: List<BookPage>,
    modifier: Modifier = Modifier,
) {
    val pagerState = rememberPagerState { pages.size }

    Column(modifier) {
        Row(verticalAlignment = Alignment.Bottom) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.import_preview),
                    style = MaterialTheme.typography.titleSmall,
                )
                Text(
                    text = stringResource(R.string.import_preview_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(
                text = stringResource(R.string.page_of, pagerState.currentPage + 1, pages.size),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        // Neighbouring pages peek in from the sides, hinting that the preview can be swiped.
        HorizontalPager(
            state = pagerState,
            contentPadding = PaddingValues(horizontal = 24.dp),
            pageSpacing = 12.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp)
                .height(360.dp),
        ) { index ->
            val shape = RoundedCornerShape(12.dp)
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .clip(shape)
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, shape)
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
            ) {
                pages[index].blocks().forEach { block ->
                    when (block) {
                        is PageBlock.Paragraph -> Text(
                            text = block.text,
                            fontFamily = Literata,
                            fontSize = 15.sp,
                            lineHeight = 24.sp,
                        )
                        is PageBlock.Image -> BookImage(image = block.image)
                    }
                }
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun PagePreviewPagerPreview() {
    LeituraTheme {
        Surface {
            PagePreviewPager(
                pages = paginate(listOf(MockBooks.englishParagraphs + MockBooks.englishParagraphs), 150),
                modifier = Modifier.padding(vertical = 16.dp),
            )
        }
    }
}
