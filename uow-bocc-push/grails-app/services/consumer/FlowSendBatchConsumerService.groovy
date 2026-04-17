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
    def boccService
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
        if (template.pushType() == Constants.PUSH) {
            message.members?.each { member ->
                log.info("[FlowSendBatch] ${template.pushType()} member: ${member}")
                member.pushInfo?.each {
                    this.sendPush(channel, template, it.os, it.pushId, member)
                }
            }
        } else if (template.pushType() == Constants.NOTIFICATION) {
            message.members?.each { member ->
                log.info("[FlowSendBatch] ${template.pushType()} member: ${member}")
                member.pushInfo?.each {
                    this.sendNotification(channel, template, it?.os, member?.id as Long, member)
                }
            }
        }
    }

    def sendPush(channel, template, platform, cid, message) {
        log.info("[FlowSendBatch] sendPush: ${platform} ${cid} ${message}")
        def result = jiguangService.pushByAlias(channel, template, platform, cid, message)
        log.info("[FlowSendBatch] the response of push: ${result}")

        if (result?.statusCode == 0) {
            clabService.batchPubSendEvent(channel, template, message.members, result as Map, message.campaignUuid)
        } else if (result.error) {
            log.error("[FlowSendBatch] the response of push error: ${result.error}")
        } else {
            log.info("[FlowSendBatch] NoValidPush, members: ${message}")
        }
    }

    def sendNotification(channel, template, platform, id, message) {
        log.info("[FlowSendBatch] sendNotification: ${platform} ${id} ${message}")
        def copid = clabService.getCustomerAttr(channel, id, "attr20", true)
        if (!copid) {
            log.warn("[FlowSendBatch] sendNotification NoValidCopid, members: ${message}")
            return
        }
        def result = boccService.sendNotification(channel, template, platform, copid, message)
        log.info("[FlowSendBatch] sendNotification response: ${result}")

        if (result?.isSuccess) {
            clabService.batchPubSendEvent(channel, template, message.members, result as Map, message.campaignUuid)
        } else if (result.error) {
            log.error("[FlowSendBatch] sendNotification response error: ${result.error}")
        } else {
            log.info("[FlowSendBatch] sendNotification NoValidNotification, members: ${message}")
        }
    }
}
