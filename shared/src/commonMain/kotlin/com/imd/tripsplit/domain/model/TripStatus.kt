package com.imd.tripsplit.domain.model

import kotlinx.serialization.Serializable

@Serializable
enum class TripStatus {
    ONGOING,
    UPCOMING,
    FINISHED
}
