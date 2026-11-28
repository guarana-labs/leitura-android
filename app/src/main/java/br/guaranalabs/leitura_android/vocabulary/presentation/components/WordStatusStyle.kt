package br.guaranalabs.leitura_android.vocabulary.presentation.components

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import br.guaranalabs.leitura_android.R
import br.guaranalabs.leitura_android.vocabulary.domain.model.WordStatus

/** The status name shown to the user ("Nova", "Familiar"…); saved in English, shown in Portuguese. */
@get:StringRes
val WordStatus.labelRes: Int
    get() = when (this) {
        WordStatus.NEW -> R.string.word_status_new
        WordStatus.FAMILIAR -> R.string.word_status_familiar
        WordStatus.LEARNED -> R.string.word_status_learned
        WordStatus.IGNORED -> R.string.word_status_ignored
    }

/** The status colour as a solid dot (same hues as on the page): sky, amber, emerald, grey. */
@Composable
fun WordStatus.dotColor(): Color = when (this) {
    WordStatus.NEW -> Color(0xFF0EA5E9)
    WordStatus.FAMILIAR -> Color(0xFFFBBF24)
    WordStatus.LEARNED -> Color(0xFF10B981)
    WordStatus.IGNORED -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
}

@Composable
fun StatusDot(
    status: WordStatus,
    modifier: Modifier = Modifier,
    size: Dp = 10.dp,
) {
    Box(
        modifier
            .size(size)
            .background(status.dotColor(), CircleShape),
    )
}
