package consumer

import com.convertlab.cd.kafka.KafkaConsumerManager
import com.convertlab.cd.redis.RedisService
import grails.converters.JSON
import org.springframework.beans.factory.annotation.Value
import redis.clients.jedis.Jedis

class MmsGetCustomersService extends KafkaConsumerManager {

    @Value('${kafkaServer.bootstrap.servers}')
    String bootstrapServers

    @Value('${kafka.getCustomers.topic}')
    String topic

    @Value('${kafka.getCustomers.groupId}')
    String groupId

    @Value('${kafka.getCustomers.numConsumers}')
    Integer numConsumers

    @Value('${kafka.templateSend.topic}')
    String templateSendTopic

    RedisService redisService
    def kafkaProducerService
    def tenantHelper
    def dmhubInternalService

    @Override
    void processKafkaMessage(String key, Map message) {

        def tenantId = message.get("tenantId")
        def massSendId = message.get("id")
        def listId = message.get("listId")

        log.info("mms getCustomers received message: ${message as JSON}")

        def flag = "mms::getcustomers::${massSendId}"
        def notBlocked = false

        redisService.withRedis { Jedis jedis ->
            def time = System.currentTimeMillis().toString()
            notBlocked = jedis.set(flag, time, "nx", "ex", 60 * 60 * 24)
        }

        if (!notBlocked) {
            log.info("mms template mass send ${massSendId} already consumed by others")
            return
        }

        getUsers(tenantId, massSendId,listId)
    }

    /*def getUsers(tenantId, massSendId,listId){
        def rows = 1000
        def total = 0
        def sinceId = 0
        def pid = 1
        def customers = dmhubInternalService.getCustomersByListId(listId, rows, sinceId,tenantId)
        total += customers.size()
        getCustomerData(customers, massSendId, tenantId,pid)
        while(customers.size() > 0){
            def length = customers.size() - 1
            sinceId = customers[length].customerId
            pid++
            customers = dmhubInternalService.getCustomersByListId(listId, rows, sinceId,tenantId)
//            log.info("customer size:${customers.size()}")
            total += customers.size()
//            log.info("times total:${total}")
            getCustomerData(customers, massSendId,tenantId,pid)
        }
        log.info("total ${total} customers found in list ${listId}")

        def msgBody = [massSendId: massSendId, action: "success", total: total,tenantId:tenantId]
        kafkaProducerService.send(templateSendTopic, "${massSendId}_success", msgBody)
    }*/

    def getUsers(tenantId, massSendId,listId){
        def rows = 1600
        def total = 0
        def sinceId = 0
        def pid = 1
        def customers = dmhubInternalService.getCustomersByListId(listId, rows, sinceId,tenantId)
        total += customers.size()
        getCustomerData(customers, massSendId, tenantId,pid)
        while(customers.size() > 0){
            def length = customers.size() - 1
            sinceId = customers[length].customerId
            pid++
            customers = dmhubInternalService.getCustomersByListId(listId, rows, sinceId,tenantId)
//            log.info("customer size:${customers.size()}")
            total += customers.size()
//            log.info("times total:${total}")
            getCustomerData(customers, massSendId,tenantId,pid)
        }
        log.info("total ${total} customers found in list ${listId}")

        def msgBody = [massSendId: massSendId, action: "success", total: total,tenantId:tenantId]
        kafkaProducerService.send(templateSendTopic, "${massSendId}_success", msgBody)
    }

    def getCustomerData(customers, massSendId,tenantId,pid){
        def customerIds = []
        def res = []
        def resData
        customers.each{
            customerIds << it.customerId
            if (customerIds.size() == 100){
                resData = dmhubInternalService.getCustomerContext(customerIds,tenantId)
                resData.each {
                    res << it
                }
                customerIds = []
            }
        }
        
        resData = dmhubInternalService.getCustomerContext(customerIds,tenantId)
        resData.each {
            res << it
        }

        if(res){
            res.collate(1600).each{
                def msgBody = [massSendId: massSendId,customerDatas:it, tenantId: tenantId]
                kafkaProducerService.send(templateSendTopic, "${massSendId}_${pid}", msgBody)

            }
        }
    }

}
