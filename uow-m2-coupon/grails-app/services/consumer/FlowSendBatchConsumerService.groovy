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
    def jiguangService
    def channelService
    def templateService

    @Override
    void processKafkaMessage(String key, Map message) {
        log.info("[FlowSendBatch] receive message: ${message}")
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

        log.info("[FlowSendBatch] members: ${message}")
        message.members?.each { member ->
            log.info("[FlowSendBatch] member: ${member}")
            member.pushInfo?.each {
                sendJiguangNotification(channel, template, it.os, it.pushId, member)
            }
        }
    }

    def sendJiguangNotification(AppNotificationChannel channel, AppNotificationTemplate template, String platform, String cid, Map
            message) {
        log.info("[FlowSendBatch] sendJiguangNotification: ${platform} ${cid} ${message}")
        def result = jiguangService.pushByAlias(channel, template, platform, cid, message)
        log.info("[FlowSendBatch] the response of jiguang push: ${result}")

        if (result.statusCode == 0) {
            clabService.batchPubSendEvent(channel, template, message.members, result as Map, message.campaignUuid)
        } else if (result.error) {
            log.error("[FlowSendBatch] the response of jiguang push error: ${result.error}")
        } else {
            log.info("NoValidPush, members: ${message as JSON}")
        }
    }
}
