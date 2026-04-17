package app

import com.convertlab.rest.HttpClient
import com.fasterxml.jackson.databind.ObjectMapper
import com.google.common.cache.CacheBuilder
import com.google.common.cache.CacheLoader
import com.google.common.cache.LoadingCache
import grails.converters.JSON
import org.joda.time.DateTime

import java.util.concurrent.TimeUnit

/**
 * Created by cc on 2020/5/28.
 */
class ClabService {

    LoadingCache<String, String> tokenCache = CacheBuilder.newBuilder().maximumSize(500).expireAfterWrite(10, TimeUnit.MINUTES).build(
            new CacheLoader<String, String>() {
                @Override
                String load(String key) throws Exception {
                    loadToken(key)
                }
            }
    )

    def channelService

    def getPushId(String customerId) {
        try {
            def token = getTokenFromCache(channel.tenantId, channel.channelId)
            if (!token) return
            def url = channel?.parsedPluginMeta?.clabapp?.url
            def resp = HttpClient.getForObject("$url/v1/customers/$customerId?access_token=$token")
            log.info("get customers ${customerId} resp: ${resp}")

            return resp?.attr?.attr14
        } catch (Exception e) {
            log.info("upload reports failed", e)
        }
        return null
    }

    def uploadReports(AppNotificationChannel channel, List<AppNotificationMassSend> massSends) {
        def reports = massSends.collect { massSend ->
            [
                    tenantId      : massSend.tenantId,
                    massSendId    : massSend.massSendId,
                    templateId    : massSend.templateId,
                    channelId     : massSend.channelId,
                    sentCount     : massSend.sentCount,
                    deliveredCount: massSend.deliveredCount,
                    clickedCount  : massSend.clickedCount,
            ]
        }
        def payload = [type: "appPush", reports: reports]
        try {
            def token = getTokenFromCache(channel.tenantId, channel.channelId)
            if (!token) return
            def url = channel?.parsedPluginMeta?.clabapp?.url
            log.info("upload reports data: ${payload as JSON}")
            def resp = HttpClient.postForObject("${url}/v1/sms/report?access_token=${token}", payload)
            log.info("upload reports resp: ${resp}")
        } catch (Exception e) {
            log.info("upload reports failed", e)
        }
    }

    def batchPubSendEvent(AppNotificationChannel channel, AppNotificationTemplate template, members, pushIdRets, campaignUuid,batchId) {
        log.info("[batchPubSendEvent] resp: ${pushIdRets as JSON},members: ${members as JSON}")
        def events = []
        def parsedPluginInfo = null
        if (template && template.pluginInfo) {
            parsedPluginInfo = new ObjectMapper().readValue(template.pluginInfo, Map.class)
            log.info("parsedPluginInfo: ${parsedPluginInfo as JSON}")
        }
        members?.each { member ->
            def status = pushIdRets?."msg"
            if (member.id) {
                def data = [:]
                data.customerId = member.id
                data.campaign = campaignUuid ?: member.campaign
                data.date = new DateTime().toString("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'")
                data.c_model = template.name
                data.c_model_id = template.templateId
                data.c_brand = "MINI"


                if (parsedPluginInfo) {
                    def pushType=parsedPluginInfo.pushType
                    def agentType = parsedPluginInfo.agentType
                    def cagentType=""
                    def cMsgType=""
                    switch (pushType) {
                        case "0":
                            cMsgType="notification"
                            break;
                        case "1":
                            cMsgType="push"
                            break
                        case "2":
                            cMsgType="all"
                            break;
                        default:
                            cMsgType=""
                    }

                    switch (agentType) {
                        case "0":
                            cagentType="all"
                            break;
                        case "1":
                            cagentType="Android"
                            break
                        case "2":
                            cagentType="IOS"
                            break;
                        default:
                            cagentType=""
                    }
                    data.c_message_type = cMsgType // 1  Notification:0 all:2
                    data.c_push_type = parsedPluginInfo.campaignType
                    data.c_agent_type = cagentType  //Android:1  IOS:2   all:0
                    data.c_agent_version_required = parsedPluginInfo.agentVersionRequired
                    data.c_agent_version = parsedPluginInfo.agentVersion
                }

                data.c_batch_id = batchId
                data.c_result_code = "发送成功"
                data.c_result_message = pushIdRets.msg?pushIdRets.msg:""
                events.add(data)
            }
        }
        if (events) {
            def payload = [events: events, commonProps: [event: "c_app_push_notification"]]
            try {
                def token = getTokenFromCache(channel.tenantId, channel.channelId)
                if (!token) return
                def url = channel?.parsedPluginMeta?.clabapp?.url
                log.info("batch pub send event data: ${payload as JSON}")
                def resp = HttpClient.postForObject("$url/v1/collector/batchPushEvents?access_token=${token}", payload)
                log.info("batch pub send event resp: ${resp as JSON}")
            } catch (Exception e) {
                log.error("batch pub send event failed", e)
            }
        }
    }

    /**
     * 查询客户属性
     * @param channel
     * @param customerId
     * @param attr
     * @param isExtAttr
     * @return
     */
    def getCustomerAttr(AppNotificationChannel channel, customerId, attr, boolean ... isExtAttr) {
        try {
            def token = getTokenFromCache(channel.tenantId, channel.channelId)
            if (!token) return
            def url = channel?.parsedPluginMeta?.clabapp?.url
            def resp = HttpClient.getForObject("${url}/v1/customers/${customerId}?access_token=${token}")
            return isExtAttr ? resp?.attr?.get(attr) : resp?.get(attr)
        } catch (Exception e) {
            log.error("getCustomerAttr failed ${customerId} ${attr} ${isExtAttr}", e)
        }
    }

    def getTokenFromCache(tenantId, channelId) {
        tokenCache.get(tokenCacheKey(tenantId, channelId))
    }

    private loadToken(String key) {
        def items = key.tokenize('@')
        getToken(channelService.getFromCache(items[0], items[1]))
    }

    private getToken(AppNotificationChannel channel) {
        def url = channel?.parsedPluginMeta?.clabapp?.url
        def appId = channel?.parsedPluginMeta?.clabapp?.appId
        def secret = channel?.parsedPluginMeta?.clabapp?.secret
        log.info("get clab api token appId ${appId} ${secret} ${url}")
        if (!url || !appId || !secret) return
        try {
            def resp = HttpClient.getForObject("${url}/security/accesstoken?grant_type=client_credentials&appid=${appId}&secret=${secret}")
            log.info("get clab api token resp: ${resp}")
            return resp?.access_token ?: ""
        } catch (Exception e) {
            log.error("error occurred while get clab api token", e)
        }
        return ""
    }

    static tokenCacheKey(tenantId, channelId) {
        "${tenantId}@${channelId}".toString()
    }
}
