package com.imd.tripsplit.ui.screens.home

import com.imd.tripsplit.model.Trip
import com.imd.tripsplit.model.TripFilter
import com.imd.tripsplit.model.TripStatus

/**
 * Estado imutável da tela inicial (lista de viagens do usuário).
 */
data class HomeUiState(
    val trips: List<Trip> = emptyList(),
    val selectedFilter: TripFilter = TripFilter.ALL,
    val summaryTrip: Trip? = null,
) {
    val filteredTrips: List<Trip>
        get() =
            when (selectedFilter) {
                TripFilter.ALL -> trips
                TripFilter.ONGOING -> trips.filter { it.status == TripStatus.ONGOING }
                TripFilter.UPCOMING -> trips.filter { it.status == TripStatus.UPCOMING }
                TripFilter.FINISHED -> trips.filter { it.status == TripStatus.FINISHED }
            }
}
