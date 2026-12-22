package no.nav.skatteopplysninger.kafka

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import mu.KotlinLogging
import org.apache.kafka.clients.consumer.Consumer
import org.apache.kafka.clients.consumer.KafkaConsumer
import org.slf4j.MarkerFactory
import tools.jackson.databind.ObjectMapper
import java.time.Duration

private val logger = KotlinLogging.logger { }
private val team_logs = MarkerFactory.getMarker("TEAM_LOGS")

class KafkaMeldingsmottak {
    private val mapper = ObjectMapper()
    private val consumer: Consumer<String, String> =
        KafkaConsumer(KafkaKonfigurasjon.default.consumerConfig("skatteopplysninger"))

    suspend fun start() {
        consumer.subscribe(listOf("skatt-og-trekk.skatt-og-trekk"))
        withContext(Dispatchers.IO) {
            while (true) {
                consumer.poll(Duration.ofMillis(100)).forEach { record ->
                    logger.info{ "Leser kafka-melding" }
                    logger.info(marker = team_logs) { "Prøver å parse kafka-melding, og prøver å logger til team-logs" }
                    val json = mapper.readTree(record.value())
                    logger.info(marker = team_logs) {
                        "Kafka-melding: $json"
                    }
                }
            }
        }
    }
    fun stop() {
        consumer.close()
    }
}