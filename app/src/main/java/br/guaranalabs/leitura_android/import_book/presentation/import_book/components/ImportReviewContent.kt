package br.guaranalabs.leitura_android.import_book.presentation.import_book.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import br.guaranalabs.leitura_android.R
import br.guaranalabs.leitura_android.core.data.mock.MockBooks
import br.guaranalabs.leitura_android.core.domain.model.BookLanguage
import br.guaranalabs.leitura_android.core.presentation.components.BookCover
import br.guaranalabs.leitura_android.core.presentation.components.BookMetadataFields
import br.guaranalabs.leitura_android.core.presentation.util.formatNumber
import br.guaranalabs.leitura_android.import_book.domain.SourceBlock
import br.guaranalabs.leitura_android.import_book.domain.paginate
import br.guaranalabs.leitura_android.import_book.presentation.import_book.ImportBookAction
import br.guaranalabs.leitura_android.import_book.presentation.import_book.ImportDraft
import br.guaranalabs.leitura_android.ui.theme.LeituraTheme

/** Review step: the book's details, its totals and a preview of the pages. */
@Composable
fun ImportReviewContent(
    draft: ImportDraft,
    showErrors: Boolean,
    onAction: (ImportBookAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(24.dp),
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(vertical = 16.dp),
    ) {
        // TODO: Let the user pick another cover from the gallery (Photo Picker).
        BookCover(
            title = draft.title.ifBlank { draft.fileName },
            author = draft.author.ifBlank { null },
            coverPath = draft.coverPath,
            modifier = Modifier
                .width(132.dp)
                .align(Alignment.CenterHorizontally),
        )

        if (draft.isFixedLayout) {
            FixedLayoutNote(Modifier.padding(horizontal = 16.dp))
        }

        SummaryRow(
            pages = draft.pages.size,
            words = draft.totalWords,
            images = draft.imageCount,
            modifier = Modifier.padding(horizontal = 16.dp),
        )

        BookMetadataFields(
            title = draft.title,
            author = draft.author,
            language = draft.language,
            description = draft.description,
            onTitleChange = { onAction(ImportBookAction.OnTitleChanged(it)) },
            onAuthorChange = { onAction(ImportBookAction.OnAuthorChanged(it)) },
            onLanguageChange = { onAction(ImportBookAction.OnLanguageChanged(it)) },
            onDescriptionChange = { onAction(ImportBookAction.OnDescriptionChanged(it)) },
            showErrors = showErrors,
            modifier = Modifier.padding(horizontal = 16.dp),
        )

        WordsPerPageStepper(
            wordsPerPage = draft.wordsPerPage,
            canDecrease = draft.canDecreaseWordsPerPage,
            canIncrease = draft.canIncreaseWordsPerPage,
            onDecrease = { onAction(ImportBookAction.OnWordsPerPageDecreased) },
            onIncrease = { onAction(ImportBookAction.OnWordsPerPageIncreased) },
            modifier = Modifier.padding(horizontal = 16.dp),
        )

        if (draft.pages.isNotEmpty()) {
            // Recreated when the page size changes, so the preview starts again from page 1.
            key(draft.wordsPerPage) {
                PagePreviewPager(
                    pages = draft.pages,
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp),
                )
            }
        }
    }
}

@Composable
private fun SummaryRow(
    pages: Int,
    words: Int,
    images: Int,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(12.dp)
    val items = buildList {
        add(stringResource(R.string.import_summary_pages) to pages)
        add(stringResource(R.string.import_summary_words) to words)
        if (images > 0) add(stringResource(R.string.import_summary_images) to images)
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, shape),
    ) {
        items.forEachIndexed { index, (label, value) ->
            if (index > 0) VerticalDivider()
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .weight(1f)
                    .padding(vertical = 12.dp),
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = formatNumber(value),
                    style = MaterialTheme.typography.titleLarge,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@Composable
private fun FixedLayoutNote(modifier: Modifier = Modifier) {
    val amber = Color(0xFFB7791F)
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier
            .fillMaxWidth()
            .background(amber.copy(alpha = 0.12f), RoundedCornerShape(12.dp))
            .padding(16.dp),
    ) {
        Icon(
            painter = painterResource(R.drawable.warning),
            contentDescription = null,
            tint = amber,
            modifier = Modifier.size(20.dp),
        )
        Text(
            text = stringResource(R.string.import_fixed_layout),
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

@PreviewLightDark
@Composable
private fun ImportReviewContentPreview() {
    val sections = listOf(List(10) { MockBooks.englishParagraphs }.flatten().map(SourceBlock::Text))
    LeituraTheme {
        Surface {
            ImportReviewContent(
                draft = ImportDraft(
                    fileName = "alice.epub",
                    title = "Alice's Adventures in Wonderland",
                    author = "Lewis Carroll",
                    description = "",
                    language = BookLanguage.EN,
                    wordsPerPage = 400,
                    sections = sections,
                    coverPath = null,
                    isFixedLayout = true,
                    pages = paginate(sections, 400),
                ),
                showErrors = false,
                onAction = {},
            )
        }
    }
}
