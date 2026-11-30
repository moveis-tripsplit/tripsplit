package com.imd.tripsplit.domain.model

import kotlinx.serialization.Serializable

/**
 * Representa uma atividade no roteiro da viagem.
 * Observação: O usuário pode criar a viagem sem atividades e adicioná-las posteriormente.
 */
@Serializable
data class TripActivity(
    val id: String,
    val title: String,
    val dateHour: String,
    val location: String,
    val estimatedCost: Double? = null,
    val participantIds: List<String> = emptyList(),
    val remoteId: String? = null,
)
