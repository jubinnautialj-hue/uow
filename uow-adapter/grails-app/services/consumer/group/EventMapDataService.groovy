package consumer.group

import com.convertlab.cd.kafka.KafkaConsumerManager
import grails.converters.JSON
import org.springframework.beans.factory.annotation.Value

class EventMapDataService extends KafkaConsumerManager {

    @Value('${kafkaServer.bootstrap.servers}')
    String bootstrapServers

    @Value('${kafkaServer.event_map.topic}')
    String topic

    @Value('${kafkaServer.event_map.groupId}')
    String groupId

    @Value('${kafkaServer.event_map.numConsumers}')
    Integer numConsumers

    @Value('${logFilePath}')
    String logFilePath

    def redisService

    def clApiV2Service

    @Override
    void processKafkaMessage(String key, Map message) {
        try {
            if (message.datas) {
                def eventResult = clApiV2Service.customerEvents(message.datas)
                log.info("addEventMap:${message.datas as JSON} EventResult:${eventResult as JSON}")
            }
        } catch (Exception e) {
            log.error("ConsumerException:${e.message}", e)
        }

    }
}
