package br.guaranalabs.leitura_android.core.presentation.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import br.guaranalabs.leitura_android.core.domain.model.PageImage

/** Big images take this share of the text column's width. */
private const val MAX_WIDTH_FRACTION = 1f

/**
 * An image from a book page, centred: the full text width when it is wider than that, its own
 * width otherwise (an image pixel counts as 1 dp, like a CSS pixel on the website), so small
 * ornaments stay small. The space is reserved before it loads, so the text around it doesn't jump.
 */
@Composable
fun BookImage(
    image: PageImage,
    modifier: Modifier = Modifier,
) {
    val bitmap by rememberLocalImage(image.path)
    val width = image.width ?: bitmap?.width
    val height = image.height ?: bitmap?.height
    val ratio = if (width != null && height != null && width > 0 && height > 0) width.toFloat() / height else 4f / 3f
    val shape = RoundedCornerShape(4.dp)

    BoxWithConstraints(contentAlignment = Alignment.Center, modifier = modifier.fillMaxWidth()) {
        val maxImageWidth = maxWidth * MAX_WIDTH_FRACTION
        val shownWidth = width?.dp?.coerceAtMost(maxImageWidth) ?: maxImageWidth

        Box(
            Modifier
                .width(shownWidth)
                .aspectRatio(ratio)
                .clip(shape)
                .semantics { image.alt?.let { contentDescription = it } },
        ) {
            val loaded = bitmap
            if (loaded != null) {
                Image(
                    bitmap = loaded,
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.matchParentSize(),
                )
            } else {
                // A quiet placeholder while the image loads.
                Box(Modifier.matchParentSize().background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)))
            }
        }
    }
}
