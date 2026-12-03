package no.nav.skatteopplysninger

import io.ktor.server.application.Application
import io.ktor.server.engine.embeddedServer
import io.ktor.server.netty.Netty
import io.ktor.server.response.respond
import io.ktor.server.response.respondText
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import io.ktor.server.routing.route
import io.ktor.server.routing.routing
import org.apache.kafka.clients.admin.AdminClient
import java.util.concurrent.TimeUnit

val kafkaAdminklient = AdminClient.create(KafkaKonfigurasjon.default.adminConfig())

private fun Application.module() {
    routing {
        internalNaisRoutes()
    }
}

private fun Route.internalNaisRoutes() {
    route("internal") {
        get("/isAlive") {
            call.respondText("ALIVE")
        }
        get("/isReady") {
            val kafkaHealthy = try {
                kafkaAdminklient.listTopics()
                    .namesToListings()
                    .get(3, TimeUnit.SECONDS) != null
            } catch (_: Exception) {
                false
            }

            if (kafkaHealthy) {
                call.respondText("ALIVE")
            } else {
                call.respond(
                    io.ktor.http.HttpStatusCode.ServiceUnavailable,
                    mapOf("status" to "DOWN", "kafka" to "unreachable")
                )
            }
        }
        get("/metrics") {
            call.respondText(Metrikker.register.scrape())
        }
    }
}

fun main() {
    embeddedServer(factory = Netty, port = 8080, module = Application::module).start(wait = true)
}