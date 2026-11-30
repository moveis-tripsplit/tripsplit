package com.imd.tripsplit.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class ParticipantRequestDto(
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
data class ParticipantResponseDto(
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

fun ParticipantResponseDto.toParticipant(): com.imd.tripsplit.domain.model.Participant =
    com.imd.tripsplit.domain.model.Participant(
        id = id,
        name = name,
        email = email,
        avatarUrl = avatarUrl,
        role = role,
        isOrganizer = isCreator || role.equals("Organizador", ignoreCase = true),
        contactOrPix = contactOrPix,
        hasAccount = hasAccount,
        userId = userId,
        isCreator = isCreator,
    )

fun com.imd.tripsplit.domain.model.Participant.toRequestDto(): ParticipantRequestDto =
    ParticipantRequestDto(
        id = id,
        name = name,
        email = email,
        role = role,
        contactOrPix = contactOrPix,
        hasAccount = hasAccount,
        userId = userId,
        isCreator = isCreator,
    )
