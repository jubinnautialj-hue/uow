package consumer

import com.convertlab.cd.kafka.KafkaConsumerManager
import grails.converters.JSON
import org.springframework.beans.factory.annotation.Value
import redis.clients.jedis.Jedis

class MmsPersonSendService extends KafkaConsumerManager {

    @Value('${kafkaServer.bootstrap.servers}')
    String bootstrapServers

    @Value('${kafka.personSend.topic}')
    String topic

    @Value('${kafka.personSend.groupId}')
    String groupId

    @Value('${kafka.personSend.numConsumers}')
    Integer numConsumers

    def tenantHelper
    def redisService
    def templateService
    def mmsMassSendService
    def dmhubService

    @Override
    void processKafkaMessage(String key, Map message) {
        log.info("MmsPersonSendService receive message is ${message},key:${key}")

        def redisLockKey = "${key}-${message.messageId}"
        def flag = "mms::sendPerson::${redisLockKey}"
        def notBlocked = false

        redisService.withRedis { Jedis jedis ->
            def time = System.currentTimeMillis().toString()
            notBlocked = jedis.set(flag, time, "nx", "ex", 60 * 60 * 24)
        }

        if (!notBlocked) {
            log.info("mms sendPerson mass send ${redisLockKey} already consumed by others")
            return
        }

        def messageBody = mmsMassSendService.sendMms(message)

//        if(messageBody!=null){
//            dmhubService.batchPushEvents(,batch")
//        }
    }
}
