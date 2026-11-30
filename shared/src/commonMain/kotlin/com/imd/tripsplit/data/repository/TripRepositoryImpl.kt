package com.imd.tripsplit.data.repository

import com.imd.tripsplit.data.local.LocalDataManager
import com.imd.tripsplit.data.remote.ActivityApiClient
import com.imd.tripsplit.data.remote.ParticipantApiClient
import com.imd.tripsplit.data.remote.TripApiClient
import com.imd.tripsplit.data.remote.dto.toActivityRequest
import com.imd.tripsplit.data.remote.dto.toDto
import com.imd.tripsplit.data.remote.dto.toParticipant
import com.imd.tripsplit.data.remote.dto.toRequestDto
import com.imd.tripsplit.data.remote.dto.toTrip
import com.imd.tripsplit.data.remote.dto.toTripActivity
import com.imd.tripsplit.data.remote.toFalhaDeRede
import com.imd.tripsplit.data.remote.traduzirFalhaDeRede
import com.imd.tripsplit.domain.model.Participant
import com.imd.tripsplit.domain.model.Trip
import com.imd.tripsplit.domain.model.TripActivity
import com.imd.tripsplit.domain.model.User
import com.imd.tripsplit.domain.repository.TripRepository
import kotlinx.coroutines.flow.StateFlow

/**
 * Implementação de [TripRepository]: persistência local (offline-first) com
 * sincronização remota via Ktor. Os clientes HTTP são recebidos por provedores e
 * criados apenas no primeiro uso.
 */
