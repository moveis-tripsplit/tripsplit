package com.imd.tripsplit.data.storage

import com.imd.tripsplit.domain.model.Cobranca
import com.imd.tripsplit.domain.model.Despesa
import com.imd.tripsplit.domain.model.Trip
import com.imd.tripsplit.domain.model.User
import kotlinx.serialization.Serializable

@Serializable
data class AppDatabaseData(
    val users: List<User> = emptyList(),
    val trips: List<Trip> = emptyList(),
    val currentUserId: String? = null,
    val despesas: List<Despesa> = emptyList(),
    val cobrancas: List<Cobranca> = emptyList(),
    /** Ids das cobranças salvas no aparelho que ainda não foram enviadas ao backend. */
    val cobrancasPendentesDeEnvio: Set<String> = emptySet(),
)
