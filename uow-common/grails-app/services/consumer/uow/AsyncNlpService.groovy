package consumer.uow

import com.convertlab.kafka.KafkaConsumerManager
import com.convertlab.redis.LettuceRedisClient
import grails.converters.JSON
import org.springframework.beans.factory.annotation.Value

class AsyncNlpService extends KafkaConsumerManager {

    @Value('${kafkaServer.bootstrap.servers}')
    String bootstrapServers

    @Value('${kafkaServer.asyncNlp.topic}')
    String topic
    @Value('${kafkaServer.asyncNlp.groupId}')
    String groupId

    @Value('${kafkaServer.asyncNlp.numConsumers}')
    Integer numConsumers

    LettuceRedisClient idempotentRedis

    def customerEventsService

    @Override
    void processKafkaMessage(String key, Map message) {
        log.info("[AsyncNlp] message:${message as JSON}")
        def resp = customerEventsService.sendNlp(message, message.tid)
        log.info("[AsyncNlp] resp: ${resp}")
    }
}
