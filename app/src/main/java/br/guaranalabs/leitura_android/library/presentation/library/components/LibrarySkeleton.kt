package br.guaranalabs.leitura_android.library.presentation.library.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import br.guaranalabs.leitura_android.core.presentation.components.ShimmerLine
import br.guaranalabs.leitura_android.core.presentation.components.shimmer
import br.guaranalabs.leitura_android.library.domain.LibraryViewMode
import br.guaranalabs.leitura_android.ui.theme.LeituraTheme

/** Placeholder books: enough to fill a phone screen in either view. */
private const val SKELETON_ITEMS = 9

/**
 * The library's shape while the books load: shimmering covers and text lines laid out like the
 * real grid or list ([viewMode]), so the screen doesn't jump when the books arrive.
 */
@Composable
fun LibrarySkeleton(
    viewMode: LibraryViewMode,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
) {
    val isGrid = viewMode == LibraryViewMode.GRID

    LazyVerticalGrid(
        columns = if (isGrid) GridCells.Adaptive(108.dp) else GridCells.Fixed(1),
        horizontalArrangement = Arrangement.spacedBy(if (isGrid) 8.dp else 0.dp),
        verticalArrangement = Arrangement.spacedBy(if (isGrid) 16.dp else 0.dp),
        contentPadding = contentPadding,
        userScrollEnabled = false,
        modifier = modifier
            .fillMaxSize()
            // Nothing here to read out; the real books replace it in a moment.
            .clearAndSetSemantics {},
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            ShimmerLine(
                modifier = Modifier
                    .padding(horizontal = if (isGrid) 4.dp else 16.dp, vertical = 8.dp)
                    .width(120.dp),
                height = 14.dp,
            )
        }
        items(SKELETON_ITEMS) {
            if (isGrid) GridItemSkeleton() else ListItemSkeleton()
        }
    }
}

@Composable
private fun GridItemSkeleton() {
    Column(Modifier.padding(4.dp)) {
        Box(
            Modifier
                .fillMaxWidth()
                .aspectRatio(2f / 3f)
                .shimmer(),
        )
        Spacer(Modifier.height(10.dp))
        ShimmerLine(Modifier.fillMaxWidth(0.9f))
        Spacer(Modifier.height(6.dp))
        ShimmerLine(Modifier.fillMaxWidth(0.6f), height = 10.dp)
    }
}

@Composable
private fun ListItemSkeleton() {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
    ) {
        Box(
            Modifier
                .width(48.dp)
                .aspectRatio(2f / 3f)
                .shimmer(),
        )
        Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
            ShimmerLine(Modifier.fillMaxWidth(0.7f))
            ShimmerLine(Modifier.fillMaxWidth(0.4f), height = 10.dp)
        }
    }
}

@PreviewLightDark
@Composable
private fun LibrarySkeletonGridPreview() {
    LeituraTheme {
        Surface {
            LibrarySkeleton(viewMode = LibraryViewMode.GRID, contentPadding = PaddingValues(12.dp))
        }
    }
}

@PreviewLightDark
@Composable
private fun LibrarySkeletonListPreview() {
    LeituraTheme {
        Surface {
            LibrarySkeleton(viewMode = LibraryViewMode.LIST, contentPadding = PaddingValues(vertical = 12.dp))
        }
    }
}
