@file:OptIn(ExperimentalMaterial3Api::class)

package br.guaranalabs.leitura_android.settings.presentation.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import br.guaranalabs.leitura_android.R
import br.guaranalabs.leitura_android.core.presentation.components.MainNavigationBar
import br.guaranalabs.leitura_android.core.presentation.components.MainTab
import br.guaranalabs.leitura_android.ui.theme.LeituraTheme

/**
 * "Ajustes", the third main section. Empty for now: the app's options (backup, languages,
 * reading defaults…) will live here. It gets its State, Action and ViewModel with the first option.
 */
@Composable
fun SettingsScreenRoot(
    onNavigateToSection: (MainTab) -> Unit,
) {
    SettingsScreen(
        bottomBar = { MainNavigationBar(selectedTab = MainTab.SETTINGS, onTabSelected = onNavigateToSection) },
    )
}

@Composable
fun SettingsScreen(
    modifier: Modifier = Modifier,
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
        bottomBar = bottomBar,
        modifier = modifier.fillMaxSize(),
    ) { innerPadding ->
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 32.dp),
        ) {
            Icon(
                painter = painterResource(R.drawable.tune),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(48.dp),
            )
            Text(
                text = stringResource(R.string.settings_empty_title),
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 16.dp),
            )
            Text(
                text = stringResource(R.string.settings_empty_description),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 8.dp),
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun SettingsScreenPreview() {
    LeituraTheme {
        SettingsScreen(
            bottomBar = { MainNavigationBar(selectedTab = MainTab.SETTINGS, onTabSelected = {}) },
        )
    }
}
