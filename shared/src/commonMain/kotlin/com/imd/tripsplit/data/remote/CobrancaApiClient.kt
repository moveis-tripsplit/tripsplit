package com.imd.tripsplit.data.remote

import com.imd.tripsplit.data.remote.dto.CobrancaDto
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.http.encodeURLPathPart
import kotlinx.coroutines.CancellationException

/**
 * Cliente das rotas de cobranças da API (/api/v1/cobrancas).
 *
 * O [HttpClient] vem do [HttpClientFactory], com `expectSuccess = true`:
 * qualquer resposta fora de 2xx lança exceção e vira [Result.failure].
 */
class CobrancaApiClient(
    private val client: HttpClient = HttpClientFactory.create(),
    private val baseUrl: String = backendBaseUrl,
) {
    private val cobrancasUrl: String
        get() = "${baseUrl.trimEnd('/')}/api/v1/cobrancas"

    suspend fun getCobrancas(): Result<List<CobrancaDto>> = request { client.get(cobrancasUrl).body() }

    /** Cria a cobrança no servidor ou atualiza a existente com o mesmo id. */
    suspend fun salvar(cobranca: CobrancaDto): Result<CobrancaDto> =
        request {
            client
                .put("$cobrancasUrl/${cobranca.id.encodeURLPathPart()}") {
                    contentType(ContentType.Application.Json)
                    setBody(cobranca)
                }.body()
        }

    private suspend fun <T> request(block: suspend () -> T): Result<T> =
        try {
            Result.success(block())
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (error: Exception) {
            Result.failure(error)
        }
}
