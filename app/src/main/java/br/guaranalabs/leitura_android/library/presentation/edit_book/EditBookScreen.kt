@file:OptIn(ExperimentalMaterial3Api::class)

package br.guaranalabs.leitura_android.library.presentation.edit_book

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.guaranalabs.leitura_android.R
import br.guaranalabs.leitura_android.core.domain.model.BookLanguage
import br.guaranalabs.leitura_android.core.presentation.components.BookMetadataFields
import br.guaranalabs.leitura_android.core.presentation.util.ObserveAsEvents
import br.guaranalabs.leitura_android.ui.theme.LeituraTheme
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun EditBookScreenRoot(
    onNavigateBack: () -> Unit,
    viewModel: EditBookViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    ObserveAsEvents(viewModel.events) { event ->
        when (event) {
            EditBookEvent.NavigateBack -> onNavigateBack()
        }
    }

    EditBookScreen(
        state = state,
        onAction = viewModel::onAction,
    )
}

@Composable
fun EditBookScreen(
    state: EditBookState,
    onAction: (EditBookAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.edit_book_title)) },
                navigationIcon = {
                    IconButton(onClick = { onAction(EditBookAction.OnBackClicked) }) {
                        Icon(painterResource(R.drawable.close), stringResource(R.string.common_close))
                    }
                },
                actions = {
                    TextButton(
                        onClick = { onAction(EditBookAction.OnSaveClicked) },
                        enabled = !state.isLoading && !state.isSaving,
                    ) {
                        Text(stringResource(R.string.edit_book_save))
                    }
                },
            )
        },
        modifier = modifier.fillMaxSize(),
    ) { innerPadding ->
        if (state.isLoading) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                CircularProgressIndicator()
            }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
        ) {
            Text(
                text = stringResource(R.string.edit_book_hint),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 16.dp),
            )
            BookMetadataFields(
                title = state.title,
                author = state.author,
                language = state.language,
                description = state.description,
                onTitleChange = { onAction(EditBookAction.OnTitleChanged(it)) },
                onAuthorChange = { onAction(EditBookAction.OnAuthorChanged(it)) },
                onLanguageChange = { onAction(EditBookAction.OnLanguageChanged(it)) },
                onDescriptionChange = { onAction(EditBookAction.OnDescriptionChanged(it)) },
                showErrors = state.showErrors,
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun EditBookScreenPreview() {
    LeituraTheme {
        EditBookScreen(
            state = EditBookState(
                isLoading = false,
                title = "Dom Casmurro",
                author = "Machado de Assis",
                language = BookLanguage.PT_BR,
            ),
            onAction = {},
        )
    }
}
