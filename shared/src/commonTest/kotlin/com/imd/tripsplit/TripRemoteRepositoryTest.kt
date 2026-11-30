package com.imd.tripsplit

import com.imd.tripsplit.data.local.LocalDataManager
import com.imd.tripsplit.data.remote.ActivityApiClient
import com.imd.tripsplit.data.remote.HttpClientFactory
import com.imd.tripsplit.data.remote.ParticipantApiClient
import com.imd.tripsplit.data.remote.TripApiClient
import com.imd.tripsplit.data.remote.dto.TripDto
import com.imd.tripsplit.data.remote.dto.toTrip
import com.imd.tripsplit.data.repository.TripRepositoryImpl
import com.imd.tripsplit.domain.error.FalhaDeRede
import com.imd.tripsplit.domain.model.Trip
import com.imd.tripsplit.domain.model.TripActivity
import com.imd.tripsplit.domain.model.TripStatus
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockRequestHandleScope
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.plugins.ServerResponseException
import io.ktor.client.request.HttpRequestData
import io.ktor.client.request.HttpResponseData
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.test.runTest
import kotlinx.io.IOException
import kotlin.random.Random
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Testa o repositório remoto de viagens com o MockEngine do Ktor:
 * as requisições não saem da máquina e as respostas são simuladas.
 */
class TripRemoteRepositoryTest {
    private val clients = mutableListOf<HttpClient>()

    @AfterTest
    fun tearDown() {
        clients.forEach { it.close() }
    }

    /** Cria o repositório com clientes HTTP de verdade (mesma configuração do app) sobre um [MockEngine]. */
    private fun repositoryWith(handler: suspend MockRequestHandleScope.(HttpRequestData) -> HttpResponseData): TripRepositoryImpl {
        val client = HttpClientFactory.create(MockEngine(handler)).also { clients += it }
        val baseUrl = "https://tripsplit.test"
        return TripRepositoryImpl(
            activityApiClientProvider = { ActivityApiClient(client, baseUrl) },
            participantApiClientProvider = { ParticipantApiClient(client, baseUrl) },
            tripApiClientProvider = { TripApiClient(client, baseUrl) },
        )
    }

