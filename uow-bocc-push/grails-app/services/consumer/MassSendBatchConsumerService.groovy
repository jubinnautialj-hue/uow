package consumer


import com.convertlab.kafka.KafkaConsumerManager
import com.convertlab.redis.LettuceRedisClient
import common.Constants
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
    def boccService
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
        if (template.pushType() == Constants.PUSH) {
            message.members?.each { member ->
                log.info("[MassSendBatch] ${template.pushType()} member: ${member}")
                this.sendPush(channel, template, member?.os, member?.pushId, member)
            }
        } else if (template.pushType() == Constants.NOTIFICATION) {
            message.members?.each { member ->
                log.info("[MassSendBatch] ${template.pushType()} member: ${member}")
                this.sendNotification(channel, template, member?.os, member?.id as Long, member)
            }
        }

    }

    def sendPush(channel, template, platform, cid, message) {
        log.info("[MassSendBatch] sendPush: ${platform} ${cid} ${message}")
        def result = jiguangService.pushByAlias(channel, template, platform, cid, message)
        log.info("[MassSendBatch] the response of push: ${result}")

        if (result?.statusCode == 0) {
            clabService.batchPubSendEvent(channel, template, message.members, result as Map, message.campaignUuid)
        } else if (result.error) {
            log.error("[MassSendBatch] the response of push error: ${result.error}")
        } else {
            log.info("[MassSendBatch] NoValidPush, members: ${message}")
        }
    }

    def sendNotification(channel, template, platform, id, message) {
        log.info("[MassSendBatch] sendNotification: ${platform} ${id} ${message}")
        def copid = clabService.getCustomerAttr(channel, id, "attr20", true)
        if (!copid) {
            log.warn("[MassSendBatch] sendNotification NoValidCopid, members: ${message}")
            return
        }
        def result = boccService.sendNotification(channel, template, platform, copid, message)
        log.info("[MassSendBatch] sendNotification response: ${result}")

        if (result?.isSuccess) {
            clabService.batchPubSendEvent(channel, template, message.members, result as Map, message.campaignUuid)
        } else if (result.error) {
            log.error("[MassSendBatch] sendNotification response error: ${result.error}")
        } else {
            log.info("[MassSendBatch] sendNotification NoValidNotification, members: ${message}")
        }
    }
}
