package br.guaranalabs.leitura_android.reader.presentation.reader.components

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitLongPressOrCancellation
import androidx.compose.runtime.State
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.AwaitPointerEventScope
import androidx.compose.ui.input.pointer.PointerId
import androidx.compose.ui.input.pointer.changedToUp
import androidx.compose.ui.input.pointer.pointerInput

/**
 * What a paragraph does with touches, read fresh at each touch (the screen keeps it up to date):
 * the current selection, and where to report what happened.
 */
internal class ParagraphTouchActions(
    /** The selection in this paragraph, if any: its handles can be dragged. */
    val selection: IntRange?,
    /** Saved highlights (character ranges): a long press on one, without dragging, opens it. */
    val savedPassages: List<IntRange>,
    /** False in books whose words can't be studied: a tap on a word is then a tap on the page. */
    val canTapWords: Boolean,
    val onWordTap: (WordSpan) -> Unit,
    val onBlankTap: () -> Unit,
    val onSelectionChange: (IntRange) -> Unit,
    /** The index of the saved passage that was long-pressed. */
    val onPassagePressed: (Int) -> Unit,
    /** True while a finger is moving the selection (the menu hides meanwhile). */
    val onAdjustingChange: (Boolean) -> Unit,
)

/**
 * All of a paragraph's touches, in one place, so they never compete with each other:
 *
 * 1. **On a selection handle** → drag it: that end follows the finger, word by word.
 * 2. **Lifted before the long-press delay** → a tap: on a word it opens the word, elsewhere it
 *    shows or hides the bars (with a selection, the screen just drops it).
 * 3. **Held still for the long-press delay** → select the word, and keep following the finger.
 * 4. **Moved before the long-press delay** → not ours: the page scrolls or turns.
 *
 * Every touch this handles is consumed, so the page behind doesn't also react to it.
 */
internal fun Modifier.paragraphGestures(
    geometry: ParagraphGeometry,
    actions: State<ParagraphTouchActions>,
    haptics: HapticFeedback,
): Modifier = pointerInput(geometry) {
    val reach = TAP_REACH.toPx()
    val grab = HANDLE_GRAB.toPx()

    awaitEachGesture {
        val down = awaitFirstDown()

        // 1. A handle: the other end stays put, this one follows the finger (and may cross it).
        val selection = actions.value.selection
        val handle = selection?.let { geometry.handleAt(it, down.position, grab) }
        if (selection != null && handle != null) {
            down.consume()
            val (first, last) = geometry.wordsOf(selection)
            val fixed = if (handle == Handle.START) last else first
            val moving = if (handle == Handle.START) first else last
            followFinger(down.id, geometry, actions, haptics, reach, anchor = fixed, focus = moving)
            return@awaitEachGesture
        }

        val longPress = awaitLongPressOrCancellation(down.id)

        // 2 and 4. Not a long press: a tap if the finger was lifted, otherwise a scroll (not ours).
        if (longPress == null) {
            val up = currentEvent.changes.firstOrNull { it.id == down.id && it.changedToUp() && !it.isConsumed }
            if (up != null) {
                up.consume()
                val word = if (actions.value.canTapWords) geometry.wordAt(down.position, reach) else null
                if (word != null) actions.value.onWordTap(word.span) else actions.value.onBlankTap()
            }
            return@awaitEachGesture
        }

        // 3. A long press on a word: select it, then follow the finger.
        val word = geometry.wordAt(longPress.position, reach) ?: return@awaitEachGesture
        longPress.consume()
        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        val focus = followFinger(down.id, geometry, actions, haptics, reach, anchor = word.index, focus = word.index)
        // Held on a saved highlight without moving to another word: open that highlight.
        if (focus == word.index) {
            val pressed = actions.value.savedPassages.indexOfFirst { word.span.start in it }
            if (pressed >= 0) actions.value.onPassagePressed(pressed)
        }
    }
}

/**
 * Selects from word [anchor] to the word under the finger until it's lifted, reporting each change
 * (with a light tick). Returns the last word reached.
 */
private suspend fun AwaitPointerEventScope.followFinger(
    pointer: PointerId,
    geometry: ParagraphGeometry,
    actions: State<ParagraphTouchActions>,
    haptics: HapticFeedback,
    reach: Float,
    anchor: Int,
    focus: Int,
): Int {
    var current = focus
    actions.value.onAdjustingChange(true)
    actions.value.onSelectionChange(geometry.passage(anchor, current))
    try {
        while (true) {
            val change = awaitPointerEvent().changes.firstOrNull { it.id == pointer } ?: break
            change.consume()
            if (!change.pressed) break
            val index = geometry.wordIndexNear(change.position, reach) ?: continue
            if (index == current) continue
            current = index
            actions.value.onSelectionChange(geometry.passage(anchor, current))
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
    } finally {
        actions.value.onAdjustingChange(false)
    }
    return current
}
