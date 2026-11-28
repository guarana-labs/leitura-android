@file:OptIn(ExperimentalMaterial3Api::class)

package br.guaranalabs.leitura_android.settings.presentation.settings

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.guaranalabs.leitura_android.R
import br.guaranalabs.leitura_android.core.presentation.components.MainNavigationBar
import br.guaranalabs.leitura_android.core.presentation.components.MainTab
import br.guaranalabs.leitura_android.core.presentation.util.ObserveAsEvents
import br.guaranalabs.leitura_android.dictionary.domain.DictionaryError
import br.guaranalabs.leitura_android.dictionary.domain.InstalledDictionary
import br.guaranalabs.leitura_android.ui.theme.LeituraTheme
import kotlinx.coroutines.launch
import org.koin.compose.viewmodel.koinViewModel
import java.text.NumberFormat
import java.util.Locale

@Composable
fun SettingsScreenRoot(
    onNavigateToSection: (MainTab) -> Unit,
    viewModel: SettingsViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val resources = LocalResources.current

    // WikDict files have no standard MIME type (often application/octet-stream), so any file is offered.
    val filePicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) viewModel.onAction(SettingsAction.OnDictionaryFileSelected(uri.toString()))
    }

    ObserveAsEvents(viewModel.events) { event ->
        val message = when (event) {
            SettingsEvent.ShowDictionaryInstalled -> R.string.dictionary_installed
            is SettingsEvent.ShowDictionaryError -> when (event.error) {
                DictionaryError.NOT_A_DICTIONARY -> R.string.dictionary_error_not_dictionary
                DictionaryError.NOT_ENGLISH -> R.string.dictionary_error_not_english
                DictionaryError.COPY_FAILED -> R.string.dictionary_error_copy
            }
        }
        scope.launch { snackbarHostState.showSnackbar(resources.getString(message)) }
    }

    SettingsScreen(
        state = state,
        onAction = { action ->
            when (action) {
                SettingsAction.OnImportDictionaryClicked -> filePicker.launch(arrayOf("*/*"))
                else -> viewModel.onAction(action)
            }
        },
        snackbarHostState = snackbarHostState,
        bottomBar = { MainNavigationBar(selectedTab = MainTab.SETTINGS, onTabSelected = onNavigateToSection) },
    )
}

/** "Ajustes", the third main section. For now it only holds the dictionary. */
@Composable
fun SettingsScreen(
    state: SettingsState,
    onAction: (SettingsAction) -> Unit,
    modifier: Modifier = Modifier,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    bottomBar: @Composable () -> Unit = {},
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.settings_title),
                        style = MaterialTheme.typography.headlineMedium,
                    )
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = bottomBar,
        modifier = modifier.fillMaxSize(),
    ) { innerPadding ->
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(innerPadding)
                .padding(horizontal = 16.dp, vertical = 8.dp),
        ) {
            Text(
                text = stringResource(R.string.settings_dictionaries),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(horizontal = 4.dp),
            )
            if (!state.isLoading) {
                DictionaryCard(
                    dictionary = state.dictionary,
                    isInstalling = state.isInstallingDictionary,
                    onImport = { onAction(SettingsAction.OnImportDictionaryClicked) },
                    onRemove = { onAction(SettingsAction.OnRemoveDictionaryClicked) },
                )
            }
        }
    }

    if (state.showRemoveDictionaryDialog) {
        AlertDialog(
            onDismissRequest = { onAction(SettingsAction.OnDismissRemoveDictionary) },
            title = { Text(stringResource(R.string.dictionary_remove_title)) },
            text = { Text(stringResource(R.string.dictionary_remove_message)) },
            confirmButton = {
                TextButton(onClick = { onAction(SettingsAction.OnRemoveDictionaryConfirmed) }) {
                    Text(stringResource(R.string.dictionary_remove))
                }
            },
            dismissButton = {
                TextButton(onClick = { onAction(SettingsAction.OnDismissRemoveDictionary) }) {
                    Text(stringResource(R.string.common_cancel))
                }
            },
        )
    }
}

@Composable
private fun DictionaryCard(
    dictionary: InstalledDictionary?,
    isInstalling: Boolean,
    onImport: () -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier,
) {
    OutlinedCard(modifier = modifier.fillMaxWidth()) {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(16.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    painter = painterResource(R.drawable.dictionary),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(24.dp),
                )
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 16.dp),
                ) {
                    Text(
                        text = stringResource(R.string.dictionary_en_pt),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(
                        text = when {
                            isInstalling -> stringResource(R.string.dictionary_installing)
                            dictionary != null -> pluralStringResource(
                                R.plurals.dictionary_word_count,
                                dictionary.wordCount,
                                NumberFormat.getIntegerInstance(Locale.forLanguageTag("pt-BR")).format(dictionary.wordCount),
                            )
                            else -> stringResource(R.string.dictionary_not_installed)
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (dictionary != null && !isInstalling) {
                    IconButton(onClick = onRemove) {
                        Icon(
                            painter = painterResource(R.drawable.delete),
                            contentDescription = stringResource(R.string.dictionary_remove),
                        )
                    }
                }
            }

            when {
                isInstalling -> LinearProgressIndicator(modifier = Modifier.fillMaxWidth())

                dictionary == null -> {
                    Text(
                        text = stringResource(R.string.dictionary_how_to),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    FilledTonalButton(
                        onClick = onImport,
                        modifier = Modifier.align(Alignment.End),
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.file_upload),
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = stringResource(R.string.dictionary_import),
                            modifier = Modifier.padding(start = 8.dp),
                        )
                    }
                }

                // CC BY-SA asks for visible credit wherever the data is used.
                else -> Text(
                    text = stringResource(R.string.dictionary_credit),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun SettingsScreenPreview() {
    LeituraTheme {
        SettingsScreen(
            state = SettingsState(isLoading = false),
            onAction = {},
            bottomBar = { MainNavigationBar(selectedTab = MainTab.SETTINGS, onTabSelected = {}) },
        )
    }
}

@PreviewLightDark
@Composable
private fun SettingsScreenInstalledPreview() {
    LeituraTheme {
        SettingsScreen(
            state = SettingsState(isLoading = false, dictionary = InstalledDictionary(wordCount = 68_427)),
            onAction = {},
            bottomBar = { MainNavigationBar(selectedTab = MainTab.SETTINGS, onTabSelected = {}) },
        )
    }
}
