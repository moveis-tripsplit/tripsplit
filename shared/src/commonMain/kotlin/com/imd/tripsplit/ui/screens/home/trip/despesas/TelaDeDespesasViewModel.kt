package com.imd.tripsplit.ui.screens.home.trip.despesas

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.imd.tripsplit.data.DespesasRepository
import com.imd.tripsplit.data.DespesasRepositoryImpl
import com.imd.tripsplit.data.TripRepository
import com.imd.tripsplit.model.Despesa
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

class TelaDeDespesasViewModel(
    private val tripId: String,
    private val despesasRepository: DespesasRepository = DespesasRepositoryImpl,
    private val tripRepository: TripRepository = TripRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(TelaDeDespesasUiState(tripId = tripId))
    val uiState: StateFlow<TelaDeDespesasUiState> = _uiState.asStateFlow()

    private var carregamento: Job? = null

    init {
        carregarDespesas()
    }

    /**
     * Carrega (ou recarrega) a viagem e suas despesas numa corrotina do [viewModelScope].
     * Também é usada pela ação "Tentar de novo" do estado de erro.
     */
    fun carregarDespesas() {
        carregamento?.cancel()
        _uiState.update { it.copy(despesas = UiState.Carregando) }

        carregamento =
            viewModelScope.launch {
                combine(
                    tripRepository.trips,
                    despesasRepository.observarDespesas(tripId),
                ) { trips, despesas ->
                    val trip = trips.find { it.id == tripId }
                    _uiState.value.copy(
                        nomeViagem = trip?.title ?: "Viagem",
                        participantes = trip?.participants ?: emptyList(),
                        despesas = despesas.toUiState(),
                    )
                }.catch { erro ->
                    emit(
                        _uiState.value.copy(
                            despesas = UiState.Erro(erro.message ?: "Não foi possível carregar as despesas."),
                        ),
                    )
                }.collect { estado ->
                    _uiState.update {
                        it.copy(
                            nomeViagem = estado.nomeViagem,
                            participantes = estado.participantes,
                            despesas = estado.despesas,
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
