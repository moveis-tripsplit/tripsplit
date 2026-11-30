package com.imd.tripsplit.server

import io.ktor.client.call.body
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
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

class CobrancaRoutesTest {
    private fun ApplicationTestBuilder.jsonClient() =
        createClient {
            install(ContentNegotiation) { json() }
        }

    private val cobranca =
        CobrancaDto(
            id = "cob-1",
            tripId = "trip-natal",
            despesaId = "desp-buggy",
            activityId = "act-buggy",
            descricao = "Passeio de buggy nas dunas",
            credorId = "part-ana",
            devedorId = "part-bruno",
            valor = 125.0,
            criadaEm = 1_000L,
        )

    @Test
    fun criaAtualizaEListaCobrancasDaViagem() =
        testApplication {
            application { module() }
            val client = jsonClient()

            val criada =
                client.put("/api/v1/cobrancas/cob-1") {
                    contentType(ContentType.Application.Json)
                    setBody(cobranca)
                }
            assertEquals(HttpStatusCode.OK, criada.status)

            client.put("/api/v1/cobrancas/cob-1") {
                contentType(ContentType.Application.Json)
                setBody(cobranca.copy(status = "AGUARDANDO_CONFIRMACAO"))
            }

            val daViagem = client.get("/api/v1/cobrancas?tripId=trip-natal").body<List<CobrancaDto>>()
            assertEquals(listOf("AGUARDANDO_CONFIRMACAO"), daViagem.map { it.status })
            assertEquals(emptyList(), client.get("/api/v1/cobrancas?tripId=trip-chapada").body<List<CobrancaDto>>())
        }

    @Test
    fun rejeitaCobrancaParaQuemNaoEstaNaViagem() =
        testApplication {
            application { module() }

            val response =
                jsonClient().put("/api/v1/cobrancas/cob-1") {
                    contentType(ContentType.Application.Json)
                    setBody(cobranca.copy(devedorId = "part-diego"))
                }

            assertEquals(HttpStatusCode.BadRequest, response.status)
        }

    @Test
    fun rejeitaValorZeroECobrancaASiMesmo() =
        testApplication {
            application { module() }
            val client = jsonClient()

            val valorZero =
                client.put("/api/v1/cobrancas/cob-1") {
                    contentType(ContentType.Application.Json)
                    setBody(cobranca.copy(valor = 0.0))
                }
            val aSiMesmo =
                client.put("/api/v1/cobrancas/cob-1") {
                    contentType(ContentType.Application.Json)
                    setBody(cobranca.copy(devedorId = "part-ana"))
                }

            assertEquals(HttpStatusCode.BadRequest, valorZero.status)
            assertEquals(HttpStatusCode.BadRequest, aSiMesmo.status)
        }

    @Test
    fun viagemInexistenteRetorna404() =
        testApplication {
            application { module() }

            val response =
                jsonClient().put("/api/v1/cobrancas/cob-1") {
                    contentType(ContentType.Application.Json)
                    setBody(cobranca.copy(tripId = "nao-existe"))
                }

            assertEquals(HttpStatusCode.NotFound, response.status)
        }
}
