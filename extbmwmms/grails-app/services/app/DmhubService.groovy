package app

import com.convertlab.cd.http.HttpClient
import grails.converters.JSON
import org.springframework.beans.factory.annotation.Value

class DmhubService {

    @Value('${apiServer.serverUrl}')
    def apiServerUrl
    @Value('${mmsEventBase.name}')
    def mmsEventBase
    @Value('${mmsSend.name}')
    def mmsSend
    @Value('${mmsDelivered.name}')
    def mmsDelivered
    @Value('${mmsUnsubscribe.name}')
    def mmsUnsubscribe
    @Value('${mmsFailed.name}')
    def mmsFailed

    @Value('${lingyue.apiServerUrl}')
    def apiUrl
    @Value('${lingyue.token}')
    def token

    @Value('${cmsServer.serverUrl}')
    String cmsServerUrl


    def dmhubTokenService
    def accessTokenCacheService


    def addEvent(type, content, method) {
//		log.info("type:$type,method is:${method},content:${content as JSON}")
        def event = mmsEventBase + mmsSend
        if (type == 'delivered') {
            event = mmsEventBase + mmsDelivered
        }
        if (type == "failed") {
            event = mmsEventBase + mmsFailed
        }
        if (type == 'unsubscribe') {
            event = mmsEventBase + mmsUnsubscribe
        }
        def token = accessTokenCacheService.get(content.tenantId)
        def url = "${apiServerUrl}/v1/collector/pushevent?access_token=${token}".toString()
        def req = [
                source     : "mms",
                event      : event,
                channelType: "彩信",
//                externalId:DateUtil.timeStampAddRandom()
        ]
        if (content.batchId) {
            req.attr1 = content.batchId //群发的发送批次
        }
        if (content.mmsName) {
            req.contentName = content.mmsName
        }
        if (content.mmsName) {
            req.targetName = content.mmsName
        }
        if (content.templateId) {
            req.targetId = content.templateId
        }
        if (content.customerId) {
            req.customerId = content.customerId
        }
        if (content.campaignUuid) {
            req.campaign = content.campaignUuid
        }

        if (content.sendDate) {
            req.date = content.sendDate.format("yyyy-MM-dd'T'HH:mm:ss'Z'").toString()
        }
        def res = HttpClient.postForObject(url.toString(), req)
        log.info("add event  ${type} ${method} mms request is :${req as JSON},result is : ${res as JSON}")
        return res
    }

    def batchPushEvents(batchPushData, tenantId) {
        def token = accessTokenCacheService.get(tenantId)
        def url = "${apiServerUrl}/v1/collector/batchPushEvents?access_token=${token}".toString()

        def res = HttpClient.postForObject(url.toString(), batchPushData)
        log.info("add event mms request is :${batchPushData as JSON},result is : ${res as JSON}")
        return res
    }

    /*根据身份查*/

    def getIdentities(access_token, identityType, identityValue) {
        def url = "${apiUrl}/v1/customeridentities?access_token=${access_token}&identityType=${identityType}&identityValue=${identityValue}"
        log.info("Get customer url: $url,identityType: ${identityType},identityValue:${identityValue}")
        def result
        try {
            result = HttpClient.getForObject(url)
        }
        catch (Exception e) {
            log.error("Get customer Exception:", e)
            return null
        }
        log.info("Get customer result: ${result as JSON}")
        return result
    }

    /*根据客户id 查客户属性*/

    def getCustomerByid(access_token, id) {
        def url = "${apiUrl}/v1/customers/${id}?access_token=${access_token}"
        log.info("Get customer url: $url,customerId: ${id}")
        def result
        try {
            result = HttpClient.getForObject(url)
        }
        catch (Exception e) {
            log.error("Get customer--Exception:", e)
            return null
        }
        log.info("Get customer result: ${result as JSON}")
        return result
    }

    /*根据客户id 查客户属性*/

    def getCustomerAttr(access_token, idList, mmsKey) {
        if (idList instanceof List) {
            idList = idList.join(",")
        }
        log.info("=== customerId: ${idList} ===")
        log.info("=== 需要查询的字段：${mmsKey} ===")
        def url = "${apiServerUrl}/v1/customers?access_token=${access_token}&idList=${idList}&select=${mmsKey}&rows=9999&decrypt=true"
        log.info("=== url :${url} ===")
        def result
        try {
            result = HttpClient.getForObject(url)
        }
        catch (Exception e) {
            log.error("=== Get customer exception  ===", e)
            return null
        }
        log.info("=== Get customer result:${result as JSON} === ")
        return result
    }

    def getCampaignByFlowId(flowId, tenantId) {
        def campaignUuid
        try {
            def url = "${cmsServerUrl}/marketingCampaignNew/content?contentId=${flowId}&contentType=flow&x_tenant_id=${tenantId}"
            log.info("[getCampaignByFlowId] request url:${url}")
            def res = HttpClient.getForObject(url)
            log.info("[getCampaignByFlowId] res :${res as JSON}")
            res?.rows.each { lists ->
                if (lists.isEventCampaign) {
                    campaignUuid = lists.campaignUuid
                }
            }
        } catch (Exception e) {
            log.error("[getCampaignByFlowId] error: ${e.message}, flowId: ${flowId}", e)
        }
        return campaignUuid
    }

}