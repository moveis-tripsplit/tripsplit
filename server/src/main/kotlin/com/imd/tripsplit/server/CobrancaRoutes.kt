package com.imd.tripsplit.server

import io.ktor.http.HttpStatusCode
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import io.ktor.server.routing.put
import io.ktor.server.routing.route

/**
 * Rotas REST das cobranças (CU06 - Cobrar dívida):
 *
 * - GET /api/v1/cobrancas[?tripId=]   lista as cobranças (opcionalmente de uma viagem)
 * - PUT /api/v1/cobrancas/{id}        cria ou atualiza uma cobrança
 */
fun Route.cobrancaRoutes(store: CobrancaStore) {
    route("/api/v1/cobrancas") {
        get {
            call.respond(store.all(call.request.queryParameters["tripId"]))
        }

        put("/{cobrancaId}") {
            val body = call.receive<CobrancaDto>()
            val id = call.parameters["cobrancaId"].orEmpty()
            store.upsert(body.copy(id = id)).fold(
                onSuccess = { call.respond(it) },
                onFailure = { erro ->
                    val status =
                        if (erro is NoSuchElementException) HttpStatusCode.NotFound else HttpStatusCode.BadRequest
                    call.respond(status, ErrorResponse(erro.message ?: "Cobrança inválida."))
                },
            )
        }
    }
}
