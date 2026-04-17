package consumer.uow

import com.convertlab.kafka.KafkaConsumerManager
import com.convertlab.kafka.MessageRecord
import com.convertlab.redis.LettuceRedisClient
import grails.converters.JSON
import org.apache.kafka.clients.consumer.ConsumerRecords
import org.joda.time.DateTime
import org.springframework.beans.factory.annotation.Value

class UowCdmIdCustomerService extends KafkaConsumerManager {

    @Value('${kafkaServer.bootstrap.servers}')
    String bootstrapServers

    @Value('${kafkaServer.uowCdmIdChange.topic}')
    String topic

    @Value('${kafkaServer.uowCdmIdChange.groupId}')
    String groupId

    @Value('${kafkaServer.uowCdmIdChange.numConsumers}')
    Integer numConsumers

    LettuceRedisClient idempotentRedis

    def uowSyncService

    UowCdmIdCustomerService() {
        super(true, 1000, "100")
    }

    @Override
    void dispatch(ConsumerRecords<String, String> message) {
        try {
            List<MessageRecord> messages = recordParser.parse(message)
            def cdmList = []
            def attrList = []
            for (MessageRecord record : messages) {
                if (record.value.data && record.value.sourceType) {
                    if (record.value.sourceType == "cdm") {
                        cdmList.add(record.value.data)
                    } else if (record.value.sourceType == "attri") {
                        attrList.add(record.value.data)
                    }
                }
            }
            if (cdmList) {
                def msg = [msg: DateTime.now().toString("yyyy-MM-dd") + "_upsert", data: cdmList, type: "upsert", sourceType: "cdm"]
                log.info("[UowCdmIdCustomer] msg(${cdmList.size()}): ${msg as JSON}")
                uowSyncService.syncCustomer(msg)
            }
            if (attrList) {
                def msg = [msg: DateTime.now().toString("yyyy-MM-dd") + "_upsert", data: attrList, type: "upsert", sourceType: "attri"]
                log.info("[UowCdmIdCustomer] msg(${attrList.size()}): ${msg as JSON}")
                uowSyncService.syncCustomer(msg)
            }

        } catch (Exception e) {
            log.error("[UowCdmIdCustomer] exception", e)
        }
    }
}
