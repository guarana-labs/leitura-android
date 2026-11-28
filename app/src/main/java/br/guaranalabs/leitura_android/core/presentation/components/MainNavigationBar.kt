package br.guaranalabs.leitura_android.core.presentation.components

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import br.guaranalabs.leitura_android.R
import br.guaranalabs.leitura_android.ui.theme.LeituraTheme

/** The app's main sections, one tap away at the bottom of the screen. */
enum class MainTab(@param:StringRes val labelRes: Int, @param:DrawableRes val iconRes: Int) {
    LIBRARY(R.string.nav_library, R.drawable.local_library),
    WORDS(R.string.nav_words, R.drawable.dictionary),
    SETTINGS(R.string.nav_settings, R.drawable.tune),
}

/**
 * Bottom navigation between the main sections. Each section's screen puts it in its own Scaffold
 * (so the FAB and the snackbar sit above it); the other screens (book, reader…) don't show it.
 */
@Composable
fun MainNavigationBar(
    selectedTab: MainTab,
    onTabSelected: (MainTab) -> Unit,
) {
    NavigationBar {
        MainTab.entries.forEach { tab ->
            NavigationBarItem(
                selected = tab == selectedTab,
                onClick = { if (tab != selectedTab) onTabSelected(tab) },
                icon = { Icon(painterResource(tab.iconRes), contentDescription = null) },
                label = { Text(stringResource(tab.labelRes)) },
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun MainNavigationBarPreview() {
    LeituraTheme {
        MainNavigationBar(selectedTab = MainTab.LIBRARY, onTabSelected = {})
    }
}
