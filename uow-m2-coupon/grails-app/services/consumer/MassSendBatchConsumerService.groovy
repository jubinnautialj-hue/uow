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
    def jiguangService
    def channelService
    def templateService
    def massSendService

    @Override
    void processKafkaMessage(String key, Map message) {
        log.info("[MassSendBatch] receive message: ${message}")
        def tenantId = message.tenantId as Integer
        def channel = channelService.getFromCache(tenantId, message.channelId)
        if (!channel) {
            log.warn("no channel found with channelId: ${message.channelId}")
            return
        }

        def template = templateService.getFromCache(tenantId, message.templateId)
        if (!template) {
            log.warn("no template found with templateId: ${message.templateId}")
            return
        }

        def massSend = massSendService.getFromCache(tenantId, message.massSendId)
        if (!massSend) {
            log.warn("no mass send found with massSendId: ${message.massSendId}")
            return
        }

        log.info("[MassSendBatch] members: ${message}")
        message.members?.each { member ->
            log.info("[MassSendBatch] member: ${member}")
            sendJiguangNotification(channel, template, member.os, member.pushId, member)
        }
    }

    def sendJiguangNotification(AppNotificationChannel channel, AppNotificationTemplate template, String platform, String cid, Map
            message) {
        log.info("[MassSendBatch] sendJiguangNotification: ${platform} ${cid} ${message}")
        def result = jiguangService.pushByAlias(channel, template, platform, cid, message)
        log.info("[MassSendBatch] the response of jiguang push: ${result}")

        if (result?.statusCode == 0) {
            clabService.batchPubSendEvent(channel, template, message.members, result as Map, message.campaignUuid)
        } else if (result.error) {
            log.error("[MassSendBatch] the response of jiguang push error: ${result.error}")
        } else {
            log.info("NoValidPush, members: ${message}")
        }
    }
}
