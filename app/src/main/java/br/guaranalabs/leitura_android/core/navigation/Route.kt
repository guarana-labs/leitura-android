package br.guaranalabs.leitura_android.core.navigation

import kotlinx.serialization.Serializable

sealed interface Route {
    @Serializable
    data object Library : Route

    /** "Palavras", the second main section (bottom navigation). */
    @Serializable
    data object Words : Route

    /** "Ajustes", the third main section (bottom navigation). */
    @Serializable
    data object Settings : Route

    @Serializable
    data class BookDetail(val bookId: String) : Route

    @Serializable
    data class EditBook(val bookId: String) : Route

    @Serializable
    data object ImportBook : Route

    @Serializable
    data class Reader(val bookId: String, val pageNumber: Int) : Route
}
