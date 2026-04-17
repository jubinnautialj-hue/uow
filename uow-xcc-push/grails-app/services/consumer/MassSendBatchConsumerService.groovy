package consumer

import app.CampaignTemplate
import com.convertlab.kafka.KafkaConsumerManager
import com.convertlab.redis.LettuceRedisClient
import com.fasterxml.jackson.databind.ObjectMapper
import common.ErrorCode
import common.ReqUtils
import grails.converters.JSON
import grails.gorm.transactions.Transactional
import groovy.json.JsonSlurper
import groovy.util.logging.Slf4j
import net.logstash.logback.encoder.org.apache.commons.lang3.StringUtils
import org.springframework.beans.factory.annotation.Value
import redis.clients.jedis.Jedis

/**
 * Created by cc on 2020/5/28.
 */
@Slf4j
class MassSendBatchConsumerService extends KafkaConsumerManager {

    @Value('${kafkaServer.massSendBatch.numConsumers}')
    Integer numConsumers
    @Value('${kafkaServer.massSendBatch.groupId}')
    String groupId
    @Value('${kafkaServer.massSendBatch.topic}')
    String topic
    @Value('${kafkaServer.bootstrap.servers}')
    String bootstrapServers

    @Value('${rediskey.vin.validtime}')
    Integer validTime

    LettuceRedisClient idempotentRedis

    def redisService
    def campaignService
    def tenantHelper

    @Override
    void processKafkaMessage(String key, Map message) {
        log.info("[MassSendBatch] receive message: ${message as JSON}")

        def totalRecords= message.totalRecords as long;
        def records= message.records as long;
        log.info("[MassSendBatch] ${message.taskId}, total: ${totalRecords}, current: ${records} ${message.rows.size()}")
        def tenantId=message.tenantId;

        def tempId = message.transData?.templateId
        redisService.withRedis { Jedis jedis ->
            def taskFetchingKey = this.taskFetchingKey(message.taskId)
            def redisResp = jedis.get(taskFetchingKey)
            log.info("getex taskId: ${taskFetchingKey}: $redisResp")
            if (redisResp) {
                def template = new JsonSlurper().parseText(redisResp) as Map
                if((tempId as int) != (template.id as int)){
                    log.error(" template id not same error")
                }
                def goods=message.rows?.collect { it."goods.uuid" }
                def sendVins=[]
                def sendIds=message.rows?.collect { it."goods.id" }

                goods.each {it->
                    if(it.trim().length() != 17){
                        records--
                        log.info("mass send vin lenth is error，vin="+it)
                        return
                    }
                    def vinCheckKey = "xccpush:check:${tenantId}:${tempId}:${it.trim()}".toString()

                    def printVin =  "*****"+ it.trim().substring(it.trim().length()-6)
                    def printKey = "xccpush:check:${tenantId}:${tempId}:${printVin}".toString()

                    if(jedis.exists(vinCheckKey)){
                        records--
                        log.info("massSendBatch duplicate vin,${printKey}")
                    }else {
                        def result = jedis.setnx(vinCheckKey,"vin_${it.trim()}")
                        if (result){
                            sendVins.add(it.trim())
                            jedis.expire(vinCheckKey, validTime)
                        }else {
                            records--
                        }
                        log.info("massSendBatch setnx redisVin(${result}) vinCheckKey: ${printKey}, validTime: ${validTime}")
                    }
                }
                def resp = campaignService.addVINs(template.xccCampaignId, sendVins, sendIds,"extract")

                log.info("tmpId: ${template.xccCampaignId}, title: ${template.title}, vinsList: ${template.vinsListName}, add vins resp:${resp}")

                //----------统计结果----------------
                //记录 template 累计结果
                def templateSendCountKey = "xccpush:template:sendkey:" + tempId;
                //记录当前template db 中的vinsTotal

                def result = jedis.incrBy(templateSendCountKey,records)

                log.info("templateSendCountKey: ${templateSendCountKey}, result:${result}")
                
            }
        }
    }

    static taskFetchingKey(taskId) {
        "xccpush:task:fetching:${taskId}".toString()
    }

}
