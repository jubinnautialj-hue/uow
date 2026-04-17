package consumer

import app.AppNotificationChannel
import app.AppNotificationTemplate
import com.convertlab.kafka.KafkaConsumerManager
import com.convertlab.redis.LettuceRedisClient
import grails.converters.JSON
import groovy.util.logging.Slf4j
import org.springframework.beans.factory.annotation.Value

/**
 * Created by cc on 2020/5/28.
 */
@Slf4j
class MassSendBatchConsumerService extends KafkaConsumerManager {

    @Value('${kafka.massSendBatch.numConsumers}')
    Integer numConsumers
    @Value('${kafka.massSendBatch.groupId}')
    String groupId
    @Value('${kafka.massSendBatch.topic}')
    String topic
    @Value('${kafkaServer.bootstrap.servers}')
    String bootstrapServers

    LettuceRedisClient idempotentRedis

    def clabService
    def channelService
    def templateService
    def massSendService
    def myBMWService

    @Override
    void processKafkaMessage(String key, Map message) {
        log.info("[MassSendBatch] receive message: ${message as JSON}")
        def tenantId = message.tenantId as Integer
        def channel = channelService.getFromCache(tenantId, message.channelId)
        if (!channel) {
            log.warn("[MassSendBatch] no channel found with channelId: ${message.channelId}")
            return
        }
        log.info("channel getFromCache message: ${channel as JSON}")

        def template = templateService.getFromCache(tenantId, message.templateId)
        if (!template) {
            log.warn("[MassSendBatch] no template found with templateId: ${message.templateId}")
            return
        }
        log.info("template getFromCache message: ${template as JSON}")

        def massSend = massSendService.getFromCache(tenantId, message.massSendId)
        if (!massSend) {
            log.warn("[MassSendBatch] no mass send found with massSendId: ${message.massSendId}")
            return
        }
        log.info("massSend getFromCache message: ${massSend as JSON}")

        log.info("[MassSendBatch] members (${message.members.size()}): ${message}")

        def batchId = message.batchId?(message.batchId+""):""
        if (message?.members) {
            if (template.pushType() == 2 || template.pushType() == "2") {
                (message.members as List).collate(50).each { lists ->
                    perHundredSend(channel, template, lists, message.campaignUuid,batchId)
                }
            } else {
                (message.members as List).collate(100).each { lists ->
                    perHundredSend(channel, template, lists, message.campaignUuid,batchId)
                }
            }
        }
    }

    def perHundredSend(AppNotificationChannel channel, AppNotificationTemplate template,List lists,String campaignUuid,String batchId) {
        def result = myBMWService.batchNotification(channel, template, lists, campaignUuid)
        if (result?.code == 0) {
            clabService.batchPubSendEvent(channel, template, lists, result as Map, campaignUuid,batchId)
        } else if (result?.error) {
            log.error("[MassSendBatch] the response of mini push error: ${result.error}")
        } else {
            log.info("[MassSendBatch] NoValidPush, members: ${message as JSON}")
        }
        log.info("[MassSendBatch] resp: ${result as JSON}")
    }

}
