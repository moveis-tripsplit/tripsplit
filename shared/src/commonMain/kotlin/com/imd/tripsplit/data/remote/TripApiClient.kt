package com.imd.tripsplit.data.remote

import com.imd.tripsplit.data.remote.dto.TripDto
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
 * Cliente das rotas de viagens da API (/api/v1/trips).
 *
 * O [HttpClient] vem do [HttpClientFactory], com `expectSuccess = true`:
 * qualquer resposta fora de 2xx lança exceção e vira [Result.failure].
 */
class TripApiClient(
    private val client: HttpClient = HttpClientFactory.create(),
    private val baseUrl: String = backendBaseUrl,
) {
    private val tripsUrl: String
        get() = "${baseUrl.trimEnd('/')}/api/v1/trips"

    suspend fun getTrips(): Result<List<TripDto>> = request { client.get(tripsUrl).body() }

    suspend fun getTrip(tripId: String): Result<TripDto> = request { client.get("$tripsUrl/${tripId.encodeURLPathPart()}").body() }

    /** Cria a viagem no servidor ou atualiza a existente com o mesmo id. */
    suspend fun upsertTrip(trip: TripDto): Result<TripDto> =
        request {
            client
                .put("$tripsUrl/${trip.id.encodeURLPathPart()}") {
                    contentType(ContentType.Application.Json)
                    setBody(trip)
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
