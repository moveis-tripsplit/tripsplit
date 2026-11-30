package com.imd.tripsplit.ui.screens.home

import com.imd.tripsplit.model.Trip
import com.imd.tripsplit.model.TripFilter
import com.imd.tripsplit.model.TripStatus
import com.imd.tripsplit.ui.state.UiState

/**
 * Estado imutável da tela inicial (lista de viagens do usuário).
 */
data class HomeUiState(
    val viagens: UiState<List<Trip>> = UiState.Carregando,
    val selectedFilter: TripFilter = TripFilter.ALL,
    val summaryTrip: Trip? = null,
)

/**
 * Aplica o filtro de status sobre a lista de viagens carregadas.
 */
fun List<Trip>.filteredBy(filter: TripFilter): List<Trip> =
    when (filter) {
        TripFilter.ALL -> this
        TripFilter.ONGOING -> filter { it.status == TripStatus.ONGOING }
        TripFilter.UPCOMING -> filter { it.status == TripStatus.UPCOMING }
        TripFilter.FINISHED -> filter { it.status == TripStatus.FINISHED }
    }
