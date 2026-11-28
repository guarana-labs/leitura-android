package br.guaranalabs.leitura_android.core.presentation.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.guaranalabs.leitura_android.core.data.mock.MockBooks
import br.guaranalabs.leitura_android.ui.theme.Literata
import kotlin.math.absoluteValue

// Muted, book-like colours. The title picks one, so a book always gets the same cover.
private val coverColors = listOf(
    Color(0xFF3E4A61),
    Color(0xFF6B4E3D),
    Color(0xFF2F5D50),
    Color(0xFF7A3E48),
    Color(0xFF4A4063),
    Color(0xFF8A6A2F),
    Color(0xFF35505E),
)
private val coverInk = Color(0xFFF5F1E8)

/** The colour of a book's generated cover, always the same for the same title. */
fun bookCoverColor(title: String): Color = coverColors[title.hashCode().absoluteValue % coverColors.size]

/**
 * Book cover at a fixed 2:3 ratio: the image at [coverPath], or, for books without one, a cover
 * drawn from the title and author, like a cloth-bound book. While the image decodes, a shimmer
 * holds its place, so a book with a real cover never flashes the drawn one first.
 */
@Composable
fun BookCover(
    title: String,
    author: String?,
    modifier: Modifier = Modifier,
    coverPath: String? = null,
    elevation: Boolean = true,
) {
    val shape = RoundedCornerShape(6.dp)
    val image by rememberLocalImageState(coverPath)
    val sizedModifier = modifier.aspectRatio(2f / 3f)

    when (val current = image) {
        LocalImage.Loading -> Box(sizedModifier.shimmer(shape))

        is LocalImage.Loaded -> Image(
            bitmap = current.bitmap,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = sizedModifier
                .then(if (elevation) Modifier.shadow(3.dp, shape) else Modifier)
                .clip(shape)
                .border(0.5.dp, Color.White.copy(alpha = 0.12f), shape),
        )

        LocalImage.Unavailable -> DrawnCover(
            title = title,
            author = author,
            shape = shape,
            elevation = elevation,
            modifier = sizedModifier,
        )
    }
}

/** The cloth-bound cover drawn from the title and author, for books without a cover image. */
@Composable
private fun DrawnCover(
    title: String,
    author: String?,
    shape: Shape,
    elevation: Boolean,
    modifier: Modifier = Modifier,
) {
    val color = bookCoverColor(title)

    BoxWithConstraints(
        modifier = modifier
            .then(if (elevation) Modifier.shadow(3.dp, shape) else Modifier)
            .clip(shape)
            .background(Brush.linearGradient(listOf(color, color.copy(alpha = 0.82f).compositeOver(Color.Black))))
            .border(0.5.dp, Color.White.copy(alpha = 0.12f), shape),
    ) {
        val width = maxWidth
        // Very small covers (list rows) only show the colour and the spine.
        val showText = width >= 56.dp

        Row(Modifier.fillMaxSize()) {
            // Spine shadow on the left edge.
            Spacer(
                Modifier
                    .fillMaxHeight()
                    .width(width * 0.06f)
                    .background(Color.Black.copy(alpha = 0.18f)),
            )
            if (showText) {
                Column(
                    verticalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = width * 0.09f, vertical = width * 0.12f),
                ) {
                    Column {
                        Text(
                            text = title,
                            color = coverInk,
                            fontFamily = Literata,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = (width.value * 0.12f).sp,
                            lineHeight = (width.value * 0.145f).sp,
                            maxLines = 5,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(Modifier.height(width * 0.06f))
                        Spacer(
                            Modifier
                                .width(width * 0.22f)
                                .height(1.dp)
                                .background(coverInk.copy(alpha = 0.6f)),
                        )
                    }
                    if (author != null) {
                        Text(
                            text = author.uppercase(),
                            color = coverInk.copy(alpha = 0.85f),
                            fontSize = (width.value * 0.06f).sp,
                            letterSpacing = (width.value * 0.006f).sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

private fun Color.compositeOver(background: Color): Color {
    val a = alpha
    return Color(
        red = red * a + background.red * (1 - a),
        green = green * a + background.green * (1 - a),
        blue = blue * a + background.blue * (1 - a),
    )
}

@Preview(showBackground = true)
@Composable
private fun BookCoverPreview() {
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.padding(16.dp),
    ) {
        MockBooks.books.take(3).forEach { book ->
            BookCover(title = book.title, author = book.author, modifier = Modifier.width(110.dp))
        }
        BookCover(title = "Small", author = null, modifier = Modifier.width(40.dp))
    }
}
