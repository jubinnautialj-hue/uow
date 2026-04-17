package consumer.uow

import com.convertlab.kafka.KafkaConsumerManager
import com.convertlab.redis.LettuceRedisClient
import org.joda.time.DateTime
import org.springframework.beans.factory.annotation.Value

class AsyncCustomerListTopicService extends KafkaConsumerManager {

    @Value('${kafkaServer.bootstrap.servers}')
    String bootstrapServers

    @Value('${kafkaServer.asyncCustomerList.topic}')
    String topic
    @Value('${kafkaServer.asyncCustomerList.groupId}')
    String groupId

    @Value('${kafkaServer.asyncCustomerList.numConsumers}')
    Integer numConsumers

    LettuceRedisClient idempotentRedis

    def uowSyncService

    @Override
    void processKafkaMessage(String key, Map message) {
        log.info("[AsyncCustomerListTopicService] data(${message.data.size()})")
        message.put("msg", message.type)
        uowSyncService.syncCustomer(message)
    }
}
