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
class FlowSendRealtimeConsumerService extends KafkaConsumerManager {

    @Value('${kafka.flowSendRealtime.numConsumers}')
    Integer numConsumers
    @Value('${kafka.flowSendRealtime.groupId}')
    String groupId
    @Value('${kafka.flowSendRealtime.topic}')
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
        log.info("[FlowSendRealtime] receive message: ${message}")
        def tenantId = message.tenantId as Integer
        def channel = channelService.getFromCache(tenantId, message.channelId)
        if (!channel) {
            log.warn("[FlowSendRealtime] no channel found with channelId: ${message.channelId}")
            return
        }

        def template = templateService.getFromCache(tenantId, message.templateId)
        if (!template) {
            log.warn("[FlowSendRealtime] no template found with templateId: ${message.templateId}")
            return
        }

        log.info("[FlowSendRealtime] members: ${message}")
        message.members?.each { member ->
            log.info("[FlowSendRealtime] member: ${member}")
            member.pushInfo?.each {
                this.sendPushNotification(channel, template, it?.os, it?.pushId, member)
            }
        }
    }

    private sendPushNotification(AppNotificationChannel channel, AppNotificationTemplate template, String platform, String unionId, Map
            message) {
        log.info("[FlowSendRealtime] sendPushNotification: ${platform} ${unionId} ${message}")
        def result = miniProgramService.notification(channel, template, platform, unionId, message)
        log.info("[FlowSendRealtime] the response of mini program push: ${result}")

        if (result?.success) {
            clabService.batchPubSendEvent(channel, template, message.members, result as Map, message.campaignUuid)
        } else {
            log.error("[FlowSendRealtime] the response of mini program push error: ${result.message}, members: ${message}")
        }
    }
}
