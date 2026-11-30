package com.imd.tripsplit.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.imd.tripsplit.data.TripRepository
import com.imd.tripsplit.data.UserRepository
import com.imd.tripsplit.model.Trip
import com.imd.tripsplit.model.TripFilter
import com.imd.tripsplit.model.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class HomeViewModel(
    tripRepository: TripRepository = TripRepository,
    userRepository: UserRepository = UserRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(tripRepository.trips, userRepository.currentUser) { allTrips, user ->
                filterTripsForUser(allTrips, user)
            }.collect { userTrips ->
                _uiState.update { it.copy(trips = userTrips) }
            }
        }
    }

    fun onFilterSelected(filter: TripFilter) {
        _uiState.update { it.copy(selectedFilter = filter) }
    }

    fun onShowTripSummary(trip: Trip) {
        _uiState.update { it.copy(summaryTrip = trip) }
    }

    fun onDismissTripSummary() {
        _uiState.update { it.copy(summaryTrip = null) }
    }

    private fun filterTripsForUser(
        allTrips: List<Trip>,
        user: User?,
    ): List<Trip> {
        if (user == null) return allTrips

        val uid = user.id
        val uEmail = user.email.trim()

        return allTrips.filter { trip ->
            trip.userId == uid ||
                trip.userId.isBlank() ||
                trip.participants.any { p ->
                    (p.userId != null && p.userId == uid) ||
                        (
                            !p.email.isNullOrBlank() &&
                                p.email.trim().equals(
                                    uEmail,
                                    ignoreCase = true
                                )
                        )
                }
        }
    }
}
