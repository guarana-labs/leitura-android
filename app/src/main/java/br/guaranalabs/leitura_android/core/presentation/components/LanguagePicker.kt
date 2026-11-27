@file:OptIn(ExperimentalMaterial3Api::class)

package br.guaranalabs.leitura_android.core.presentation.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import br.guaranalabs.leitura_android.R
import br.guaranalabs.leitura_android.core.domain.model.BookLanguage
import br.guaranalabs.leitura_android.ui.theme.LeituraTheme

/**
 * Looks like the other text fields; tapping it opens a bottom sheet with the languages.
 * The mobile version of the web's language select.
 */
@Composable
fun LanguagePicker(
    selected: BookLanguage,
    onSelect: (BookLanguage) -> Unit,
    modifier: Modifier = Modifier,
) {
    var isSheetOpen by remember { mutableStateOf(false) }

    Box(modifier) {
        OutlinedTextField(
            value = selected.label(),
            onValueChange = {},
            readOnly = true,
            label = { Text(stringResource(R.string.book_form_language)) },
            leadingIcon = { LanguageFlag(selected, Modifier.size(20.dp)) },
            trailingIcon = { Icon(painterResource(R.drawable.arrow_drop_down), contentDescription = null) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        // A read-only field doesn't react to taps by itself: this layer opens the sheet.
        // (Top padding: the floating label sits above the field's border.)
        Box(
            Modifier
                .matchParentSize()
                .padding(top = 8.dp)
                .clip(MaterialTheme.shapes.extraSmall)
                .clickable(role = Role.DropdownList) { isSheetOpen = true },
        )
    }

    if (isSheetOpen) {
        ModalBottomSheet(onDismissRequest = { isSheetOpen = false }) {
            LanguageOptions(
                selected = selected,
                onSelect = { language ->
                    onSelect(language)
                    isSheetOpen = false
                },
            )
        }
    }
}

@Composable
private fun LanguageOptions(
    selected: BookLanguage,
    onSelect: (BookLanguage) -> Unit,
) {
    Column(Modifier.navigationBarsPadding().padding(bottom = 16.dp)) {
        Text(
            text = stringResource(R.string.book_form_language),
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(start = 24.dp, end = 24.dp, bottom = 8.dp),
        )
        BookLanguage.entries.forEach { language ->
            val isSelected = language == selected
            ListItem(
                headlineContent = {
                    Text(
                        text = language.label(),
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                    )
                },
                leadingContent = { LanguageFlag(language, Modifier.size(28.dp)) },
                trailingContent = if (isSelected) {
                    { Icon(painterResource(R.drawable.check), contentDescription = null) }
                } else {
                    null
                },
                colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                modifier = Modifier
                    .padding(horizontal = 8.dp)
                    .clip(MaterialTheme.shapes.medium)
                    .clickable(role = Role.RadioButton) { onSelect(language) },
            )
        }
    }
}

@Composable
fun BookLanguage.label(): String = nativeName ?: stringResource(R.string.language_other)

/**
 * Round flag of the language. "Outros" has no flag: a plain globe icon, in the muted text colour,
 * since an unspecified language isn't worth drawing attention to. Decorative: the name is always
 * shown next to it.
 */
@Composable
fun LanguageFlag(
    language: BookLanguage,
    modifier: Modifier = Modifier,
) {
    val flag = language.flagRes
    if (flag == null) {
        Icon(
            painter = painterResource(R.drawable.language),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = modifier,
        )
    } else {
        Image(
            painter = painterResource(flag),
            contentDescription = null,
            modifier = modifier,
        )
    }
}

private val BookLanguage.flagRes: Int?
    @DrawableRes get() = when (this) {
        BookLanguage.PT_BR -> R.drawable.flag_br
        BookLanguage.EN -> R.drawable.flag_gb
        BookLanguage.DE -> R.drawable.flag_de
        BookLanguage.OTHER -> null
    }

@PreviewLightDark
@Composable
private fun LanguagePickerPreview() {
    LeituraTheme {
        Surface {
            LanguagePicker(selected = BookLanguage.EN, onSelect = {}, modifier = Modifier.padding(16.dp))
        }
    }
}

@PreviewLightDark
@Composable
private fun LanguageOptionsPreview() {
    LeituraTheme {
        Surface(color = MaterialTheme.colorScheme.surfaceContainerLow) {
            LanguageOptions(selected = BookLanguage.PT_BR, onSelect = {})
        }
    }
}
