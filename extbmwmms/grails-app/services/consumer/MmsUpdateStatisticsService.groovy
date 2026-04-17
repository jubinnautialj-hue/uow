package consumer

import com.convertlab.cd.kafka.KafkaConsumerManager
import grails.converters.JSON
import org.springframework.beans.factory.annotation.Value

class MmsUpdateStatisticsService extends KafkaConsumerManager {

    @Value('${kafkaServer.bootstrap.servers}')
    String bootstrapServers

    @Value('${kafka.mmsStatistics.topic}')
    String topic

    @Value('${kafka.mmsStatistics.groupId}')
    String groupId

    @Value('${kafka.mmsStatistics.numConsumers}')
    Integer numConsumers

    def redisService
    def mmsMassSendService

    @Override
    void processKafkaMessage(String key, Map message) {
        log.info("MmsUpdateStatisticsService received message: ${message as JSON}")
        mmsMassSendService.updateMassSend(message.tenantId, message.batchId, message.count)
    }
}
