package br.guaranalabs.leitura_android.core.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import br.guaranalabs.leitura_android.import_book.presentation.import_book.ImportBookScreenRoot
import br.guaranalabs.leitura_android.library.presentation.book_detail.BookDetailScreenRoot
import br.guaranalabs.leitura_android.library.presentation.edit_book.EditBookScreenRoot
import br.guaranalabs.leitura_android.library.presentation.library.LibraryScreenRoot
import br.guaranalabs.leitura_android.reader.presentation.reader.ReaderScreenRoot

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
            )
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
