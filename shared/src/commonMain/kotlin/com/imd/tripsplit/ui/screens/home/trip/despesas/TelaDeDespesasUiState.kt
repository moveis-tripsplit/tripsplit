package com.imd.tripsplit.ui.screens.home.trip.despesas

import com.imd.tripsplit.model.Despesa
import com.imd.tripsplit.model.Participant

/**
 * Estado imutável da tela de despesas de uma viagem.
 */
data class TelaDeDespesasUiState(
    val tripId: String = "",
    val nomeViagem: String = "Viagem",
    val despesas: List<Despesa> = emptyList(),
    val participantes: List<Participant> = emptyList(),
    val meuSaldo: Double = 0.0,
) {
    val totalViagem: Double
        get() = despesas.sumOf { it.valorTotal }
}
