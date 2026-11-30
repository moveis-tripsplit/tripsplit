package com.imd.tripsplit.ui.screens.home.trip.despesas

import com.imd.tripsplit.model.Despesa
import com.imd.tripsplit.model.Participant

/**
 * Estado imutável da tela de acertos de uma despesa.
 */
data class TelaDeAcertosUiState(
    val despesa: Despesa? = null,
    val participantes: List<Participant> = emptyList(),
)