    private fun MockRequestHandleScope.json(
        body: String,
        status: HttpStatusCode = HttpStatusCode.OK,
    ) = respond(
        content = body,
        status = status,
        headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString()),
    )

    private fun uniqueId(prefix: String) = "$prefix-${Random.nextInt(100_000, 999_999)}"

    @Test
    fun refreshTripsBuscaViagensNoBackendEConverteParaODominio() =
        runTest {
            val tripId = uniqueId("trip-remota")
            val repository =
                repositoryWith { request ->
                    assertEquals(HttpMethod.Get, request.method)
                    assertEquals("/api/v1/trips", request.url.encodedPath)
                    json(
                        """
                        [
                          {
                            "id": "$tripId",
                            "title": "Fim de semana em Natal",
                            "destination": "Natal - RN",
                            "status": "ONGOING",
                            "totalAmount": 1800.0,
                            "startDate": "12/02/2027",
                            "endDate": "14/02/2027",
                            "campoQueOAppNaoConhece": "deve ser ignorado",
                            "participants": [
                              { "id": "part-ana", "tripId": "$tripId", "name": "Ana", "role": "Organizador", "avatarColor": "#FFF" }
                            ],
                            "activities": [
                              { "id": "act-1", "title": "Buggy", "dateHour": "13/02/2027 • 09:00", "location": "Genipabu" }
                            ]
                          }
                        ]
                        """.trimIndent(),
                    )
                }

            val trips = repository.refreshTrips().getOrThrow()

            val trip = trips.single()
            assertEquals(tripId, trip.id)
            assertEquals("Fim de semana em Natal", trip.title)
            assertEquals(TripStatus.ONGOING, trip.status)
            assertEquals("Ana", trip.participants.single().name)
            assertTrue(trip.participants.single().isOrganizer)
            assertEquals("act-1", trip.activities.single().remoteId)
        }

    @Test
    fun refreshTripsAtualizaOsDadosLocaisObservadosPelasTelas() =
        runTest {
            val tripId = uniqueId("trip-remota")
            val repository =
                repositoryWith {
                    json("""[{ "id": "$tripId", "title": "Chapada", "startDate": "10/07/2026", "endDate": "15/07/2026" }]""")
                }

            repository.refreshTrips().getOrThrow()

            assertEquals("Chapada", repository.getTrip(tripId)?.title)
            assertTrue(repository.trips.value.any { it.id == tripId })
        }

    @Test
    fun refreshTripsRetornaFalhaComRespostaDeErroEMantemOsDadosLocais() =
        runTest {
            val localTrip = sampleTrip(uniqueId("trip-local"))
            LocalDataManager.addTrip(localTrip)
            val repository = repositoryWith { json("""{"message":"erro"}""", HttpStatusCode.InternalServerError) }

            val result = repository.refreshTrips()

            // expectSuccess = true: a resposta 500 vira exceção do Ktor, que o repositório traduz.
            val falha = assertIs<FalhaDeRede.RespostaInvalida>(result.exceptionOrNull())
            assertEquals(500, falha.statusCode)
            assertIs<ServerResponseException>(falha.cause)
            assertNotNull(repository.getTrip(localTrip.id))
        }

    // --- FALHAS DE REDE (T6) ---

    @Test
    fun backendParadoViraFalhaSemConexao() =
        runTest {
            val repository = repositoryWith { throw IOException("Connection refused") }

            val result = repository.refreshTrips()

            assertIs<FalhaDeRede.SemConexao>(result.exceptionOrNull())
        }

    @Test
    fun tempoEsgotadoViraFalhaSemConexao() =
        runTest {
            val repository = repositoryWith { request -> throw HttpRequestTimeoutException(request.url.toString(), 15_000) }

            assertIs<FalhaDeRede.SemConexao>(repository.refreshTrips().exceptionOrNull())
        }

    @Test
    fun corpoEmFormatoInesperadoViraRespostaInvalidaSemCodigo() =
        runTest {
            val repository = repositoryWith { json("<html>manutenção</html>") }

            val falha = assertIs<FalhaDeRede.RespostaInvalida>(repository.refreshTrips().exceptionOrNull())
            assertNull(falha.statusCode)
        }

    @Test
    fun respostaDeErroDoClienteViraRespostaInvalidaComCodigo() =
        runTest {
            val repository = repositoryWith { json("""{"message":"proibido"}""", HttpStatusCode.Forbidden) }

            val falha = assertIs<FalhaDeRede.RespostaInvalida>(repository.refreshTrips().exceptionOrNull())
            assertEquals(403, falha.statusCode)
        }

    @Test
    fun salvarSemConexaoViraFalhaSemConexaoEMantemAViagemNoAparelho() =
        runTest {
            val tripId = uniqueId("trip-offline")
            LocalDataManager.addTrip(sampleTrip(tripId))
            val repository = repositoryWith { throw IOException("Connection refused") }

            val result = repository.syncPendingActivities(tripId, requesterUserId = null, requesterEmail = null)

            assertIs<FalhaDeRede.SemConexao>(result.exceptionOrNull())
            assertNotNull(repository.getTrip(tripId))
        }

    @Test
    fun salvarComResposta500ViraRespostaInvalida() =
        runTest {
            val tripId = uniqueId("trip-500")
            LocalDataManager.addTrip(sampleTrip(tripId))
            val repository = repositoryWith { json("""{"message":"erro"}""", HttpStatusCode.InternalServerError) }

            val result = repository.syncPendingActivities(tripId, requesterUserId = null, requesterEmail = null)

            val falha = assertIs<FalhaDeRede.RespostaInvalida>(result.exceptionOrNull())
            assertEquals(500, falha.statusCode)
        }

    @Test
    fun respostaNaoEncontradaViraFalhaDoCliente() =
        runTest {
            val client =
                HttpClientFactory
                    .create(MockEngine { json("""{"message":"Viagem não encontrada."}""", HttpStatusCode.NotFound) })
                    .also { clients += it }

            val result = TripApiClient(client, "https://tripsplit.test").getTrip("nao-existe")

            assertIs<ClientRequestException>(result.exceptionOrNull())
        }

    @Test
    fun salvarEnviaAViagemAntesDasAtividades() =
        runTest {
            val tripId = uniqueId("trip-nova")
            val activity = TripActivity(id = "local-1", title = "Museu", dateHour = "12/02/2027 • 10:00", location = "Centro")
            LocalDataManager.addTrip(
                sampleTrip(tripId).copy(
                    activities = listOf(activity),
                    pendingActivityUpsertIds = listOf(activity.id),
                ),
            )
            val requests = mutableListOf<String>()
            val repository =
                repositoryWith { request ->
                    requests += "${request.method.value} ${request.url.encodedPath}"
                    when (request.method) {
                        HttpMethod.Put ->
                            json("""{ "id": "$tripId", "title": "Viagem", "startDate": "12/02/2027", "endDate": "14/02/2027" }""")
                        else ->
                            json(
                                """{ "id": "act-servidor", "title": "Museu", "dateHour": "12/02/2027 • 10:00", "location": "Centro" }""",
                                HttpStatusCode.Created,
                            )
                    }
                }

            repository.syncPendingActivities(tripId, requesterUserId = null, requesterEmail = null).getOrThrow()

            assertEquals(
                listOf(
                    "PUT /api/v1/trips/$tripId",
                    "POST /api/v1/trips/$tripId/activities",
                ),
                requests,
            )
            val saved = assertNotNull(repository.getTrip(tripId))
            assertEquals("act-servidor", saved.activities.single().remoteId)
            assertTrue(saved.pendingActivityUpsertIds.isEmpty())
        }

    @Test
    fun statusDesconhecidoDoServidorNaoDerrubaAConversao() {
        val trip =
            TripDto(id = "t", title = "Viagem", status = "CANCELADA", startDate = "01/01/2027", endDate = "02/01/2027").toTrip()

        assertEquals(TripStatus.UPCOMING, trip.status)
        assertEquals("Viagem", trip.destination)
    }

    private fun sampleTrip(id: String) =
        Trip(
            id = id,
            title = "Viagem",
            destination = "Destino",
            status = TripStatus.UPCOMING,
            totalAmount = 0.0,
            myBalance = 0.0,
            startDate = "12/02/2027",
            endDate = "14/02/2027",
        )
}
