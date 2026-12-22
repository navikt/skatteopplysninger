package no.nav.skatteopplysninger.kafka

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.apache.kafka.clients.consumer.Consumer
import org.apache.kafka.clients.consumer.KafkaConsumer
import tools.jackson.databind.JsonNode
import tools.jackson.databind.ObjectMapper
import java.time.Duration

class KafkaMeldingsmottak {
    private val mapper = ObjectMapper()
    private val consumer: Consumer<String, String> =
        KafkaConsumer(KafkaKonfigurasjon.default.consumerConfig("skatteopplysninger"))

    suspend fun start(onMessage: (json: JsonNode) -> Unit) {
        consumer.subscribe(listOf("skatt-og-trekk.skatt-og-trekk"))
        withContext(Dispatchers.IO) {
            while (true) {
                consumer.poll(Duration.ofMillis(100)).forEach { record ->
                    val json = mapper.readTree(record.value())
                    onMessage(json)
                }
            }
        }
    }
    fun stop() {
        consumer.close()
    }
}