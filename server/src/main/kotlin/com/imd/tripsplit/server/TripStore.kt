package com.imd.tripsplit.server

import java.util.UUID

/**
 * Armazenamento em memória das viagens. Os dados são reiniciados a cada execução do servidor.
 * Todas as operações são sincronizadas para suportar requisições simultâneas.
 */
class TripStore(
    initialTrips: List<TripDto> = emptyList(),
) {
    private val trips = LinkedHashMap<String, TripDto>()

    init {
        initialTrips.forEach { trips[it.id] = it }
    }

    @Synchronized
    fun all(): List<TripDto> = trips.values.toList()

    @Synchronized
    fun find(id: String): TripDto? = trips[id]

    /**
     * Cria ou atualiza a viagem. As atividades são gerenciadas pelas rotas próprias,
     * por isso as já existentes no servidor são preservadas.
     */
    @Synchronized
    fun upsert(trip: TripDto): TripDto {
        val existing = trips[trip.id]
        val saved =
            trip.copy(
                participants = trip.participants.map { it.copy(tripId = trip.id) },
                activities = existing?.activities ?: emptyList(),
            )
        trips[trip.id] = saved
        return saved
    }

    @Synchronized
    fun addParticipant(
        tripId: String,
        request: ParticipantRequest,
    ): ParticipantDto? {
        val trip = trips[tripId] ?: return null
        val participant = request.toDto(tripId = tripId, id = request.id ?: newId("part"))
        val others = trip.participants.filterNot { it.id == participant.id }
        trips[tripId] = trip.copy(participants = others + participant)
        return participant
    }

    @Synchronized
    fun updateParticipant(
        tripId: String,
        participantId: String,
        request: ParticipantRequest,
    ): ParticipantDto? {
        val trip = trips[tripId]
        if (trip == null || trip.participants.none { it.id == participantId }) return null

        val participant = request.toDto(tripId = tripId, id = participantId)
        trips[tripId] = trip.copy(participants = trip.participants.replaceById(participantId, participant) { it.id })
        return participant
    }

    @Synchronized
    fun removeParticipant(
        tripId: String,
        participantId: String,
    ): Boolean {
        val trip = trips[tripId]
        val exists = trip?.participants?.any { it.id == participantId } == true
        if (trip != null && exists) {
            trips[tripId] = trip.copy(participants = trip.participants.filterNot { it.id == participantId })
        }
        return exists
    }

    @Synchronized
    fun addActivity(
        tripId: String,
        request: ActivityRequest,
    ): ActivityDto? {
        val trip = trips[tripId] ?: return null
        val activity = request.toDto(id = newId("act"))
        trips[tripId] = trip.copy(activities = trip.activities + activity)
        return activity
    }

    @Synchronized
    fun updateActivity(
        tripId: String,
        activityId: String,
        request: ActivityRequest,
    ): ActivityDto? {
        val trip = trips[tripId]
        if (trip == null || trip.activities.none { it.id == activityId }) return null

        val activity = request.toDto(id = activityId)
        trips[tripId] = trip.copy(activities = trip.activities.replaceById(activityId, activity) { it.id })
        return activity
    }

    @Synchronized
    fun removeActivity(
        tripId: String,
        activityId: String,
    ): Boolean {
        val trip = trips[tripId]
        val exists = trip?.activities?.any { it.id == activityId } == true
        if (trip != null && exists) {
            trips[tripId] = trip.copy(activities = trip.activities.filterNot { it.id == activityId })
        }
        return exists
    }

    private fun newId(prefix: String): String = "$prefix-${UUID.randomUUID()}"

    companion object {
        /** Viagens de exemplo para o aplicativo ter dados reais assim que o servidor sobe. */
        fun withSampleData(): TripStore =
            TripStore(
                listOf(
                    TripDto(
                        id = "trip-natal",
                        title = "Fim de semana em Natal",
                        destination = "Natal - RN",
                        description = "Praia, passeio de buggy e muita comida boa.",
                        status = "UPCOMING",
                        totalAmount = 1800.0,
                        startDate = "12/02/2027",
                        endDate = "14/02/2027",
                        participants =
                            listOf(
                                ParticipantDto(
                                    id = "part-ana",
                                    tripId = "trip-natal",
                                    name = "Ana Souza",
                                    role = "Organizador",
                                ),
                                ParticipantDto(id = "part-bruno", tripId = "trip-natal", name = "Bruno Lima"),
                            ),
                        activities =
                            listOf(
                                ActivityDto(
                                    id = "act-buggy",
                                    title = "Passeio de buggy nas dunas",
                                    dateHour = "13/02/2027 • 09:00",
                                    location = "Genipabu",
                                    estimatedCost = 250.0,
                                    participantIds = listOf("part-ana", "part-bruno"),
                                ),
                            ),
                    ),
                    TripDto(
                        id = "trip-chapada",
                        title = "Chapada Diamantina",
                        destination = "Lençóis - BA",
                        description = "Trilhas e cachoeiras com a turma da faculdade.",
                        status = "FINISHED",
                        totalAmount = 2400.0,
                        startDate = "10/07/2026",
                        endDate = "15/07/2026",
                        participants =
                            listOf(
                                ParticipantDto(
                                    id = "part-carla",
                                    tripId = "trip-chapada",
                                    name = "Carla Dias",
                                    role = "Organizador",
                                ),
                                ParticipantDto(id = "part-diego", tripId = "trip-chapada", name = "Diego Alves"),
                            ),
                    ),
                ),
            )
    }
}

private fun ParticipantRequest.toDto(
    tripId: String,
    id: String,
): ParticipantDto =
    ParticipantDto(
        id = id,
        tripId = tripId,
        name = name,
        email = email,
        role = role,
        contactOrPix = contactOrPix,
        hasAccount = hasAccount,
        userId = userId,
        isCreator = isCreator,
    )

private fun ActivityRequest.toDto(id: String): ActivityDto =
    ActivityDto(
        id = id,
        title = title,
        dateHour = dateHour,
        location = location,
        estimatedCost = estimatedCost,
        participantIds = participantIds,
    )

private fun <T> List<T>.replaceById(
    id: String,
    replacement: T,
    idOf: (T) -> String,
): List<T> = map { if (idOf(it) == id) replacement else it }
