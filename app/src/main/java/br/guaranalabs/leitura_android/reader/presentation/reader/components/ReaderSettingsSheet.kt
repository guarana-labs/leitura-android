@file:OptIn(ExperimentalMaterial3Api::class)

package br.guaranalabs.leitura_android.reader.presentation.reader.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.guaranalabs.leitura_android.R
import br.guaranalabs.leitura_android.reader.domain.model.READER_FONT_SIZES
import br.guaranalabs.leitura_android.reader.domain.model.ReaderFont
import br.guaranalabs.leitura_android.reader.domain.model.ReaderLineSpacing
import br.guaranalabs.leitura_android.reader.domain.model.ReaderMargin
import br.guaranalabs.leitura_android.reader.domain.model.ReaderTheme
import br.guaranalabs.leitura_android.reader.domain.model.ReaderThemeMode
import br.guaranalabs.leitura_android.reader.presentation.reader.ReaderAction
import br.guaranalabs.leitura_android.reader.presentation.reader.ReaderState
import br.guaranalabs.leitura_android.reader.presentation.util.colorScheme
import br.guaranalabs.leitura_android.reader.presentation.util.fontFamily
import br.guaranalabs.leitura_android.reader.presentation.util.hintRes
import br.guaranalabs.leitura_android.reader.presentation.util.labelRes
import br.guaranalabs.leitura_android.reader.presentation.util.palette
import br.guaranalabs.leitura_android.ui.theme.Shapes
import br.guaranalabs.leitura_android.ui.theme.Typography

/**
 * Text size, font and theme. Changes apply at once behind the sheet (which is not dimmed),
 * so the user sees the page change while choosing.
 */
@Composable
fun ReaderSettingsSheet(
    state: ReaderState,
    onAction: (ReaderAction) -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = { onAction(ReaderAction.OnDismissSettings) },
        // Open all the way: half-open, the last sections were hidden below the fold.
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        scrimColor = Color.Transparent,
    ) {
        ReaderSettingsContent(state = state, onAction = onAction)
    }
}

@Composable
private fun ReaderSettingsContent(
    state: ReaderState,
    onAction: (ReaderAction) -> Unit,
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(24.dp),
        modifier = Modifier
            // Small phones or large system fonts: the sheet scrolls instead of cutting sections off.
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
            .padding(start = 24.dp, end = 24.dp, bottom = 24.dp),
    ) {
        // Theme first: it's the setting changed most often (day / night).
        Column {
            SectionTitle(stringResource(R.string.reader_theme))
            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                ReaderThemeMode.entries.forEach { mode ->
                    ThemeOption(
                        mode = mode,
                        isSelected = mode == state.themeMode,
                        onClick = { onAction(ReaderAction.OnThemeSelected(mode)) },
                    )
                }
            }
        }

        // Text size
        Column {
            SectionTitle(stringResource(R.string.reader_text_size))
            Row(verticalAlignment = Alignment.CenterVertically) {
                val decreaseLabel = stringResource(R.string.reader_decrease_font)
                FilledTonalIconButton(
                    onClick = { onAction(ReaderAction.OnFontSizeDecreased) },
                    enabled = state.canDecreaseFont,
                    modifier = Modifier.semantics { contentDescription = decreaseLabel },
                ) {
                    Text("A", fontSize = 14.sp)
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f),
                ) {
                    READER_FONT_SIZES.indices.forEach { index ->
                        Box(
                            Modifier
                                .size(if (index == state.fontSizeIndex) 10.dp else 6.dp)
                                .background(
                                    color = if (index <= state.fontSizeIndex) {
                                        MaterialTheme.colorScheme.onSurface
                                    } else {
                                        MaterialTheme.colorScheme.outlineVariant
                                    },
                                    shape = CircleShape,
                                ),
                        )
                    }
                }
                val increaseLabel = stringResource(R.string.reader_increase_font)
                FilledTonalIconButton(
                    onClick = { onAction(ReaderAction.OnFontSizeIncreased) },
                    enabled = state.canIncreaseFont,
                    modifier = Modifier.semantics { contentDescription = increaseLabel },
                ) {
                    Text("A", fontSize = 22.sp)
                }
            }
        }

        Column {
            SectionTitle(stringResource(R.string.reader_line_spacing))
            SegmentedOptions(
                options = ReaderLineSpacing.entries,
                selected = state.lineSpacing,
                label = { stringResource(it.labelRes) },
                onSelect = { onAction(ReaderAction.OnLineSpacingSelected(it)) },
            )
        }

        Column {
            SectionTitle(stringResource(R.string.reader_margin))
            SegmentedOptions(
                options = ReaderMargin.entries,
                selected = state.margin,
                label = { stringResource(it.labelRes) },
                onSelect = { onAction(ReaderAction.OnMarginSelected(it)) },
            )
        }

        // Font
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            SectionTitle(stringResource(R.string.reader_font))
            ReaderFont.entries.forEach { font ->
                FontOption(
                    font = font,
                    isSelected = font == state.font,
                    onClick = { onAction(ReaderAction.OnFontSelected(font)) },
                )
            }
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall,
        modifier = Modifier.padding(bottom = 8.dp),
    )
}

