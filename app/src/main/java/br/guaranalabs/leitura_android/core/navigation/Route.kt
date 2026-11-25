package br.guaranalabs.leitura_android.core.navigation

import kotlinx.serialization.Serializable

sealed interface Route {
    @Serializable
    data object Library : Route
}
