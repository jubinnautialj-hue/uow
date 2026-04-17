package consumer

import com.convertlab.cd.kafka.KafkaConsumerManager
import grails.converters.JSON
import org.springframework.beans.factory.annotation.Value
import redis.clients.jedis.Jedis

class MmsSendMmsService extends KafkaConsumerManager {

    @Value('${kafkaServer.bootstrap.servers}')
    String bootstrapServers

    @Value('${kafka.templateSend.topic}')
    String topic

    @Value('${kafka.templateSend.groupId}')
    String groupId

    @Value('${kafka.templateSend.numConsumers}')
    Integer numConsumers

    def tenantHelper
    def redisService
    def templateService
    def mmsMassSendService
    def dmhubService

    @Override
    void processKafkaMessage(String key, Map message) {
        log.info("MmsSendMmsService received key is: ${key},massSendId:${message.massSendId}")

        def flag = "mms::sendMessage::${key}"
        def notBlocked = false

        redisService.withRedis { Jedis jedis ->
            def time = System.currentTimeMillis().toString()
            notBlocked = jedis.set(flag, time, "nx", "ex", 60 * 60 * 24)
        }

        if (!notBlocked) {
            log.info("mms sendMessage mass send ${key} already consumed by others")
            return
        }

        mmsMassSendService.sendMessage(message.massSendId,message.customerDatas,message.action,message.total,message.tenantId)
    }
}
