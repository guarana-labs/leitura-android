@file:OptIn(ExperimentalLayoutApi::class)

package br.guaranalabs.leitura_android.core.presentation.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import br.guaranalabs.leitura_android.R
import br.guaranalabs.leitura_android.core.domain.model.BookLanguage
import br.guaranalabs.leitura_android.ui.theme.LeituraTheme

/** Title, author, language and description: shared by the import and edit screens. */
@Composable
fun BookMetadataFields(
    title: String,
    author: String,
    language: BookLanguage,
    description: String,
    onTitleChange: (String) -> Unit,
    onAuthorChange: (String) -> Unit,
    onLanguageChange: (BookLanguage) -> Unit,
    onDescriptionChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    showErrors: Boolean = false,
) {
    val titleMissing = showErrors && title.isBlank()
    val textOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Next)

    Column(
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = modifier,
    ) {
        OutlinedTextField(
            value = title,
            onValueChange = onTitleChange,
            label = { Text(stringResource(R.string.book_form_title)) },
            isError = titleMissing,
            supportingText = if (titleMissing) {
                { Text(stringResource(R.string.book_form_title_required)) }
            } else {
                null
            },
            keyboardOptions = textOptions,
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )

        OutlinedTextField(
            value = author,
            onValueChange = onAuthorChange,
            label = { Text("${stringResource(R.string.book_form_author)} ${stringResource(R.string.common_optional)}") },
            keyboardOptions = textOptions.copy(capitalization = KeyboardCapitalization.Words),
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = stringResource(R.string.book_form_language),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                BookLanguage.entries.forEach { option ->
                    FilterChip(
                        selected = option == language,
                        onClick = { onLanguageChange(option) },
                        label = { Text(option.label()) },
                        leadingIcon = { LanguageFlag(option, Modifier.size(FilterChipDefaults.IconSize)) },
                    )
                }
            }
        }

        OutlinedTextField(
            value = description,
            onValueChange = onDescriptionChange,
            label = {
                Text("${stringResource(R.string.book_form_description)} ${stringResource(R.string.common_optional)}")
            },
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
            minLines = 3,
            maxLines = 8,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
fun BookLanguage.label(): String = nativeName ?: stringResource(R.string.language_other)

/** Round flag of the language (a globe for "Outros"). Decorative: the name is always shown next to it. */
@Composable
fun LanguageFlag(
    language: BookLanguage,
    modifier: Modifier = Modifier,
) {
    Image(
        painter = painterResource(language.flagRes),
        contentDescription = null,
        modifier = modifier,
    )
}

private val BookLanguage.flagRes: Int
    @DrawableRes get() = when (this) {
        BookLanguage.PT_BR -> R.drawable.flag_br
        BookLanguage.EN -> R.drawable.flag_gb
        BookLanguage.DE -> R.drawable.flag_de
        BookLanguage.OTHER -> R.drawable.flag_other
    }

@PreviewLightDark
@Composable
private fun BookMetadataFieldsPreview() {
    LeituraTheme {
        Surface {
            BookMetadataFields(
                title = "",
                author = "Lewis Carroll",
                language = BookLanguage.EN,
                description = "",
                onTitleChange = {},
                onAuthorChange = {},
                onLanguageChange = {},
                onDescriptionChange = {},
                showErrors = true,
                modifier = Modifier.padding(16.dp),
            )
        }
    }
}
