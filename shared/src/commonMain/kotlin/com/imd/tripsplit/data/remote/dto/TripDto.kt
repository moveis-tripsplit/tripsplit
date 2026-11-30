package com.imd.tripsplit.data.remote.dto

import com.imd.tripsplit.domain.model.Trip
import com.imd.tripsplit.domain.model.TripActivity
import com.imd.tripsplit.domain.model.TripStatus
import kotlinx.serialization.Serializable

/**
 * Viagem como trafega na API REST (/api/v1/trips).
 * Só a camada de dados conhece este formato; o domínio usa [Trip].
 */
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
    val participants: List<ParticipantResponseDto> = emptyList(),
    val activities: List<ActivityResponseDto> = emptyList(),
)

/** Converte a resposta da API para o modelo de domínio. */
fun TripDto.toTrip(): Trip =
    Trip(
        id = id,
        userId = userId,
        title = title,
        destination = destination.ifBlank { title },
        description = description,
        status = status.toTripStatus(),
        totalAmount = totalAmount,
        myBalance = myBalance,
        startDate = startDate,
        endDate = endDate,
        participants = participants.map { it.toParticipant() },
        activities = activities.map { it.toTripActivity() },
    )

/**
 * Converte a viagem do domínio para envio à API. As atividades não vão junto:
 * são enviadas pelas rotas próprias de atividades.
 */
fun Trip.toDto(): TripDto =
    TripDto(
        id = id,
        userId = userId,
        title = title,
        destination = destination,
        description = description,
        status = status.name,
        totalAmount = totalAmount,
        myBalance = myBalance,
        startDate = startDate,
        endDate = endDate,
        participants =
            participants.map { participant ->
                val request = participant.toRequestDto()
                ParticipantResponseDto(
                    id = participant.id,
                    tripId = id,
                    name = request.name,
                    email = request.email,
                    role = request.role,
                    contactOrPix = request.contactOrPix,
                    hasAccount = request.hasAccount,
                    userId = request.userId,
                    avatarUrl = participant.avatarUrl,
                    isCreator = request.isCreator,
                )
            },
    )

/** Converte uma atividade da API; o id do servidor fica guardado em [TripActivity.remoteId]. */
fun ActivityResponseDto.toTripActivity(localId: String = this.id): TripActivity =
    TripActivity(
        id = localId,
        title = title,
        dateHour = dateHour,
        location = location,
        estimatedCost = estimatedCost,
        participantIds = participantIds,
        remoteId = this.id,
    )

fun TripActivity.toActivityRequest(): ActivityRequestDto =
    ActivityRequestDto(
        title = title,
        dateHour = dateHour,
        location = location,
        estimatedCost = estimatedCost,
        participantIds = participantIds,
    )

/** Status desconhecido vindo do servidor não derruba o app: vira [TripStatus.UPCOMING]. */
private fun String.toTripStatus(): TripStatus = TripStatus.entries.firstOrNull { it.name.equals(this, ignoreCase = true) } ?: TripStatus.UPCOMING
