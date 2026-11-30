package com.imd.tripsplit.presentation.screens.home.trip.despesas

import com.imd.tripsplit.domain.model.Despesa
import com.imd.tripsplit.domain.model.Participant

/**
 * Estado imutável da tela de acertos de uma despesa.
 */
data class TelaDeAcertosUiState(
    val despesa: Despesa? = null,
    val participantes: List<Participant> = emptyList(),
)
