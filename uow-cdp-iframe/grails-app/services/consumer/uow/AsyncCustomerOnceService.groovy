package consumer.uow

import com.convertlab.kafka.KafkaConsumerManager
import com.convertlab.redis.LettuceRedisClient
import org.springframework.beans.factory.annotation.Value

class AsyncCustomerOnceService extends KafkaConsumerManager {

    @Value('${kafkaServer.bootstrap.servers}')
    String bootstrapServers

    @Value('${kafkaServer.asyncCustomerOnce.topic}')
    String topic
    @Value('${kafkaServer.asyncCustomerOnce.groupId}')
    String groupId

    @Value('${kafkaServer.asyncCustomerOnce.numConsumers}')
    Integer numConsumers

    @Value('${kafkaServer.asyncCustomerList.topic}')
    String asyncCustomerListTopic

    LettuceRedisClient idempotentRedis

    def kafkaProducerService

    def uowSyncService

    @Override
    void processKafkaMessage(String key, Map message) {
        log.info("[AsyncCustomerOnceService] data :${message.data}")
        //message.data == /opt/spark_csv/async_vehicle/fileName.csv
        int per = 1000, collate = 100, count = 0
        def type
        def data = []
        def file = new File(message.data)
        file.eachLine { line ->
            if (line == "CID" || line == "CID,VIN") {
                type = line
                return
            }
            count++
            if (line) {
                if (type == "CID,VIN") {
                    line = line.split(",")[0]
                }
                if (line.trim().length() > 0) {
                    data << line.trim()
                    if (count % per == 0) {
                        data.collate(collate).each { it ->
                            def msg = [type: file.name, "data": it]
                            kafkaProducerService.send(asyncCustomerListTopic, UUID.randomUUID(), msg)
                        }
                        data.clear()
                    }
                }
            }
        }
        if (data) {
            data.collate(collate).each { it ->
                def msg = [type: file.name, "data": it]
                kafkaProducerService.send(asyncCustomerListTopic, UUID.randomUUID(), msg)
            }
            data.clear()
        }
        log.info("[AsyncCustomerOnceService] SENDING_COMPLETE")
    }
}
