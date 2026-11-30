package com.imd.tripsplit.ui.screens.home.trip.despesas

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.imd.tripsplit.data.DespesasRepository
import com.imd.tripsplit.data.DespesasRepositoryImpl
import com.imd.tripsplit.data.TripRepository
import com.imd.tripsplit.model.Despesa
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class TelaDeAcertosViewModel(
    private val tripId: String,
    private val despesaId: String,
    private val despesasRepository: DespesasRepository = DespesasRepositoryImpl,
    tripRepository: TripRepository = TripRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(TelaDeAcertosUiState())
    val uiState: StateFlow<TelaDeAcertosUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                tripRepository.trips,
                despesasRepository.observarDespesas(tripId),
            ) { trips, despesas ->
                trips.find { it.id == tripId } to despesas.find { it.id == despesaId }
            }.collect { (trip, despesa) ->
                _uiState.update {
                    it.copy(
                        despesa = despesa,
                        participantes = trip?.participants ?: emptyList(),
                    )
                }
            }
        }
    }

    fun atualizarDespesa(despesa: Despesa) {
        viewModelScope.launch {
            despesasRepository.atualizar(despesa)
        }
    }
}
