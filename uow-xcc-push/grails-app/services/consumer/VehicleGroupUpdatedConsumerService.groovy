package consumer

import app.CampaignTemplate
import com.convertlab.kafka.KafkaConsumerManager
import com.convertlab.redis.LettuceRedisClient
import common.ErrorCode
import common.ReqUtils
import grails.converters.JSON
import groovy.json.JsonSlurper
import groovy.util.logging.Slf4j
import org.joda.time.DateTime
import org.springframework.beans.factory.annotation.Value
import redis.clients.jedis.Jedis

/**
 * Created by cc on 2020/5/28.
 */
@Slf4j
class VehicleGroupUpdatedConsumerService extends KafkaConsumerManager {

    @Value('${kafkaServer.vehicleGroupUpdated.numConsumers}')
    Integer numConsumers
    @Value('${kafkaServer.vehicleGroupUpdated.groupId}')
    String groupId
    @Value('${kafkaServer.vehicleGroupUpdated.topic}')
    String topic
    @Value('${kafkaServer.bootstrap.servers}')
    String bootstrapServers

    LettuceRedisClient idempotentRedis

    def vehicleService

    def redisService

    def tenantHelper

    @Override
    void processKafkaMessage(String key, Map message) {
        log.info("VehicleGroupUpdated receive message: ${message as JSON}")
        def tenantId = message.tenantId;
        def listId = message.listId;

        tenantHelper.doWithTenantId(tenantId as int){
            def campaignTemplates = CampaignTemplate.findAllByTenantIdAndVinsListIdAndStatusAndSendType(tenantId as Integer,listId as Long,"ACTIVE","regular");
            log.info("vehicleGroupUpdated find all:${campaignTemplates as JSON}")
            campaignTemplates.each {template ->
                //visibleTo过期放弃发送
                if (new DateTime(template.visibleTo).beforeNow) {
                    log.info("group update visibleTo beforeNow : ${template as JSON}")
                    return
                }
                def taskId = vehicleService.createExtractTask(template,"vehicleGroupUpdated")

                log.info("vehicleGroupUpdated tmpId: ${template.id}, title: ${template.title}, taskId: ${taskId}")
                if (taskId) {
                    template.taskId = taskId
                    redisService.withRedis { Jedis jedis ->
                        log.info("vehicleGroupUpdated jedis taskId: ${taskId}")
                        //def taskFetchingKey = this.taskFetchingKey(taskId);
                        def taskFetchingKey = "xccpush:task:fetching:" + taskId;
                        log.info("taskFetchingKey: ${taskFetchingKey}")
                        def result = jedis.setex(taskFetchingKey, 7200, (template as JSON).toString())
                        log.info("setex(${result}) taskId: ${taskFetchingKey}: $template")
                    }
                    template.save(flush: true)
                }

            }
        }
    }

}
