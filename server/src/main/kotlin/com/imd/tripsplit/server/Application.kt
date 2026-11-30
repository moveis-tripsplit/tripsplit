package com.imd.tripsplit.server

import io.ktor.http.HttpStatusCode
import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.engine.embeddedServer
import io.ktor.server.netty.Netty
import io.ktor.server.plugins.BadRequestException
import io.ktor.server.plugins.calllogging.CallLogging
import io.ktor.server.plugins.contentnegotiation.ContentNegotiation
import io.ktor.server.plugins.statuspages.StatusPages
import io.ktor.server.response.respond
import io.ktor.server.routing.routing
import kotlinx.serialization.json.Json

private const val DEFAULT_PORT = 8080

/**
 * Servidor REST do TripSplit (Kotlin + Ktor), conforme a proposta da Sprint 0.
 *
 * Executar: ./gradlew :server:run (porta 8080, ou a definida na variável PORT).
 */
fun main() {
    val port = System.getenv("PORT")?.toIntOrNull() ?: DEFAULT_PORT
    embeddedServer(Netty, port = port, host = "0.0.0.0") {
        module()
    }.start(wait = true)
}

fun Application.module(
    store: TripStore = TripStore.withSampleData(),
    cobrancaStore: CobrancaStore = CobrancaStore(store),
) {
    install(CallLogging)
    install(ContentNegotiation) {
        json(
            Json {
                ignoreUnknownKeys = true
                encodeDefaults = true
            },
        )
    }
    install(StatusPages) {
        exception<BadRequestException> { call, cause ->
            call.respond(HttpStatusCode.BadRequest, ErrorResponse(cause.message ?: "Requisição inválida."))
        }
    }
    routing {
        tripRoutes(store)
        cobrancaRoutes(cobrancaStore)
    }
}
