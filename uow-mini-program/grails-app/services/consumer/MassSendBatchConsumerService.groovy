package consumer

import app.AppNotificationChannel
import app.AppNotificationTemplate
import com.convertlab.kafka.KafkaConsumerManager
import com.convertlab.redis.LettuceRedisClient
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
    def miniProgramService
    def channelService
    def templateService
    def massSendService

    @Override
    void processKafkaMessage(String key, Map message) {
        log.info("[MassSendBatch] receive message: ${message}")
        def tenantId = message.tenantId as Integer
        def channel = channelService.getFromCache(tenantId, message.channelId)
        if (!channel) {
            log.warn("[MassSendBatch] no channel found with channelId: ${message.channelId}")
            return
        }

        def template = templateService.getFromCache(tenantId, message.templateId)
        if (!template) {
            log.warn("[MassSendBatch] no template found with templateId: ${message.templateId}")
            return
        }

        def massSend = massSendService.getFromCache(tenantId, message.massSendId)
        if (!massSend) {
            log.warn("[MassSendBatch] no mass send found with massSendId: ${message.massSendId}")
            return
        }

        log.info("[MassSendBatch] members: ${message}")
        message.members?.each { member ->
            log.info("[MassSendBatch] member: ${member}")
            this.sendPushNotification(channel, template, member.os, member.pushId, member)
        }
    }

    private sendPushNotification(AppNotificationChannel channel, AppNotificationTemplate template, String platform, unionId, Map
            message) {
        log.info("[MassSendBatch] sendPushNotification: ${platform} ${unionId} ${message}")
        def result = miniProgramService.notification(channel, template, platform, unionId, message)
        log.info("[MassSendBatch] the response of mini program push: ${result}")

        if (result?.success) {
            clabService.batchPubSendEvent(channel, template, message.members, result as Map, message.campaignUuid)
        } else {
            log.error("[MassSendBatch] the response of mini program push error: ${result.message}, members: ${message}")
        }
    }
}
