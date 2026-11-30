package com.imd.tripsplit.server

import io.ktor.http.HttpStatusCode
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.RoutingCall
import io.ktor.server.routing.delete
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.put
import io.ktor.server.routing.route

/**
 * Rotas REST:
 *
 * - GET    /api/v1/trips
 * - GET    /api/v1/trips/{tripId}
 * - PUT    /api/v1/trips/{tripId}                      (cria ou atualiza)
 * - GET    /api/v1/trips/{tripId}/participants
 * - POST   /api/v1/trips/{tripId}/participants
 * - PUT    /api/v1/trips/{tripId}/participants/{id}
 * - DELETE /api/v1/trips/{tripId}/participants/{id}
 * - GET    /api/v1/trips/{tripId}/activities
 * - POST   /api/v1/trips/{tripId}/activities
 * - PUT    /api/v1/trips/{tripId}/activities/{id}
 * - DELETE /api/v1/trips/{tripId}/activities/{id}
 *
 * As rotas de cobranças (CU06) ficam em CobrancaRoutes.kt.
 */
fun Route.tripRoutes(store: TripStore) {
    route("/api/v1/trips") {
        get {
            call.respond(store.all())
        }

        route("/{tripId}") {
            get {
                val trip = store.find(call.tripId())
                if (trip == null) call.notFound("Viagem não encontrada.") else call.respond(trip)
            }

            put {
                val body = call.receive<TripDto>()
                call.respond(store.upsert(body.copy(id = call.tripId())))
            }

            participantRoutes(store)
            activityRoutes(store)
        }
    }
}

private fun Route.participantRoutes(store: TripStore) {
    route("/participants") {
        get {
            val trip = store.find(call.tripId())
            if (trip == null) call.notFound("Viagem não encontrada.") else call.respond(trip.participants)
        }

        post {
            val created = store.addParticipant(call.tripId(), call.receive())
            if (created == null) {
                call.notFound("Viagem não encontrada.")
            } else {
                call.respond(HttpStatusCode.Created, created)
            }
        }

        put("/{participantId}") {
            val updated = store.updateParticipant(call.tripId(), call.pathParam("participantId"), call.receive())
            if (updated == null) call.notFound("Participante não encontrado.") else call.respond(updated)
        }

        delete("/{participantId}") {
            val removed = store.removeParticipant(call.tripId(), call.pathParam("participantId"))
            if (removed) call.respond(HttpStatusCode.NoContent) else call.notFound("Participante não encontrado.")
        }
    }
}

private fun Route.activityRoutes(store: TripStore) {
    route("/activities") {
        get {
            val trip = store.find(call.tripId())
            if (trip == null) call.notFound("Viagem não encontrada.") else call.respond(trip.activities)
        }

        post {
            val created = store.addActivity(call.tripId(), call.receive())
            if (created == null) {
                call.notFound("Viagem não encontrada.")
            } else {
                call.respond(HttpStatusCode.Created, created)
            }
        }

        put("/{activityId}") {
            val updated = store.updateActivity(call.tripId(), call.pathParam("activityId"), call.receive())
            if (updated == null) call.notFound("Atividade não encontrada.") else call.respond(updated)
        }

        delete("/{activityId}") {
            val removed = store.removeActivity(call.tripId(), call.pathParam("activityId"))
            if (removed) call.respond(HttpStatusCode.NoContent) else call.notFound("Atividade não encontrada.")
        }
    }
}

private fun RoutingCall.pathParam(name: String): String = parameters[name].orEmpty()

private fun RoutingCall.tripId(): String = pathParam("tripId")

private suspend fun RoutingCall.notFound(message: String) {
    respond(HttpStatusCode.NotFound, ErrorResponse(message))
}
