package consumer

import com.convertlab.kafka.KafkaConsumerManager
import grails.gorm.transactions.Transactional
import groovy.json.JsonSlurper
import org.springframework.beans.factory.annotation.Value
import redis.clients.jedis.Jedis

@Transactional
class SendCustomerService extends KafkaConsumerManager {

    @Value('${kafkaServer.bootstrap.servers}')
    String bootstrapServers

    @Value('${kafka.sendCustomer.topic}')
    String topic

    @Value('${kafka.sendCustomer.groupId}')
    String groupId

    @Value('${kafka.sendCustomer.numConsumers}')
    Integer numConsumers

    def uowDataToPopupService
    def commonService
    def redisService

    SendCustomerService() {
        super(true, 10000, '1000')
    }
    @Override
    void processKafkaMessage(String key, Map message) {
        if (!message) {
            return
        }
        message.values().flatten().each { it ->
            log.info("--kafaka receive sendCustomer message size is：${message.size()}")
            def id = it.id
            def lists = it.lists
            def key1 = it.key
            redisService.withRedis { Jedis jedis ->
                def a = jedis.get(key1)
                if("true".equals(a)){
                    jedis.set(key1, "false")
                    def ls = new JsonSlurper().parseText(lists).lists
                    def groups = []
                    ls.each{ it1->
                        groups.add(it1.listId)
                    }
                    groups.each { group->
                        commonService.getUsers(group,id)
                    }
                    //发布消息（{{Url}}/api/v1/message/40/publish）参数ID表示消息ID
                    def res5 = uowDataToPopupService.publish(id,[])
                    log.info("processKafkaMessage publish res: ${res5}")
                }

            }

        }
    }
}
