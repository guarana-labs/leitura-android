package br.guaranalabs.leitura_android.core.presentation.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** One sweep of the highlight across the screen. */
private const val SHIMMER_DURATION_MS = 1200

/** How far the highlight travels, in px: wider than any phone, so it fully enters and leaves. */
private const val SHIMMER_TRAVEL = 2400f

/**
 * Fills the element with a placeholder colour and a soft highlight sweeping across it, for
 * content that is still loading. Every shimmer on screen moves in step, as one sheet.
 */
fun Modifier.shimmer(shape: Shape = RoundedCornerShape(6.dp)): Modifier = composed {
    val base = MaterialTheme.colorScheme.surfaceContainerHigh
    val highlight = MaterialTheme.colorScheme.surfaceContainerHighest
    val transition = rememberInfiniteTransition(label = "shimmer")
    val offset by transition.animateFloat(
        initialValue = -SHIMMER_TRAVEL / 2,
        targetValue = SHIMMER_TRAVEL,
        animationSpec = infiniteRepeatable(tween(SHIMMER_DURATION_MS, easing = LinearEasing), RepeatMode.Restart),
        label = "shimmerOffset",
    )
    background(
        brush = Brush.linearGradient(
            colors = listOf(base, highlight, base),
            start = Offset(offset - 400f, 0f),
            end = Offset(offset, 400f),
        ),
        shape = shape,
    )
}

/** A rounded bar standing in for a line of text while it loads. */
@Composable
fun ShimmerLine(
    modifier: Modifier = Modifier,
    height: Dp = 12.dp,
) {
    Box(
        modifier
            .height(height)
            .shimmer(RoundedCornerShape(height / 2)),
    )
}
