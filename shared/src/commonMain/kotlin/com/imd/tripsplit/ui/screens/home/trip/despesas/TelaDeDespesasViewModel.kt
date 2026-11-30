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

class TelaDeDespesasViewModel(
    private val tripId: String,
    private val despesasRepository: DespesasRepository = DespesasRepositoryImpl,
    tripRepository: TripRepository = TripRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(TelaDeDespesasUiState(tripId = tripId))
    val uiState: StateFlow<TelaDeDespesasUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                tripRepository.trips,
                despesasRepository.observarDespesas(tripId),
            ) { trips, despesas ->
                trips.find { it.id == tripId } to despesas
            }.collect { (trip, despesas) ->
                _uiState.update {
                    it.copy(
                        nomeViagem = trip?.title ?: "Viagem",
                        participantes = trip?.participants ?: emptyList(),
                        despesas = despesas,
                    )
                }
            }
        }
    }

    fun salvarDespesa(despesa: Despesa) {
        viewModelScope.launch {
            despesasRepository.adicionar(despesa)
        }
    }

    fun editarDespesa(despesa: Despesa) {
        viewModelScope.launch {
            despesasRepository.atualizar(despesa)
        }
    }

    fun excluirDespesa(despesa: Despesa) {
        viewModelScope.launch {
            despesasRepository.excluir(despesa.id)
        }
    }
}
