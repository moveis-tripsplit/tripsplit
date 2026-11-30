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
