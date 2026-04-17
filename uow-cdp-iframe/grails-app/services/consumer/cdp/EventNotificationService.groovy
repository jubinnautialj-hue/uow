package consumer.cdp

import groovy.json.JsonSlurper
import org.springframework.beans.factory.annotation.Value

class EventNotificationService extends CdpKafkaConsumerManager {

    @Value('${cdpKafkaServer.bootstrap.servers}')
    String bootstrapServers

    @Value('${cdpKafka.eventNotification.topic}')
    String topic

    @Value('${cdpKafka.eventNotification.groupId}')
    String groupId

    @Value('${kafkaServer.eventNotification.topic}')
    String eventNotificationTopic

    @Value('${kafkaServer.eventNotification.numConsumers}')
    Integer numConsumers

    def kafkaProducerService


    @Override
    void processKafkaMessage(Object records) {
        records.eachWithIndex { record, i ->
            if (record.value()) {
                try {
                    def message = new JsonSlurper().parseText(record.value()) as Map
                    log.info("[EventNotificationService] message: ${message}")
                   kafkaProducerService.send(eventNotificationTopic, UUID.randomUUID(), message)
                } catch (Exception e) {
                    log.error("[EventNotificationService] error", e)
                }
            }
        }
    }
}
