package com.imd.tripsplit.server

import io.ktor.client.call.body
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.testing.ApplicationTestBuilder
import io.ktor.server.testing.testApplication
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class TripRoutesTest {
    private fun ApplicationTestBuilder.jsonClient() =
        createClient {
            install(ContentNegotiation) { json() }
        }

    @Test
    fun listaAsViagensDeExemplo() =
        testApplication {
            application { module() }

            val response = jsonClient().get("/api/v1/trips")

            assertEquals(HttpStatusCode.OK, response.status)
            val trips = response.body<List<TripDto>>()
            assertTrue(trips.any { it.id == "trip-natal" })
        }

    @Test
    fun viagemInexistenteRetorna404() =
        testApplication {
            application { module(TripStore()) }

            assertEquals(HttpStatusCode.NotFound, jsonClient().get("/api/v1/trips/nao-existe").status)
        }

    @Test
    fun putCriaAViagemEPreservaAsAtividadesJaSalvas() =
        testApplication {
            application { module(TripStore()) }
            val client = jsonClient()
            val trip = TripDto(id = "t1", title = "Recife", startDate = "01/03/2027", endDate = "05/03/2027")

            client.put("/api/v1/trips/t1") {
                contentType(ContentType.Application.Json)
                setBody(trip)
            }
            val created =
                client
                    .post("/api/v1/trips/t1/activities") {
                        contentType(ContentType.Application.Json)
                        setBody(
                            ActivityRequest(
                                title = "Marco Zero",
                                dateHour = "02/03/2027 • 10:00",
                                location = "Recife Antigo",
                            ),
                        )
                    }.body<ActivityDto>()
            client.put("/api/v1/trips/t1") {
                contentType(ContentType.Application.Json)
                setBody(trip.copy(title = "Recife e Olinda"))
            }

            val saved = client.get("/api/v1/trips/t1").body<TripDto>()
            assertEquals("Recife e Olinda", saved.title)
            assertEquals(listOf(created.id), saved.activities.map { it.id })
        }

    @Test
    fun participanteMantemOIdEnviadoPeloAppEPodeSerRemovido() =
        testApplication {
            application { module(TripStore()) }
            val client = jsonClient()
            client.put("/api/v1/trips/t1") {
                contentType(ContentType.Application.Json)
                setBody(TripDto(id = "t1", title = "Recife", startDate = "01/03/2027", endDate = "05/03/2027"))
            }

            val created =
                client.post("/api/v1/trips/t1/participants") {
                    contentType(ContentType.Application.Json)
                    setBody(ParticipantRequest(id = "part-local-1", name = "Bia"))
                }

            assertEquals(HttpStatusCode.Created, created.status)
            assertEquals("part-local-1", created.body<ParticipantDto>().id)
            assertEquals(HttpStatusCode.NoContent, client.delete("/api/v1/trips/t1/participants/part-local-1").status)
            assertEquals(HttpStatusCode.NotFound, client.delete("/api/v1/trips/t1/participants/part-local-1").status)
        }
}
