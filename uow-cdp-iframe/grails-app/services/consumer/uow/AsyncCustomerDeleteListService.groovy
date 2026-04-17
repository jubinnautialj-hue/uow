package consumer.uow

import com.convertlab.kafka.KafkaConsumerManager
import com.convertlab.redis.LettuceRedisClient
import grails.converters.JSON
import org.joda.time.DateTime
import org.springframework.beans.factory.annotation.Value

class AsyncCustomerDeleteListService extends KafkaConsumerManager {

    @Value('${kafkaServer.bootstrap.servers}')
    String bootstrapServers

    @Value('${kafkaServer.asyncCustomerDeleteList.topic}')
    String topic
    @Value('${kafkaServer.asyncCustomerDeleteList.groupId}')
    String groupId

    @Value('${kafkaServer.asyncCustomerDeleteList.numConsumers}')
    Integer numConsumers

    LettuceRedisClient idempotentRedis

    def uowSyncService

    @Override
    void processKafkaMessage(String key, Map message) {
        try {
            log.info("[AsyncCustomerDeleteListService] data(${message.data.size()}) : ${message as JSON}")
            def cdmidList = []
            message.data.each { cdmid ->
                cdmidList.add([type: "c_cdmid", value: cdmid])
            }
            def msg = [msg: DateTime.now().toString("yyyy-MM-dd") + "_delete", data: cdmidList, type: "delete", sourceType: "delete_list"]
            uowSyncService.customerDelete(msg)
        } catch (Exception e) {
            log.error("[AsyncCustomerDeleteListService] error: ${e.message}", e)
        }
    }
}
