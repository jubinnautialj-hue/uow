package consumer

import com.convertlab.kafka.KafkaConsumerManager
import com.convertlab.redis.LettuceRedisClient
import grails.converters.JSON
import org.springframework.beans.factory.annotation.Value


class CmcMessageService extends KafkaConsumerManager{

    @Value('${kafkaServer.bootstrap.servers}')
    String bootstrapServers

    @Value('${kafkaServer.cmc.topic}')
    String topic
    @Value('${kafkaServer.cmc.groupId}')
    String groupId

    @Value('${kafkaServer.cmc.numConsumers}')
    Integer numConsumers

    LettuceRedisClient idempotentRedis

    def cmcHandleMsgService;

    @Override
    void processKafkaMessage(String key, Map message) {
        log.info("[cmc] message:${message as JSON}")
        def resp = cmcHandleMsgService.handleMsg(message, key)
        log.info("[cmc invoke] resp: ${resp as JSON}")
    }
}
