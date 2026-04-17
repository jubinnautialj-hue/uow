package consumer.uow

import com.convertlab.kafka.KafkaConsumerManager
import com.convertlab.redis.LettuceRedisClient
import org.springframework.beans.factory.annotation.Value

class AsyncCustomerDeleteOnceService extends KafkaConsumerManager {

    @Value('${kafkaServer.bootstrap.servers}')
    String bootstrapServers

    @Value('${kafkaServer.asyncCustomerDeleteOnce.topic}')
    String topic
    @Value('${kafkaServer.asyncCustomerDeleteOnce.groupId}')
    String groupId

    @Value('${kafkaServer.asyncCustomerDeleteOnce.numConsumers}')
    Integer numConsumers

    @Value('${kafkaServer.asyncCustomerDeleteList.topic}')
    String asyncCustomerListTopic

    LettuceRedisClient idempotentRedis

    def kafkaProducerService

    @Override
    void processKafkaMessage(String key, Map message) {
        log.info("[AsyncCustomerDeleteOnceService] data :${message.data}")
        //message.data == /opt/spark_csv/async_vehicle/fileName.csv
        int per = 1000, collate = 100, count = 0
        def data = []
        new File(message.data).eachLine { line ->
            count++
            if (line) {
                if (line.trim().length() > 0) {
                    data << line.trim()
                    if (count % per == 0) {
                        data.collate(collate).each { it ->
                            def msg = ["data": it]
                            kafkaProducerService.send(asyncCustomerListTopic, UUID.randomUUID(), msg)
                        }
                        data.clear()
                    }
                }
            }
        }
        if (data) {
            data.collate(collate).each { it ->
                def msg = ["data": it]
                kafkaProducerService.send(asyncCustomerListTopic, UUID.randomUUID(), msg)
            }
            data.clear()
        }
        log.info("[AsyncCustomerOnceService] SENDING_COMPLETE")
    }
}
