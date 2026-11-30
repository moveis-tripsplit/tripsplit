package com.imd.tripsplit.presentation.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.imd.tripsplit.domain.model.Trip
import com.imd.tripsplit.domain.model.TripFilter
import com.imd.tripsplit.domain.model.User
import com.imd.tripsplit.domain.repository.TripRepository
import com.imd.tripsplit.domain.repository.UserRepository
import com.imd.tripsplit.presentation.state.UiState
import com.imd.tripsplit.presentation.state.toUiState
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import com.imd.tripsplit.domain.repository.DespesasRepository

class HomeViewModel(
    private val tripRepository: TripRepository,
    private val userRepository: UserRepository,
    private val despesasRepository: DespesasRepository,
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
                combine(
                    tripRepository.trips,
                    userRepository.currentUser,
                    despesasRepository.observarTotaisPorViagem(),
                ) { allTrips, user, totaisPorViagem ->
                    val viagens = filterTripsForUser(allTrips, user).map { trip ->
                        trip.copy(totalAmount = totaisPorViagem[trip.id] ?: 0.0)
                    }

                    viagens.toUiState()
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
