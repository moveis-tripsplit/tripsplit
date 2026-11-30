package com.imd.tripsplit

import com.imd.tripsplit.data.remote.CobrancaApiClient
import com.imd.tripsplit.data.remote.HttpClientFactory
import com.imd.tripsplit.data.remote.dto.toCobranca
import com.imd.tripsplit.data.remote.dto.toDto
import com.imd.tripsplit.domain.model.Cobranca
import com.imd.tripsplit.domain.model.StatusCobranca
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.content.TextContent
import io.ktor.http.headersOf
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class CobrancaApiClientTest {
    private val json = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())

    @Test
    fun getCobrancasDecodificaAListaEOStatus() =
        runTest {
            val engine =
                MockEngine { request ->
                    assertEquals(HttpMethod.Get, request.method)
                    assertEquals("/api/v1/cobrancas", request.url.encodedPath)
                    respond(
                        content =
                            """
                            [{"id":"cob-1","tripId":"t","despesaId":"d","descricao":"Barco","credorId":"ana",
                              "devedorId":"bruno","valor":50.0,"criadaEm":10,"status":"AGUARDANDO_CONFIRMACAO"}]
                            """.trimIndent(),
                        status = HttpStatusCode.OK,
                        headers = json,
                    )
                }
            val client = HttpClientFactory.create(engine)
            try {
                val cobranca = CobrancaApiClient(client, "https://tripsplit.test").getCobrancas().getOrThrow().single().toCobranca()

                assertEquals("cob-1", cobranca.id)
                assertEquals(StatusCobranca.AGUARDANDO_CONFIRMACAO, cobranca.status)
                assertEquals(50.0, cobranca.valor)
            } finally {
                client.close()
            }
        }

    @Test
    fun salvarEnviaPutComOIdDaCobranca() =
        runTest {
            val cobranca =
                Cobranca(
                    id = "cob-desp-1-bruno",
                    tripId = "t",
                    despesaId = "desp-1",
                    descricao = "Barco",
                    credorId = "ana",
                    devedorId = "bruno",
                    valor = 50.0,
                    criadaEm = 10L,
                )
            val engine =
                MockEngine { request ->
                    assertEquals(HttpMethod.Put, request.method)
                    assertEquals("/api/v1/cobrancas/cob-desp-1-bruno", request.url.encodedPath)
                    val body = (request.body as TextContent).text
                    assertTrue(body.contains("\"status\": \"PENDENTE\""), body)
                    respond(content = body, status = HttpStatusCode.OK, headers = json)
                }
            val client = HttpClientFactory.create(engine)
            try {
                val salva = CobrancaApiClient(client, "https://tripsplit.test").salvar(cobranca.toDto()).getOrThrow()
                assertEquals(cobranca, salva.toCobranca())
            } finally {
                client.close()
            }
        }

    @Test
    fun statusDesconhecidoViraPendente() {
        val dto = Cobranca("c", "t", "d", null, "x", "a", "b", 1.0, 0L).toDto().copy(status = "NOVO_STATUS")
        assertEquals(StatusCobranca.PENDENTE, dto.toCobranca().status)
    }
}
