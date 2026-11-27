package br.guaranalabs.leitura_android.core.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import br.guaranalabs.leitura_android.import_book.presentation.import_book.ImportBookScreenRoot
import br.guaranalabs.leitura_android.library.presentation.book_detail.BookDetailScreenRoot
import br.guaranalabs.leitura_android.library.presentation.edit_book.EditBookScreenRoot
import br.guaranalabs.leitura_android.library.presentation.library.LibraryScreenRoot
import br.guaranalabs.leitura_android.core.presentation.components.MainTab
import br.guaranalabs.leitura_android.reader.presentation.reader.ReaderScreenRoot
import br.guaranalabs.leitura_android.settings.presentation.settings.SettingsScreenRoot
import br.guaranalabs.leitura_android.vocabulary.presentation.words.WordsScreenRoot

@Composable
fun NavigationRoot(modifier: Modifier = Modifier) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Route.Library,
        modifier = modifier,
    ) {
        composable<Route.Library> {
            LibraryScreenRoot(
                onNavigateToBookDetail = { navController.navigate(Route.BookDetail(it)) },
                onNavigateToReader = { bookId, page -> navController.navigate(Route.Reader(bookId, page)) },
                onNavigateToEditBook = { navController.navigate(Route.EditBook(it)) },
                onNavigateToImportBook = { navController.navigate(Route.ImportBook) },
                onNavigateToSection = navController::navigateToSection,
            )
        }

        composable<Route.Words> {
            WordsScreenRoot(onNavigateToSection = navController::navigateToSection)
        }

        composable<Route.Settings> {
            SettingsScreenRoot(onNavigateToSection = navController::navigateToSection)
        }

        composable<Route.BookDetail> {
            BookDetailScreenRoot(
                onNavigateBack = { navController.navigateUp() },
                onNavigateToReader = { bookId, page -> navController.navigate(Route.Reader(bookId, page)) },
                onNavigateToEditBook = { navController.navigate(Route.EditBook(it)) },
            )
        }

        composable<Route.EditBook> {
            EditBookScreenRoot(onNavigateBack = { navController.navigateUp() })
        }

        composable<Route.ImportBook> {
            ImportBookScreenRoot(
                onNavigateBack = { navController.navigateUp() },
                onNavigateToBookDetail = { bookId ->
                    // Replace the import screen, so back from the new book goes to the library.
                    navController.navigate(Route.BookDetail(bookId)) {
                        popUpTo<Route.ImportBook> { inclusive = true }
                    }
                },
            )
        }

        composable<Route.Reader> {
            ReaderScreenRoot(onNavigateBack = { navController.navigateUp() })
        }
    }
}

/**
 * Switches main section (bottom navigation) the Android way: one copy of each section, its
 * scroll and search kept when coming back, and the back button from any section returns to the library.
 */
private fun NavController.navigateToSection(tab: MainTab) {
    val route = when (tab) {
        MainTab.LIBRARY -> Route.Library
        MainTab.WORDS -> Route.Words
        MainTab.SETTINGS -> Route.Settings
    }
    navigate(route) {
        popUpTo<Route.Library> { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
