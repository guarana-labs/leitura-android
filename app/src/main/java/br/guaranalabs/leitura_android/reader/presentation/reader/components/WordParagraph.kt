package br.guaranalabs.leitura_android.reader.presentation.reader.components

import androidx.compose.foundation.layout.Box
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
import br.guaranalabs.leitura_android.highlights.domain.model.Highlight
import br.guaranalabs.leitura_android.highlights.presentation.components.SelectionMenuPopup
import br.guaranalabs.leitura_android.reader.presentation.util.WordHighlightColors
import br.guaranalabs.leitura_android.vocabulary.domain.language.LanguageProfile
import br.guaranalabs.leitura_android.vocabulary.domain.model.SavedWord

/**
 * A paragraph of the book. It puts together pieces that each do one thing:
 *
 * - [ParagraphGeometry]: where each word is on screen.
 * - [drawPassages] and [drawWordDecorations] (WordDecorations.kt): what's drawn behind the text.
 *   With a [profile] (English for now) every word shows its status, like the website: new words
 *   soft blue, familiar amber, learned and ignored plain; a dotted underline marks words with a
 *   saved meaning; the open word gets a ring. Saved highlights are green, and inside them only
 *   the green shows.
 * - [drawSelectionHandles] (SelectionHandles.kt): the selection's two green handles.
 * - [paragraphGestures] (ParagraphGestures.kt): every touch, in one place (tap a word, long press
 *   to select, drag the handles).
 * - [SelectionMenuPopup]: [selectionMenu] floating over the selection.
 *
 * The selection itself lives in the screen's state: this only shows [selection] and reports
 * changes ([onSelectionChange]), already snapped to whole words.
 */
@Composable
fun WordParagraph(
    text: String,
    profile: LanguageProfile?,
    words: Map<String, SavedWord>,
    selectedKey: String?,
    style: TextStyle,
    highlights: WordHighlightColors,
    onWordClick: (String) -> Unit,
    onBlankTap: () -> Unit,
    modifier: Modifier = Modifier,
    savedPassages: List<Highlight> = emptyList(),
    selection: IntRange? = null,
    onSelectionChange: (IntRange) -> Unit = {},
    onHighlightPressed: (Highlight) -> Unit = {},
    /** False while something covers the selection (the quote card): the menu hides. */
    isSelectionMenuVisible: Boolean = true,
    selectionMenu: @Composable () -> Unit = {},
) {
    val fontSizePx = with(LocalDensity.current) { style.fontSize.toPx() }
    val geometry = remember(text, profile, fontSizePx) { ParagraphGeometry(text, wordSpans(text, profile), fontSizePx) }
    val colors = rememberParagraphColors(highlights)
    val savedRanges = savedPassages.map { it.location.start until it.location.end }
    // True while a finger is moving the selection: the menu hides so it doesn't cover the text.
    var isAdjusting by remember { mutableStateOf(false) }

    val touchActions = rememberUpdatedState(
        ParagraphTouchActions(
            selection = selection,
            savedPassages = savedRanges,
            canTapWords = profile != null,
            onWordTap = { onWordClick(it.text) },
            onBlankTap = onBlankTap,
            onSelectionChange = onSelectionChange,
            onPassagePressed = { index -> onHighlightPressed(savedPassages[index]) },
            onAdjustingChange = { isAdjusting = it },
        ),
    )

    Box(modifier) {
        Text(
            text = text,
            style = style,
            onTextLayout = geometry::update,
            modifier = Modifier
                .drawBehind {
                    drawPassages(geometry, savedRanges, selection, colors)
                    if (profile != null) {
                        drawWordDecorations(geometry, words, selectedKey, savedRanges + listOfNotNull(selection), colors)
                    }
                }
                // The handles go over the text, like Android's own.
                .drawWithContent {
                    drawContent()
                    selection?.let { drawSelectionHandles(geometry, it, colors.handle) }
                }
                .paragraphGestures(geometry, touchActions, LocalHapticFeedback.current),
        )

        val menuBounds = selection?.let(geometry::bounds)
        if (menuBounds != null && isSelectionMenuVisible && !isAdjusting) {
            SelectionMenuPopup(selection = menuBounds, content = selectionMenu)
        }
    }
}
