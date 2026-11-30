
package com.imd.tripsplit.presentation.navigation

import kotlinx.serialization.Serializable

sealed interface Route {
    @Serializable
    data object Login : Route

    @Serializable
    data object Register : Route

    @Serializable
    data object Home : Route

    @Serializable
    data object Perfil : Route

    @Serializable
    data class TripDetail(
        val tripId: String
    ) : Route

    @Serializable
    data class TripExpenses(
        val tripId: String
    ) : Route

    @Serializable
    data class DespesaAcertos(
        val tripId: String,
        val despesaId: String
    ) : Route

    @Serializable
    data object NewTrip : Route
}
