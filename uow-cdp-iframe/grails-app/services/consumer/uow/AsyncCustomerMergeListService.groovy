package consumer.uow

import com.convertlab.kafka.KafkaConsumerManager
import com.convertlab.kafka.MessageRecord
import com.convertlab.redis.LettuceRedisClient
import grails.converters.JSON
import org.apache.kafka.clients.consumer.ConsumerRecords
import org.springframework.beans.factory.annotation.Value

class AsyncCustomerMergeListService extends KafkaConsumerManager {

    @Value('${kafkaServer.bootstrap.servers}')
    String bootstrapServers

    @Value('${kafkaServer.asyncCustomerMergeList.topic}')
    String topic

    @Value('${kafkaServer.asyncCustomerMergeList.groupId}')
    String groupId

    @Value('${kafkaServer.asyncCustomerMergeList.numConsumers}')
    Integer numConsumers

    LettuceRedisClient idempotentRedis

    def uowApiService

    @Override
    void processKafkaMessage(String key, Map message) {
        try {
            log.info("[AsyncCustomerMergeListService] data(${message.data.size()}) : ${message as JSON}")
            message.data.each {
                if (it && it.split(",").size() == 2) {
                    def merge = [from: [identityType: "c_cdmid", identityValue: it.split(",")[0]], to: [identityType: "c_cdmid", identityValue: it.split(",")[1]]]
                    def res = uowApiService.mergeByIdentity(merge)
                    log.info("AsyncCustomerMergeListService merge body: ${merge}, res: ${res}")
                }
            }
        } catch (Exception e) {
            log.error("[AsyncCustomerMergeListService] error: ${e.message}", e)
        }
    }
}
