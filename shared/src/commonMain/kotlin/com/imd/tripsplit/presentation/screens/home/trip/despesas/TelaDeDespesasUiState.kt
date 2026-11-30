package com.imd.tripsplit.presentation.screens.home.trip.despesas

import com.imd.tripsplit.domain.model.Despesa
import com.imd.tripsplit.domain.model.Participant
import com.imd.tripsplit.presentation.state.UiState

/**
 * Estado imutável da tela de despesas de uma viagem.
 */
data class TelaDeDespesasUiState(
    val tripId: String = "",
    val nomeViagem: String = "Viagem",
    val despesas: UiState<List<Despesa>> = UiState.Carregando,
    val participantes: List<Participant> = emptyList(),
    val meuSaldo: Double = 0.0,
) {
    val totalViagem: Double
        get() =
            when (despesas) {
                is UiState.Sucesso -> despesas.dados.sumOf { it.valorTotal }
                UiState.Carregando, UiState.Vazio, is UiState.Erro -> 0.0
            }
}
