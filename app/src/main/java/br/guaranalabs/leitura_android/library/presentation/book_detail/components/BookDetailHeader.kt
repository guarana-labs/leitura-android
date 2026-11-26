package br.guaranalabs.leitura_android.library.presentation.book_detail.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import br.guaranalabs.leitura_android.core.data.mock.MockBooks
import br.guaranalabs.leitura_android.core.domain.model.Book
import br.guaranalabs.leitura_android.core.presentation.components.BookCover
import br.guaranalabs.leitura_android.core.presentation.components.bookCoverColor
import br.guaranalabs.leitura_android.ui.theme.LeituraTheme

/** How far the rounded info sheet overlaps the header. */
private val SheetOverlap = 28.dp

/**
 * Top of the book page: the cover enlarged and blurred as a backdrop, the sharp cover on top,
 * and the rounded top edge of the info sheet that follows it.
 *
 * Blur only works on Android 12+. On Android 11 the backdrop is the enlarged cover under the dark scrim.
 */
@Composable
fun BookDetailHeader(
    book: Book,
    modifier: Modifier = Modifier,
) {
    val sheetShape = MaterialTheme.shapes.extraLarge.copy(
        bottomStart = CornerSize(0.dp),
        bottomEnd = CornerSize(0.dp),
    )

    val sheetColor = MaterialTheme.colorScheme.surface

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(bookCoverColor(book.title))
            .clipToBounds()
            .drawWithContent {
                drawContent()
                // Rounded top of the info sheet, drawn over the backdrop down to the very last pixel,
                // so no line of the backdrop peeks through between this header and the sheet.
                val overlap = SheetOverlap.toPx()
                translate(top = size.height - overlap) {
                    drawOutline(
                        outline = sheetShape.createOutline(Size(size.width, overlap + 1f), layoutDirection, this),
                        color = sheetColor,
                    )
                }
            },
    ) {
        // TODO: Use the real cover once covers are extracted from the EPUB (generated cover for now).
        BookCover(
            title = book.title,
            author = book.author,
            elevation = false,
            modifier = Modifier
                .matchParentSize()
                .wrapContentHeight(unbounded = true)
                .fillMaxWidth()
                .scale(1.4f)
                .blur(48.dp, BlurredEdgeTreatment.Unbounded),
        )
        // Darkens the backdrop so the cover and the white top bar icons stand out.
        Box(
            Modifier
                .matchParentSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Black.copy(alpha = 0.45f), Color.Black.copy(alpha = 0.15f), Color.Black.copy(alpha = 0.3f)),
                    ),
                ),
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(top = 64.dp),
        ) {
            BookCover(
                title = book.title,
                author = book.author,
                elevation = false,
                modifier = Modifier
                    .width(168.dp)
                    .shadow(elevation = 24.dp, shape = RoundedCornerShape(6.dp)),
            )
            // Room below the cover, plus the part covered by the sheet's rounded top.
            Spacer(Modifier.height(32.dp + SheetOverlap))
        }
    }
}

@PreviewLightDark
@Composable
private fun BookDetailHeaderPreview() {
    LeituraTheme {
        BookDetailHeader(book = MockBooks.book)
    }
}
