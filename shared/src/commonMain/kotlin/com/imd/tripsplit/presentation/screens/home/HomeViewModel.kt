package com.imd.tripsplit.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.imd.tripsplit.data.TripRepository
import com.imd.tripsplit.data.UserRepository
import com.imd.tripsplit.model.Trip
import com.imd.tripsplit.model.TripFilter
import com.imd.tripsplit.model.User
import com.imd.tripsplit.ui.state.UiState
import com.imd.tripsplit.ui.state.toUiState
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class HomeViewModel(
    private val tripRepository: TripRepository = TripRepository,
    private val userRepository: UserRepository = UserRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private var carregamento: Job? = null

    init {
        carregarViagens()
    }

    /**
     * Carrega (ou recarrega) as viagens do usuário numa corrotina do [viewModelScope].
     * Também é usada pela ação "Tentar de novo" do estado de erro.
     */
    fun carregarViagens() {
        carregamento?.cancel()
        _uiState.update { it.copy(viagens = UiState.Carregando) }

        carregamento =
            viewModelScope.launch {
                combine(tripRepository.trips, userRepository.currentUser) { allTrips, user ->
                    filterTripsForUser(allTrips, user).toUiState()
                }.catch { erro ->
                    emit(UiState.Erro(erro.message ?: "Não foi possível carregar suas viagens."))
                }.collect { estado ->
                    _uiState.update { it.copy(viagens = estado) }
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
