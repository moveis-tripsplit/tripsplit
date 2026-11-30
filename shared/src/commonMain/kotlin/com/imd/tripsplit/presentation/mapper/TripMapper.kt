package com.imd.tripsplit.presentation.mapper

import com.imd.tripsplit.domain.model.Trip
import com.imd.tripsplit.presentation.screens.home.trip.CreateTripUiState

fun Trip.toUiState(): CreateTripUiState =
    CreateTripUiState(
        title = title,
        description = description,
        startDate = startDate,
        endDate = endDate,
        activities = activities,
        participants =
            participants.map { p ->
                val isThisCreator = isCreator(p)
                p.toTripParticipant().copy(
                    isCreator = isThisCreator,
                    isOrganizer = if (isThisCreator) true else p.isOrganizer,
                    role = if (isThisCreator) "Organizador" else p.role,
                )
            },
    )
