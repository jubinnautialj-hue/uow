package consumer.uow

import com.convertlab.kafka.KafkaConsumerManager
import com.convertlab.redis.LettuceRedisClient
import grails.converters.JSON
import org.springframework.beans.factory.annotation.Value

class UowAsyncVehicleService extends KafkaConsumerManager {

    @Value('${kafkaServer.bootstrap.servers}')
    String bootstrapServers

    @Value('${kafkaServer.asyncVehicle.topic}')
    String topic
    @Value('${kafkaServer.asyncVehicle.groupId}')
    String groupId

    @Value('${kafkaServer.asyncVehicle.numConsumers}')
    Integer numConsumers

    @Value('${kafkaServer.asyncTask.topic}')
    String asyncTaskTopic

    LettuceRedisClient idempotentRedis

    def kafkaProducerService

    def uowSyncService

    @Override
    void processKafkaMessage(String key, Map message) {
        try {
            log.info("[UowAsyncVehicleConsumer] task [${message.segmentId}:${message.listId}], msg: ${message as JSON}")
            uowSyncService.syncVin(message)
            kafkaProducerService.send(asyncTaskTopic, message.segmentId, message)
        } catch (Exception e) {
            log.error("[UowAsyncVehicleConsumer] task [${message.segmentId}:${message.listId}], exception", e)
        }
    }
}
