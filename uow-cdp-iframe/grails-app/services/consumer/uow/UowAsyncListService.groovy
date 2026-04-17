package consumer.uow

import com.convertlab.kafka.KafkaConsumerManager
import com.convertlab.redis.LettuceRedisClient
import grails.converters.JSON
import org.springframework.beans.factory.annotation.Value
import org.springframework.util.StopWatch

class UowAsyncListService extends KafkaConsumerManager {

    @Value('${kafkaServer.bootstrap.servers}')
    String bootstrapServers

    @Value('${kafkaServer.asyncList.topic}')
    String topic
    @Value('${kafkaServer.asyncList.groupId}')
    String groupId

    @Value('${kafkaServer.asyncList.numConsumers}')
    Integer numConsumers

    @Value('${kafkaServer.asyncTask.topic}')
    String asyncTaskTopic

    @Value('${kafkaServer.uowAsyncCsvFileCM.topic}')
    String asyncCsvFileCM

    LettuceRedisClient idempotentRedis

    def kafkaProducerService

    @Override
    void processKafkaMessage(String key, Map message) {
        try {
            log.info("[UowAsyncListConsumer] task [${message.segmentId}:${message.listId}], msg: ${message as JSON}")
            def sw = new StopWatch()
            sw.start(message.segmentId + "(${message.data.size()}):syncCustomer")
            sw.stop()

            sw.start(message.segmentId + "(${message.data.size()}):addList")
            def customerIdentities = []
            message.data.each { cid ->
                if (cid) {
                    customerIdentities.add(["c_cdmid", cid])
                }
            }

            sw.stop()

            def msg = [data: customerIdentities, segmentId: message.segmentId, pathname: message.pathname]
            kafkaProducerService.send(asyncCsvFileCM, UUID.randomUUID(), msg)

            sw.start(message.segmentId + "(${message.data.size()}):updateTask")
            kafkaProducerService.send(asyncTaskTopic, message.segmentId, message)
            sw.stop()

            log.info("[UowAsyncListConsumerStatis] \n ${sw.prettyPrint()}")
        } catch (Exception e) {
            log.error("[UowAsyncListConsumer] task [${message.segmentId}:${message.listId}], exception", e)
        }
    }
}
