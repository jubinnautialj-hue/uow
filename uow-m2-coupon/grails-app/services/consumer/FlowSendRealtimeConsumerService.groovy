package consumer

import com.convertlab.kafka.KafkaConsumerManager
import com.convertlab.redis.LettuceRedisClient
import grails.converters.JSON
import groovy.util.logging.Slf4j
import org.springframework.beans.factory.annotation.Value

/**
 * Created by cc on 2020/5/28.
 */
@Slf4j
class FlowSendRealtimeConsumerService extends KafkaConsumerManager {

    @Value('${kafka.flowSendRealtime.numConsumers}')
    Integer numConsumers
    @Value('${kafka.flowSendRealtime.groupId}')
    String groupId
    @Value('${kafka.flowSendRealtime.topic}')
    String topic
    @Value('${kafkaServer.bootstrap.servers}')
    String bootstrapServers

    LettuceRedisClient idempotentRedis

    @Override
    void processKafkaMessage(String key, Map message) {
        log.warn("[FlowSendRealtime] receive message: ${message as JSON}")
    }
}
