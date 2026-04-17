package consumer.uow

import com.convertlab.kafka.KafkaConsumerManager
import com.convertlab.kafka.MessageRecord
import com.convertlab.redis.LettuceRedisClient
import grails.converters.JSON
import org.apache.avro.data.Json
import org.apache.kafka.clients.consumer.ConsumerRecords
import org.joda.time.DateTime
import org.springframework.beans.factory.annotation.Value

import java.util.stream.Collectors

class UowCdmIdDeleteCustomerService extends KafkaConsumerManager {

    @Value('${kafkaServer.bootstrap.servers}')
    String bootstrapServers

    @Value('${kafkaServer.uowCdmIdDelete.topic}')
    String topic

    @Value('${kafkaServer.uowCdmIdDelete.groupId}')
    String groupId

    @Value('${kafkaServer.uowCdmIdDelete.numConsumers}')
    Integer numConsumers

    LettuceRedisClient idempotentRedis

    def uowSyncService


    UowCdmIdDeleteCustomerService() {
        super(true, 100, "100")
    }

    @Override
    void dispatch(ConsumerRecords<String, String> message) {
        try {
            List<MessageRecord> messages = recordParser.parse(message)
            def cdmidList = []
            for (MessageRecord cId : messages) {
                if (cId.value.data) {
                    def cdmid = cId.value.data
                    cdmidList.add([type: "c_cdmid", value: cdmid])
                }
            }
            def msg = [msg: DateTime.now().toString("yyyy-MM-dd") + "_delete", data: cdmidList, type: "delete", sourceType: "cdm"]
            uowSyncService.customerDelete(msg)
        } catch (Exception e) {
            log.error("[UowCdmIdDeleteCustomer] exception", e)
        }
    }
}
