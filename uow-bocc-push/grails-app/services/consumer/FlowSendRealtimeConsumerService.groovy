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
    def jiguangService
    def boccService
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

        log.info("[FlowSendRealtime] ${template.pushType()} members: ${message}")
        if (template.pushType() == Constants.PUSH) {
            message.members?.each { member ->
                log.info("[FlowSendRealtime] ${template.pushType()} member: ${member}")
                member.pushInfo?.each {
                    this.sendPush(channel, template, it.os, it.pushId, member)
                }
            }
        } else if (template.pushType() == Constants.NOTIFICATION) {
            message.members?.each { member ->
                log.info("[FlowSendRealtime] ${template.pushType()} member: ${member}")
                member.pushInfo?.each {
                    this.sendNotification(channel, template, it?.os, member?.id as Long, member)
                }
            }
        }
    }

    def sendPush(channel, template, platform, cid, message) {
        log.info("[FlowSendRealtime] sendPush: ${platform} ${cid} ${message}")
        def result = jiguangService.pushByAlias(channel, template, platform, cid, message)
        log.info("[FlowSendRealtime] the response of push: ${result}")

        if (result?.statusCode == 0) {
            clabService.batchPubSendEvent(channel, template, message.members, result as Map, message.campaignUuid)
        } else if (result.error) {
            log.error("[FlowSendRealtime] the response of push error: ${result.error}")
        } else {
            log.info("[FlowSendRealtime] NoValidPush, members: ${message}")
        }
    }

    def sendNotification(channel, template, platform, id, message) {
        log.info("[FlowSendRealtime] sendNotification: ${platform} ${id} ${message}")
        def copid = clabService.getCustomerAttr(channel, id, "attr20", true)
        if (!copid) {
            log.warn("[FlowSendRealtime] sendNotification NoValidCopid, members: ${message}")
            return
        }
        def result = boccService.sendNotification(channel, template, platform, copid, message)
        log.info("[FlowSendRealtime] sendNotification response: ${result}")

        if (result?.isSuccess) {
            clabService.batchPubSendEvent(channel, template, message.members, result as Map, message.campaignUuid)
        } else if (result.error) {
            log.error("[FlowSendRealtime] sendNotification response error: ${result.error}")
        } else {
            log.info("[FlowSendRealtime] sendNotification NoValidNotification, members: ${message}")
        }
    }
}
