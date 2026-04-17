package mms

import common.SerialNumberUtils
import grails.converters.JSON
import grails.gorm.transactions.Transactional
import org.springframework.beans.factory.annotation.Value
import redis.clients.jedis.Jedis

@Transactional
class MmsFlowService {

    def mmsWemediaService
    def tenantHelper
    def nativeInsertService
    def dmhubService
    def mmsRechargeService
    def redisService
    def commonService
    def ums86SendMmsService

    @Value('${mmsEventBase.name}')
    def mmsEventBase
    @Value('${mmsClicked.name}')
    def mmsClicked

    final static int expire = 3600 //second

    def send(data) {
        def phone = data.mobile
        def templateId = data.templateId
        def tenantId = data.tenantId
        def customerId = data.customerId
        def serialNumber = SerialNumberUtils.getSerialNumber()

        if (!data.campaignUuid && data.flowId) {
            String campaign

            def key = "uow:mms:flowId:${data.flowId}"
            redisService.withRedis { Jedis jedis ->
                campaign = jedis.get(key)
            }
            if (!campaign) {
                campaign = dmhubService.getCampaignByFlowId(data.flowId, tenantId)
                redisService.withRedis { Jedis jedis ->
                    def result = jedis.setex(key, expire, campaign)
                    log.info("uow-mms:flowId redis setex ($key) resp: $result, campaign:${campaign}")
                }
            }
            data.campaignUuid = campaign
        }


        MmsTemplate mmsTemplate = MmsTemplate.findById(templateId as Long)
        if (!mmsTemplate) {
            log.info("no template exits")
            return
        }
        def messageBody = [
                type        : "flow",
                tenantId    : tenantId,
                flowId      : data.flowId,
                customerId  : data.customerId,
                templateId  : templateId,
                mmsName     : mmsTemplate.name,
                phone       : phone,
                messageId   : serialNumber,
                status      : "sending",
                campaignUuid: data.campaignUuid
        ]

        /*def key = "mmsrecharge_${tenantId}"
        def  preCount = mmsRechargeService.getRemainCount(tenantId) as Long
        def  nowCount = preCount - 1
        if(nowCount < 0){
            log.info("mms count is not enough!")
            return
        }
        redisService.withRedis { jedis ->
            jedis.set(key, nowCount.toString())
        }*/

        List<TemplateMapping> templateMappings = TemplateMapping.findAllByUowTemplateId(templateId)

        if (!templateMappings) {
            def res = ums86SendMmsService.um86SendMms(mmsTemplate, null, serialNumber, phone, data.flowId)
            if (!res || !res.ok) {
                log.info("=== MMS failed to send：${res as JSON} ===")
                messageBody.status = "failed"
                return save(messageBody)
            }
            dmhubService.addEvent("send", messageBody, "flow")
            return save(messageBody)
        } else {
            def dynamicData = ums86SendMmsService.ums86DynamicData(tenantId, templateId, phone, customerId, templateMappings)
            if (mmsTemplate.url) {
                dynamicData = ums86SendMmsService.addUrl(dynamicData, mmsTemplate.url, tenantId, customerId, templateId, mmsTemplate.name, data.campaignUuid)
            }
            def res = ums86SendMmsService.um86SendMms(mmsTemplate, dynamicData, serialNumber, null, data.flowId)
            if (!res || !res.ok) {
                log.info("=== MMS failed to send：${res as JSON} ===")
                messageBody.status = "failed"
                return save(messageBody)
            }
            dmhubService.addEvent("send", messageBody, "flow")
            return save(messageBody)
        }
    }

    def save(data) {
        SingleSendLog sendLog = new SingleSendLog()
        sendLog.type = data.type
        sendLog.tenantId = data.tenantId
        if (data.flowId) {
            sendLog.flowId = data.flowId
        }
        if (data.customerId) {
            sendLog.customerId = data.customerId
        }
        sendLog.templateId = data.templateId
        sendLog.phone = data.phone
        sendLog.messageId = data.messageId
        sendLog.status = data.status
        if (data.campaignUuid) {
            sendLog.campaignUuid = data.campaignUuid
        }
        sendLog.save(flush: true)
        return sendLog
    }
}
