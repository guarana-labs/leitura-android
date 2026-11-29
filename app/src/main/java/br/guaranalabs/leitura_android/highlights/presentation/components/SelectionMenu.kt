package br.guaranalabs.leitura_android.highlights.presentation.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import br.guaranalabs.leitura_android.R
import br.guaranalabs.leitura_android.reader.domain.model.ReaderTheme
import br.guaranalabs.leitura_android.reader.presentation.util.colorScheme
import br.guaranalabs.leitura_android.ui.theme.Shapes
import br.guaranalabs.leitura_android.ui.theme.Typography

/** Space between the selection (or its handle's dot) and the menu. */
private val MenuGap = 8.dp

/** Room left for a handle's dot above or below the selection. */
private val HandleRoom = 12.dp

/** Above this line (the status bar and a bit), the menu goes below the selection instead. */
private val MenuTopLimit = 96.dp

/**
 * Floats [content] (the [SelectionMenu]) over a selection. [selection] is the box around the
 * selected letters, relative to the composable this is called in. Taps outside the menu go to
 * the page behind (which drops the selection), as the popup doesn't take focus.
 */
@Composable
fun SelectionMenuPopup(
    selection: IntRect,
    content: @Composable () -> Unit,
) {
    val density = LocalDensity.current
    val positionProvider = remember(selection, density) {
        with(density) {
            SelectionMenuPosition(
                selection = selection,
                gap = MenuGap.roundToPx(),
                handleRoom = HandleRoom.roundToPx(),
                topLimit = MenuTopLimit.roundToPx(),
            )
        }
    }
    Popup(
        popupPositionProvider = positionProvider,
        properties = PopupProperties(focusable = false),
        content = content,
    )
}

/**
 * Places the menu centred above the selection, clear of the start handle's dot; when that would
 * be under the status bar, below the selection instead (clear of the end handle's dot).
 */
private class SelectionMenuPosition(
    private val selection: IntRect,
    private val gap: Int,
    private val handleRoom: Int,
    private val topLimit: Int,
) : PopupPositionProvider {
    override fun calculatePosition(
        anchorBounds: IntRect,
        windowSize: IntSize,
        layoutDirection: LayoutDirection,
        popupContentSize: IntSize,
    ): IntOffset {
        val centerX = anchorBounds.left + (selection.left + selection.right) / 2
        val x = (centerX - popupContentSize.width / 2)
            .coerceIn(gap, (windowSize.width - popupContentSize.width - gap).coerceAtLeast(gap))
        val above = anchorBounds.top + selection.top - handleRoom - gap - popupContentSize.height
        val y = if (above >= topLimit) above else anchorBounds.top + selection.bottom + handleRoom + gap
        return IntOffset(x, y)
    }
}

/**
 * The small dark bar floating over a selected passage, like Android's own text menu:
 * "Copiar" and "Destacar" (saves the highlight).
 */
@Composable
fun SelectionMenu(
    onCopy: () -> Unit,
    onHighlight: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val contentColor = MaterialTheme.colorScheme.inverseOnSurface
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.inverseSurface,
        contentColor = contentColor,
        shadowElevation = 6.dp,
        modifier = modifier,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 4.dp)) {
            TextButton(onClick = onCopy, colors = ButtonDefaults.textButtonColors(contentColor = contentColor)) {
                Text(stringResource(R.string.highlight_copy))
            }
            VerticalDivider(color = contentColor.copy(alpha = 0.2f), modifier = Modifier.height(20.dp))
            TextButton(onClick = onHighlight, colors = ButtonDefaults.textButtonColors(contentColor = contentColor)) {
                Text(stringResource(R.string.highlight_save))
            }
        }
    }
}

@Preview
@Composable
private fun SelectionMenuPreview() {
    MaterialTheme(colorScheme = ReaderTheme.PAPER.colorScheme(), typography = Typography, shapes = Shapes) {
        SelectionMenu(onCopy = {}, onHighlight = {}, modifier = Modifier.padding(16.dp))
    }
}
