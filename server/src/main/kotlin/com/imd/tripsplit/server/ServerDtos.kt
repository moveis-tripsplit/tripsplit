package com.imd.tripsplit.server

import kotlinx.serialization.Serializable

// Contrato JSON da API REST do TripSplit (/api/v1).
// O aplicativo tem os seus próprios DTOs equivalentes em shared/.../data/remote/dto.

@Serializable
data class TripDto(
    val id: String,
    val userId: String = "",
    val title: String,
    val destination: String = "",
    val description: String = "",
    val status: String = "UPCOMING",
    val totalAmount: Double = 0.0,
    val myBalance: Double = 0.0,
    val startDate: String,
    val endDate: String,
    val participants: List<ParticipantDto> = emptyList(),
    val activities: List<ActivityDto> = emptyList(),
)

@Serializable
data class ParticipantDto(
    val id: String,
    val tripId: String,
    val name: String,
    val email: String? = null,
    val role: String = "Participante",
    val contactOrPix: String? = null,
    val hasAccount: Boolean = false,
    val userId: String? = null,
    val avatarUrl: String? = null,
    val isCreator: Boolean = false,
)

@Serializable
data class ParticipantRequest(
    val id: String? = null,
    val name: String,
    val email: String? = null,
    val role: String = "Participante",
    val contactOrPix: String? = null,
    val hasAccount: Boolean = false,
    val userId: String? = null,
    val isCreator: Boolean = false,
)

@Serializable
data class ActivityDto(
    val id: String,
    val title: String,
    val dateHour: String,
    val location: String,
    val estimatedCost: Double? = null,
    val participantIds: List<String> = emptyList(),
)

@Serializable
data class ActivityRequest(
    val title: String,
    val dateHour: String,
    val location: String,
    val estimatedCost: Double? = null,
    val participantIds: List<String> = emptyList(),
)

@Serializable
data class ErrorResponse(
    val message: String,
)

/**
 * Cobrança feita pelo responsável por uma despesa (credor) a um participante que ainda deve (devedor).
 * Os ids de credor e devedor são ids de participante da viagem.
 *
 * Status: PENDENTE → AGUARDANDO_CONFIRMACAO (devedor informou que pagou) → PAGA (credor confirmou).
 * O credor também pode voltar uma cobrança para PENDENTE quando não recebeu o valor.
 */
@Serializable
data class CobrancaDto(
    val id: String,
    val tripId: String,
    val despesaId: String,
    val activityId: String? = null,
    val descricao: String,
    val credorId: String,
    val devedorId: String,
    val valor: Double,
    val criadaEm: Long,
    val status: String = "PENDENTE",
)
