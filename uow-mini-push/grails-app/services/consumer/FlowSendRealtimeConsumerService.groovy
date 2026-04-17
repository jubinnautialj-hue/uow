package consumer

import com.convertlab.kafka.KafkaConsumerManager
import com.convertlab.redis.LettuceRedisClient
import grails.converters.JSON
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
    def myBMWService
    def channelService
    def templateService

    @Override
    void processKafkaMessage(String key, Map message) {
        log.info("[FlowSendRealtime] receive message: ${message as JSON}")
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

        log.info("[FlowSendRealtime] members: ${message as JSON}")
        message.members?.each { member ->
            log.info("[FlowSendRealtime] member: ${member as JSON}")
            member.pushInfo?.each {
                def result = myBMWService.notification(channel, template, it.os, it.pushId, message.contextList ? member << message.contextList."${member.id}" : member, message.campaignUuid)
                if (result?.code == 0) {
                    def singleMembers = [member];
                    clabService.batchPubSendEvent(channel, template, singleMembers, result as Map, message.campaignUuid,message.batchId?:"")
                } else if (result?.error) {
                    log.error("[FlowSendRealtime] the response of mini push error: ${result.error}")
                } else {
                    log.info("[FlowSendRealtime] NoValidPush, members: ${message as JSON}")
                }
                log.info("[FlowSendRealtime] resp: ${result as JSON}")
            }
        }
    }
}
