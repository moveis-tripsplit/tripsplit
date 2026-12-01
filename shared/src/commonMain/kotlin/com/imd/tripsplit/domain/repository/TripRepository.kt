package com.imd.tripsplit.domain.repository

import com.imd.tripsplit.domain.model.Participant
import com.imd.tripsplit.domain.model.Trip
import com.imd.tripsplit.domain.model.TripActivity
import com.imd.tripsplit.domain.model.User
import kotlinx.coroutines.flow.StateFlow

/**
 * Contrato de acesso às viagens, seus participantes e atividades.
 * A implementação fica na camada de dados.
 */
interface TripRepository {
    val trips: StateFlow<List<Trip>>

    // --- VIAGENS ---

    /**
     * Busca as viagens no backend e atualiza os dados locais (e, portanto, [trips]).
     * Em caso de falha, os dados locais são mantidos e o resultado traz uma
     * [com.imd.tripsplit.domain.error.FalhaDeRede].
     */
    suspend fun refreshTrips(): Result<List<Trip>>

    fun addTrip(trip: Trip)

    fun getTrip(id: String): Trip?

    fun excluirViagem(tripId: String): Result<Unit>

    fun updateTrip(
        updated: Trip,
        requesterUserId: String? = null,
        requesterEmail: String? = null,
    ): Result<Trip>

    fun getTripsForCurrentUser(): List<Trip>

    // --- ATIVIDADES ---

    suspend fun fetchActivities(tripId: String): Result<List<TripActivity>>

    suspend fun createActivity(
        tripId: String,
        activity: TripActivity,
    ): Result<TripActivity>

    suspend fun updateActivity(
        tripId: String,
        activity: TripActivity,
    ): Result<TripActivity>

    suspend fun deleteActivity(
        tripId: String,
        activityId: String,
    ): Result<Unit>

    /**
     * Envia a viagem e as alterações pendentes do roteiro ao backend.
     * Falhas de rede chegam como [com.imd.tripsplit.domain.error.FalhaDeRede].
     */
    suspend fun syncPendingActivities(
        tripId: String,
        requesterUserId: String?,
        requesterEmail: String?,
    ): Result<Unit>

    // --- PARTICIPANTES ---

    fun findUserByEmail(email: String): User?

    fun getParticipants(tripId: String): List<Participant>

    suspend fun addParticipant(
        tripId: String,
        participant: Participant,
        requesterUserId: String? = null,
        requesterEmail: String? = null,
    ): Result<Participant>

    suspend fun updateParticipant(
        tripId: String,
        participant: Participant,
        requesterUserId: String? = null,
        requesterEmail: String? = null,
    ): Result<Participant>

    suspend fun removeParticipant(
        tripId: String,
        participantId: String,
        requesterUserId: String? = null,
        requesterEmail: String? = null,
        hasFinancialPending: Boolean = false,
    ): Result<Unit>

    suspend fun syncParticipants(tripId: String): Result<List<Participant>>
}