class TripRepositoryImpl(
    activityApiClientProvider: () -> ActivityApiClient = { ActivityApiClient() },
    participantApiClientProvider: () -> ParticipantApiClient = { ParticipantApiClient() },
    tripApiClientProvider: () -> TripApiClient = { TripApiClient() },
) : TripRepository {
    override val trips: StateFlow<List<Trip>> = LocalDataManager.trips

    private val activityApiClient by lazy(activityApiClientProvider)

    private val apiClient by lazy(participantApiClientProvider)

    private val tripApiClient by lazy(tripApiClientProvider)

    override suspend fun refreshTrips(): Result<List<Trip>> =
        tripApiClient
            .getTrips()
            .map { dtos ->
                val remoteTrips = dtos.map { it.toTrip() }
                LocalDataManager.mergeRemoteTrips(remoteTrips)
                remoteTrips
            }.traduzirFalhaDeRede()

    override suspend fun fetchActivities(tripId: String): Result<List<TripActivity>> =
        activityApiClient.getActivities(tripId).map { activities ->
            activities.map { it.toTripActivity() }
        }

    override suspend fun createActivity(
        tripId: String,
        activity: TripActivity,
    ): Result<TripActivity> =
        activityApiClient.createActivity(tripId, activity.toActivityRequest())
            .map { it.toTripActivity(localId = activity.id) }

    override suspend fun updateActivity(
        tripId: String,
        activity: TripActivity,
    ): Result<TripActivity> {
        val remoteId =
            activity.remoteId
                ?: return Result.failure(
                    IllegalStateException("A atividade ainda não foi enviada ao servidor."),
                )

        return activityApiClient.updateActivity(tripId, remoteId, activity.toActivityRequest())
            .map { it.toTripActivity(localId = activity.id) }
    }

    override suspend fun deleteActivity(
        tripId: String,
        activityId: String,
    ): Result<Unit> = activityApiClient.deleteActivity(tripId, activityId)

    override fun addTrip(trip: Trip) {
        LocalDataManager.addTrip(trip)
    }

    override fun getTrip(id: String): Trip? = LocalDataManager.getTrip(id)

    override fun excluirViagem(tripId: String): Result<Unit> = LocalDataManager.excluirViagem(tripId)

    override fun updateTrip(
        updated: Trip,
        requesterUserId: String?,
        requesterEmail: String?,
    ): Result<Trip> = LocalDataManager.updateTrip(updated, requesterUserId, requesterEmail)

    override fun getTripsForCurrentUser(): List<Trip> = LocalDataManager.getTripsForCurrentUser()

    // --- PARTICIPANTES ---

    override fun findUserByEmail(email: String): User? = LocalDataManager.findUserByEmail(email)

    override fun getParticipants(tripId: String): List<Participant> = LocalDataManager.getTripParticipants(tripId)

    override suspend fun addParticipant(
        tripId: String,
        participant: Participant,
        requesterUserId: String?,
        requesterEmail: String?,
    ): Result<Participant> {
        // 1. Persistência local imediata (Offline-First)
        val localResult =
            LocalDataManager.addParticipantToTrip(
                tripId = tripId,
                participant = participant,
                requesterUserId = requesterUserId,
                requesterEmail = requesterEmail,
            )
        if (localResult.isFailure) return localResult

        val savedParticipant = localResult.getOrThrow()

        // 2. Sincronização remota via Ktor (não bloqueia funcionamento offline se falhar)
        try {
            val remoteResult = apiClient.createParticipant(tripId, savedParticipant.toRequestDto())
            if (remoteResult.isSuccess) {
                val remoteParticipant = remoteResult.getOrNull()?.toParticipant()
                if (remoteParticipant != null) {
                    LocalDataManager.updateParticipantInTrip(
                        tripId = tripId,
                        updated = remoteParticipant,
                        requesterUserId = requesterUserId,
                        requesterEmail = requesterEmail,
                    )
                }
            }
        } catch (_: Exception) {
            // Falha de rede tolerada: dados continuam persistidos localmente
        }

        return Result.success(savedParticipant)
    }

    override suspend fun updateParticipant(
        tripId: String,
        participant: Participant,
        requesterUserId: String?,
        requesterEmail: String?,
    ): Result<Participant> {
        val localResult =
            LocalDataManager.updateParticipantInTrip(
                tripId = tripId,
                updated = participant,
                requesterUserId = requesterUserId,
                requesterEmail = requesterEmail,
            )
        if (localResult.isFailure) return localResult

        try {
            apiClient.updateParticipant(tripId, participant.id, participant.toRequestDto())
        } catch (_: Exception) {
            // Falha de rede tolerada
        }

        return localResult
    }

    override suspend fun removeParticipant(
        tripId: String,
        participantId: String,
        requesterUserId: String?,
        requesterEmail: String?,
        hasFinancialPending: Boolean,
    ): Result<Unit> {
        val localResult =
            LocalDataManager.removeParticipantFromTrip(
                tripId = tripId,
                participantId = participantId,
                requesterUserId = requesterUserId,
                requesterEmail = requesterEmail,
                hasFinancialPending = hasFinancialPending,
            )
        if (localResult.isFailure) return localResult

        try {
            apiClient.deleteParticipant(tripId, participantId)
        } catch (_: Exception) {
            // Falha de rede tolerada
        }

        return localResult
    }

    override suspend fun syncParticipants(tripId: String): Result<List<Participant>> {
        return try {
            val remoteResult = apiClient.getParticipants(tripId)
            if (remoteResult.isSuccess) {
                val remoteList = remoteResult.getOrThrow().map { it.toParticipant() }
                val trip = getTrip(tripId)
                if (trip != null) {
                    updateTrip(trip.copy(participants = remoteList))
                }
                Result.success(remoteList)
            } else {
                Result.success(getParticipants(tripId))
            }
        } catch (_: Exception) {
            Result.success(getParticipants(tripId))
        }
    }

    override suspend fun syncPendingActivities(
        tripId: String,
        requesterUserId: String?,
        requesterEmail: String?,
    ): Result<Unit> {
        fun currentTrip(): Trip = getTrip(tripId) ?: error("Viagem não encontrada.")

        fun persist(trip: Trip) {
            updateTrip(trip, requesterUserId, requesterEmail).getOrThrow()
        }

        return try {
            // A viagem precisa existir no servidor antes das suas atividades.
            tripApiClient.upsertTrip(currentTrip().toDto()).getOrThrow()

            for (localId in currentTrip().pendingActivityUpsertIds) {
                val activity = currentTrip().activities.first { it.id == localId }

                val confirmed =
                    if (activity.remoteId == null) {
                        createActivity(tripId, activity).getOrThrow()
                    } else {
                        updateActivity(tripId, activity).getOrThrow()
                    }

                val latest = currentTrip()
                persist(
                    latest.copy(
                        activities =
                            latest.activities.map {
                                if (it.id == localId) it.copy(remoteId = confirmed.remoteId) else it
                            },
                        pendingActivityUpsertIds =
                            latest.pendingActivityUpsertIds.filterNot { it == localId },
                    ),
                )
            }

            for (remoteId in currentTrip().pendingActivityDeleteIds) {
                deleteActivity(tripId, remoteId).getOrThrow()

                val latest = currentTrip()
                persist(
                    latest.copy(
                        pendingActivityDeleteIds =
                            latest.pendingActivityDeleteIds.filterNot { it == remoteId },
                    ),
                )
            }

            Result.success(Unit)
        } catch (cancelled: kotlinx.coroutines.CancellationException) {
            throw cancelled
        } catch (error: Exception) {
            // Exceções do Ktor viram SemConexao / RespostaInvalida; as demais seguem como estão.
            Result.failure(error.toFalhaDeRede())
        }
    }
}
