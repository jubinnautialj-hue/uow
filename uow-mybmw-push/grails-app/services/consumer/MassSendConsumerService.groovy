package consumer

import app.AppNotificationTemplate
import com.convertlab.kafka.KafkaConsumerManager
import com.convertlab.redis.LettuceRedisClient
import com.convertlab.rest.HttpClient
import grails.converters.JSON
import groovy.util.logging.Slf4j
import org.springframework.beans.factory.annotation.Value

@Slf4j
class MassSendConsumerService extends KafkaConsumerManager {

    @Value('${kafka.massAppNotificationResult.numConsumers}')
    Integer numConsumers
    @Value('${kafka.massAppNotificationResult.groupId}')
    String groupId
    @Value('${kafka.massAppNotificationResult.topic}')
    String topic
    @Value('${kafkaServer.bootstrap.servers}')
    String bootstrapServers

    @Value('${dataExtractor.serverUrl}')
    String serverUrl

    LettuceRedisClient idempotentRedis

    def clabService
    def channelService
    def templateService
    def massSendService
    def myBMWService

    @Override
    void processKafkaMessage(String key, Map message) {
        log.info("[MassSendConsumerService] receive message: ${message as JSON}")
        def tenantId = message.tenantId as Integer
        def channel = channelService.getFromCache(tenantId, message.transData.channelId)
        if (!channel) {
            log.warn("[MassSendConsumerService] no channel found with channelId: ${message.transData.channelId}")
            return
        }

        def template = templateService.getFromCache(tenantId, message.transData.templateId)
        if (!template) {
            log.warn("[MassSendConsumerService] no template found with templateId: ${message.templateId}")
            return
        }

        log.info("[MassSendConsumerService] members: ${message as JSON}")
        message.rows?.each { member ->
            log.info("[MassSendConsumerService] rows: ${member as JSON}")

                def campaign=[campaign:null]
                def contextList =[(member.get("apppush.customerId").toString()):campaign]
                message.put("contextList",contextList)
                def members =[pushId:member.get("apppush.pushId"),os:member.get("apppush.os"),id:member.get("apppush.customerId"),underControl:false]
                def membersSend=[members]
                log.info("[MassSendConsumerService] message: ${message as JSON}")
                def result = myBMWService.notification(channel, template, member.get("apppush.os"), member.get("apppush.pushId"), message.contextList ? members << message.contextList."${members.id}" : members, message.transData.campaignUuid)
                log.info("[MassSendConsumerService] resp: ${result as JSON}")

                if (result?.code == 0) {

                    clabService.batchPubSendEvent(channel, template, membersSend, result as Map, message.transData.campaignUuid)
                } else if (result?.error) {
                    log.error("[MassSendConsumerService] the response of mybmw push error: ${result.error}")
                } else {
                    log.info("[MassSendConsumerService] NoValidPush, members: ${message as JSON}")
                }
                log.info("[MassSendConsumerService] resp: ${result as JSON}")

        }

    }


}
