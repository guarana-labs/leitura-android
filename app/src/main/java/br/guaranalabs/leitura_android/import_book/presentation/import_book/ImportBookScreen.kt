@file:OptIn(ExperimentalMaterial3Api::class)

package br.guaranalabs.leitura_android.import_book.presentation.import_book

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.guaranalabs.leitura_android.R
import br.guaranalabs.leitura_android.core.data.mock.MockBooks
import br.guaranalabs.leitura_android.core.domain.model.BookLanguage
import br.guaranalabs.leitura_android.core.presentation.util.ObserveAsEvents
import br.guaranalabs.leitura_android.import_book.domain.SourceBlock
import br.guaranalabs.leitura_android.import_book.domain.paginate
import br.guaranalabs.leitura_android.import_book.presentation.import_book.components.ExtractingContent
import br.guaranalabs.leitura_android.import_book.presentation.import_book.components.ImportReviewContent
import br.guaranalabs.leitura_android.import_book.presentation.import_book.components.ImportSelectContent
import br.guaranalabs.leitura_android.ui.theme.LeituraTheme
import org.koin.compose.viewmodel.koinViewModel

private const val EPUB_MIME_TYPE = "application/epub+zip"

@Composable
fun ImportBookScreenRoot(
    onNavigateBack: () -> Unit,
    onNavigateToBookDetail: (bookId: String) -> Unit,
    viewModel: ImportBookViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current

    // The system file picker: works with local files, Downloads, Drive... without storage permissions.
    val filePicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            viewModel.onAction(ImportBookAction.OnFileSelected(uri.toString(), context.displayName(uri)))
        }
    }

    ObserveAsEvents(viewModel.events) { event ->
        when (event) {
            ImportBookEvent.NavigateBack -> onNavigateBack()
            is ImportBookEvent.Navigate2BookDetail -> onNavigateToBookDetail(event.bookId)
        }
    }

    ImportBookScreen(
        state = state,
        onAction = { action ->
            when (action) {
                ImportBookAction.OnChooseFileClicked -> filePicker.launch(arrayOf(EPUB_MIME_TYPE))
                else -> viewModel.onAction(action)
            }
        },
    )
}

@Composable
fun ImportBookScreen(
    state: ImportBookState,
    onAction: (ImportBookAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val step = state.step

    // Back during the review returns to choosing a file instead of losing the screen.
    BackHandler(enabled = step !is ImportStep.Select) {
        onAction(ImportBookAction.OnCloseClicked)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(stringResource(R.string.import_title))
                        if (step is ImportStep.Review) {
                            Text(
                                text = step.draft.fileName,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { onAction(ImportBookAction.OnCloseClicked) }) {
                        Icon(painterResource(R.drawable.close), stringResource(R.string.common_close))
                    }
                },
            )
        },
        bottomBar = {
            if (step is ImportStep.Review) {
                SaveBar(
                    isSaving = step.isSaving,
                    onSaveClick = { onAction(ImportBookAction.OnSaveClicked) },
                )
            }
        },
        modifier = modifier.fillMaxSize(),
    ) { innerPadding ->
        AnimatedContent(
            targetState = step,
            // Animate between steps, not on every change inside a step (typing, progress).
            contentKey = { it::class },
            label = "import step",
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) { current ->
            when (current) {
                is ImportStep.Select -> ImportSelectContent(
                    error = current.error,
                    onChooseFileClick = { onAction(ImportBookAction.OnChooseFileClicked) },
                    modifier = Modifier.fillMaxSize(),
                )
                is ImportStep.Extracting -> ExtractingContent(
                    fileName = current.fileName,
                    progress = current.progress,
                    modifier = Modifier.fillMaxSize(),
                )
                is ImportStep.Review -> ImportReviewContent(
                    draft = current.draft,
                    showErrors = current.showErrors,
                    onAction = onAction,
                    modifier = Modifier
                        .fillMaxSize()
                        .imePadding(),
                )
            }
        }
    }
}

@Composable
private fun SaveBar(
    isSaving: Boolean,
    onSaveClick: () -> Unit,
) {
    Surface(color = MaterialTheme.colorScheme.surface) {
        Column(Modifier.navigationBarsPadding()) {
            HorizontalDivider()
            Button(
                onClick = onSaveClick,
                enabled = !isSaving,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .height(52.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (isSaving) {
                        CircularProgressIndicator(
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(12.dp))
                    }
                    Text(stringResource(if (isSaving) R.string.import_saving else R.string.import_save))
                }
            }
        }
    }
}

private fun Context.displayName(uri: Uri): String {
    contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
        if (cursor.moveToFirst()) {
            cursor.getString(0)?.let { return it }
        }
    }
    return uri.lastPathSegment.orEmpty()
}

@PreviewLightDark
@Composable
private fun ImportBookScreenSelectPreview() {
    LeituraTheme {
        ImportBookScreen(state = ImportBookState(), onAction = {})
    }
}

@PreviewLightDark
@Composable
private fun ImportBookScreenExtractingPreview() {
    LeituraTheme {
        ImportBookScreen(
            state = ImportBookState(ImportStep.Extracting(fileName = "alice.epub", progress = 0.45f)),
            onAction = {},
        )
    }
}

@PreviewLightDark
@Composable
private fun ImportBookScreenReviewPreview() {
    val sections = List(3) { List(4) { MockBooks.englishParagraphs }.flatten().map(SourceBlock::Text) }
    LeituraTheme {
        ImportBookScreen(
            state = ImportBookState(
                ImportStep.Review(
                    draft = ImportDraft(
                        fileName = "alice-in-wonderland.epub",
                        title = "Alice's Adventures in Wonderland",
                        author = "Lewis Carroll",
                        description = "",
                        language = BookLanguage.EN,
                        wordsPerPage = 400,
                        sections = sections,
                        coverPath = null,
                        isFixedLayout = false,
                        pages = paginate(sections, 400),
                    ),
                ),
            ),
            onAction = {},
        )
    }
}
