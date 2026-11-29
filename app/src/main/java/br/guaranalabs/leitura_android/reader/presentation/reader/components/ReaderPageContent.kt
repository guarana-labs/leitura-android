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
import androidx.compose.ui.text.TextStyle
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
import br.guaranalabs.leitura_android.highlights.domain.model.Highlight
import br.guaranalabs.leitura_android.highlights.domain.model.PassageLocation
import br.guaranalabs.leitura_android.reader.domain.model.ReaderFont
import br.guaranalabs.leitura_android.reader.domain.model.ReaderLineSpacing
import br.guaranalabs.leitura_android.reader.domain.model.ReaderMargin
import br.guaranalabs.leitura_android.reader.domain.model.ReaderTheme
import br.guaranalabs.leitura_android.reader.presentation.util.colorScheme
import br.guaranalabs.leitura_android.reader.presentation.util.WordHighlightColors
import br.guaranalabs.leitura_android.reader.presentation.util.fontFamily
import br.guaranalabs.leitura_android.reader.presentation.util.wordColors
import br.guaranalabs.leitura_android.vocabulary.domain.language.EnglishProfile
import br.guaranalabs.leitura_android.vocabulary.domain.language.LanguageProfile
import br.guaranalabs.leitura_android.vocabulary.domain.model.SavedWord
import br.guaranalabs.leitura_android.vocabulary.domain.model.WordStatus
import br.guaranalabs.leitura_android.ui.theme.Shapes
import br.guaranalabs.leitura_android.ui.theme.Typography

/**
 * The text of one page, set for comfortable reading. Long pages scroll vertically.
 * With a [wordProfile] (English for now) every word can be tapped; a tap anywhere else calls [onTap].
 * In any book, a long press and a drag selects a passage to highlight (see [WordParagraph]).
 */
@Composable
fun ReaderPageContent(
    page: BookPage,
    isLastPage: Boolean,
    fontSize: Int,
    font: ReaderFont,
    onTap: () -> Unit,
    modifier: Modifier = Modifier,
    lineSpacing: ReaderLineSpacing = ReaderLineSpacing.NORMAL,
    margin: ReaderMargin = ReaderMargin.NORMAL,
    contentPadding: PaddingValues = PaddingValues(),
    wordProfile: LanguageProfile? = null,
    words: Map<String, SavedWord> = emptyMap(),
    selectedWordKey: String? = null,
    wordColors: WordHighlightColors = ReaderTheme.PAPER.wordColors,
    onWordClick: (String) -> Unit = {},
    /** This page's saved highlights. */
    highlights: List<Highlight> = emptyList(),
    /** The passage being selected, if it's on this page. */
    selection: PassageLocation? = null,
    onSelectionChange: (paragraphIndex: Int, range: IntRange) -> Unit = { _, _ -> },
    onHighlightPressed: (Highlight) -> Unit = {},
    /** The menu floating over the selection (Copiar | Destacar), and whether it shows now. */
    isSelectionMenuVisible: Boolean = true,
    selectionMenu: @Composable () -> Unit = {},
) {
    val textStyle = TextStyle(
        fontFamily = font.fontFamily,
        fontSize = (fontSize * font.sizeScale).sp,
        lineHeight = lineSpacing.multiplier.em,
        color = MaterialTheme.colorScheme.onBackground,
    )

    Box(
        contentAlignment = Alignment.TopCenter,
        modifier = modifier
            .fillMaxSize()
            .pointerInput(Unit) { detectTapGestures { onTap() } }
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
            // Highlights point at paragraphs by their index among the page's paragraphs (images don't count).
            var paragraphIndex = 0
            page.blocks().forEach { block ->
                when (block) {
                    is PageBlock.Paragraph -> {
                        val index = paragraphIndex++
                        WordParagraph(
                            text = block.text,
                            profile = wordProfile,
                            words = words,
                            selectedKey = selectedWordKey,
                            style = textStyle,
                            highlights = wordColors,
                            onWordClick = onWordClick,
                            onBlankTap = onTap,
                            savedPassages = highlights.filter { it.location.paragraphIndex == index },
                            selection = selection
                                ?.takeIf { it.paragraphIndex == index }
                                ?.let { it.start until it.end },
                            onSelectionChange = { range -> onSelectionChange(index, range) },
                            onHighlightPressed = onHighlightPressed,
                            isSelectionMenuVisible = isSelectionMenuVisible,
                            selectionMenu = selectionMenu,
                        )
                    }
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
            wordProfile = EnglishProfile,
            words = mapOf(
                "alice" to SavedWord(WordStatus.LEARNED, meaning = null),
                "was" to SavedWord(WordStatus.LEARNED, meaning = null),
                "beginning" to SavedWord(WordStatus.FAMILIAR, meaning = "começando"),
                "the" to SavedWord(WordStatus.LEARNED, meaning = null),
                "to" to SavedWord(WordStatus.IGNORED, meaning = null),
            ),
            selectedWordKey = "beginning",
            wordColors = ReaderTheme.SEPIA.wordColors,
        )
    }
}