@Composable
private fun FontOption(
    font: ReaderFont,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(12.dp)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .border(
                width = if (isSelected) 2.dp else 1.dp,
                color = if (isSelected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.outlineVariant,
                shape = shape,
            )
            .selectable(selected = isSelected, onClick = onClick, role = Role.RadioButton)
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        Text(
            text = "Aa",
            fontFamily = font.fontFamily,
            fontSize = (24 * font.sizeScale).sp,
            modifier = Modifier.width(48.dp),
        )
        Column(Modifier.weight(1f)) {
            Text(
                text = font.displayName,
                fontFamily = font.fontFamily,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
            )
            Text(
                text = stringResource(font.hintRes),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (isSelected) {
            Icon(painterResource(R.drawable.check), contentDescription = null)
        }
    }
}

@Composable
private fun <T> SegmentedOptions(
    options: List<T>,
    selected: T,
    label: @Composable (T) -> String,
    onSelect: (T) -> Unit,
) {
    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
        options.forEachIndexed { index, option ->
            SegmentedButton(
                selected = option == selected,
                onClick = { onSelect(option) },
                shape = SegmentedButtonDefaults.itemShape(index = index, count = options.size),
                colors = SegmentedButtonDefaults.colors(
                    activeContainerColor = MaterialTheme.colorScheme.onSurface,
                    activeContentColor = MaterialTheme.colorScheme.surface,
                ),
                icon = {},
                label = { Text(label(option)) },
            )
        }
    }
}

@Composable
private fun ThemeOption(
    mode: ReaderThemeMode,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    // "Automático" shows half Papel, half Noite.
    val light = ReaderTheme.PAPER.palette
    val dark = ReaderTheme.NIGHT.palette
    val (background, foreground) = when (mode) {
        ReaderThemeMode.SYSTEM -> splitBrush(light.background, dark.background) to splitBrush(light.foreground, dark.foreground)
        else -> mode.resolve(isSystemDark = false).palette.let { SolidColor(it.background) to SolidColor(it.foreground) }
    }
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick, role = Role.RadioButton)
            .padding(8.dp),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(56.dp)
                .border(
                    width = if (isSelected) 2.dp else 1.dp,
                    color = if (isSelected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.outlineVariant,
                    shape = CircleShape,
                )
                .padding(4.dp)
                .background(background, CircleShape),
        ) {
            Text(text = "Aa", style = TextStyle(brush = foreground), fontSize = 18.sp, fontWeight = FontWeight.Medium)
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = stringResource(mode.labelRes),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
        )
    }
}

/** Left half one colour, right half the other, with a hard edge in the middle. */
private fun splitBrush(left: Color, right: Color): Brush = Brush.horizontalGradient(
    0f to left, 0.5f to left, 0.5f to right, 1f to right,
)

@Preview
@Composable
private fun ReaderSettingsContentPreview() {
    MaterialTheme(colorScheme = ReaderTheme.PAPER.colorScheme(), typography = Typography, shapes = Shapes) {
        Surface(color = MaterialTheme.colorScheme.surfaceContainerLow) {
            ReaderSettingsContent(state = ReaderState(isLoading = false), onAction = {})
        }
    }
}

@Preview
@Composable
private fun ReaderSettingsContentNightPreview() {
    MaterialTheme(colorScheme = ReaderTheme.NIGHT.colorScheme(), typography = Typography, shapes = Shapes) {
        Surface(color = MaterialTheme.colorScheme.surfaceContainerLow) {
            ReaderSettingsContent(
                state = ReaderState(
                    isLoading = false,
                    themeMode = ReaderThemeMode.NIGHT,
                    font = ReaderFont.CLASSIC,
                    fontSizeIndex = 3,
                    lineSpacing = ReaderLineSpacing.RELAXED,
                    margin = ReaderMargin.NARROW,
                ),
                onAction = {},
            )
        }
    }
}
