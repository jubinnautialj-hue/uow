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
class FlowSendBatchConsumerService extends KafkaConsumerManager {

    @Value('${kafka.flowSendBatch.numConsumers}')
    Integer numConsumers
    @Value('${kafka.flowSendBatch.groupId}')
    String groupId
    @Value('${kafka.flowSendBatch.topic}')
    String topic
    @Value('${kafkaServer.bootstrap.servers}')
    String bootstrapServers

    LettuceRedisClient idempotentRedis

    def clabService
    def miniProgramService
    def channelService
    def templateService

    @Override
    void processKafkaMessage(String key, Map message) {
        log.info("[FlowSendBatch] receive message: ${message}")
        def tenantId = message.tenantId as Integer
        def channel = channelService.getFromCache(tenantId, message.channelId)
        if (!channel) {
            log.warn("[FlowSendBatch] no channel found with channelId: ${message.channelId}")
            return
        }

        def template = templateService.getFromCache(tenantId, message.templateId)
        if (!template) {
            log.warn("[FlowSendBatch] no template found with templateId: ${message.templateId}")
            return
        }

        log.info("[FlowSendBatch] members: ${message}")
        message.members?.each { member ->
            log.info("[FlowSendBatch] member: ${member}")
            member.pushInfo?.each {
                this.sendNotification(channel, template, it.os, it.pushId, member)
            }
        }
    }

    private sendNotification(AppNotificationChannel channel, AppNotificationTemplate template, String platform, String unionId, Map
            message) {
        log.info("[FlowSendBatch] sendPushNotification: ${platform} ${unionId} ${message}")
        def result = miniProgramService.notification(channel, template, platform, unionId, message)
        log.info("[FlowSendBatch] the response of mini program push: ${result}")

        if (result?.success) {
            clabService.batchPubSendEvent(channel, template, message.members, result as Map, message.campaignUuid)
        } else {
            log.error("[FlowSendBatch] the response of mini program push error: ${result.message}, members: ${message}")
        }
    }
}
