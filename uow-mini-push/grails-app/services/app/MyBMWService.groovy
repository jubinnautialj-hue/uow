package app

import com.alibaba.fastjson.JSONObject
import com.convertlab.cd.http.HttpClient
import grails.converters.JSON
import groovy.json.JsonSlurper
import org.apache.commons.lang.StringEscapeUtils
import org.springframework.beans.factory.annotation.Value
import org.springframework.http.*
import org.springframework.web.client.RestClientException
import org.springframework.web.client.RestTemplate
import template.ParamsHandler
import template.TemplateUtils

import java.security.MessageDigest
import java.util.regex.Matcher
import java.util.regex.Pattern

/**
 * Created by cc on 2020/5/28.
 */
class MyBMWService {

    @Value('${customerService.serverUrl}')
    String customerServiceUrl

    @Value('${uow.tenantId}')
    String tenantId

    @Value('${miniapi.url}')
    String appUrl

    @Value('${miniapi.batchUrl}')
    String appBatchUrl

    @Value('${miniapi.appKey}')
    String appAppKey

    @Value('${miniapi.salt}')
    String appSalt

    @Value('${cmsServer.serverUrl}')
    String cmsServerUrl

    def notification(AppNotificationChannel channel, AppNotificationTemplate template, String platform, String cid, member, String campaignUuid) {
//        def url = channel?.parsedPluginMeta?.miniapi?.url

        //秒针加参 优先使用模板关联的campaignId
        def campaignInfo = this.findCampaignInfo(template.templateId)
        def templateCampainUuid = null
        campaignInfo?.rows.each{lists ->
            if(lists && lists.isEventCampaign == true){
                templateCampainUuid = lists.campaignUuid
            }
        }
        def flowCampaignId= member.campaign?:member.context.campaign
        if(!campaignUuid){
            campaignUuid=templateCampainUuid?:flowCampaignId
        }
        def payload = this.getPayload(channel, template, platform, cid, member, campaignUuid)
        def header = this.getHeader(channel, template, platform, payload)
        try {
            log.info("${cid} notification url: ${appUrl} header: ${header as JSON} param: ${member}, payload: ${payload as JSON}")
            def resp = HttpClient.postForObject(appUrl, payload, header)
            log.info("${cid} notification resp: ${resp}")
            return resp;
        } catch (Exception e) {
            log.error("batch pub send event failed", e)
        }
    }

    def batchNotification(AppNotificationChannel channel, AppNotificationTemplate template, List members, String campaignUuid) {
        def resp
//        def url = channel?.parsedPluginMeta?.miniapi?.batchUrl

        def payload = this.getPayload(channel, template, members, campaignUuid)

        def priorityVal = template.messagePriority()
        def body=["topic":priorityVal]
        body.messages=payload

        def header = this.getHeader(channel, body)
        try {
            log.info("batch notification url: ${appBatchUrl} header: ${header as JSON} payload (${payload.size()}): ${body as JSON}")
            resp = post(appBatchUrl, body, header)
            log.info("batch notification resp: ${resp}")
            return resp
        } catch (Exception e) {
            log.error("batch pub send event failed", e)
        }
    }

    Map getPayload(AppNotificationChannel channel, AppNotificationTemplate template, String platform, String cid, message, String campaignUuid) {
        return composeNotificationTemplate(channel, template, cid, message, campaignUuid)
    }

    Map composeNotificationTemplate(AppNotificationChannel channel, AppNotificationTemplate template, String cid, member, String campaignUuid) {
        def title = ParamsHandler.handleTemplate(template.title, member)
        def content = ParamsHandler.handleTemplate(template.content, member)
        def link = ParamsHandler.handleLink(template.deepLink())

        def payload = [
                usid       : cid,
                msgTitle   : title,
                msgDetail  : content,
                redirectUrl: template.deepLink(),
                picUrl     : template.pic(),
                msgType    : template.pushType(),
                pushType   : template.campaignType(),
                agentType  : template.agentType(),
                appType    : "mini"
        ]
        if (template.agentVersionRequired()) {
            payload.targetAgentVersions = filterVersions(template.agentVersionRequired(), template.agentVersion(), channel.versions())
        } else {
            payload.agentVersion = template.agentVersion()
        }

        if (payload.redirectUrl) {
            payload.redirectUrl = payload.redirectUrl + link
            link = "&"
            if (template.voc()) {
                def resp = encodeId(String.valueOf(member.id))
                payload.redirectUrl = resp.encodedIdStr ? payload.redirectUrl + "cl_cid=" + resp.encodedIdStr + link : payload.redirectUrl
            }
            if (template.pushType() == "0") {
                if (campaignUuid) {
                    payload.redirectUrl = payload.redirectUrl + "cl_cp=" + campaignUuid + link
                }
                if (payload.redirectUrl.indexOf("mz_cm") < 0) {
                    payload.redirectUrl = payload.redirectUrl + "mz_cm=8081" + link
                }
                if (template.materialId()) {
                    payload.redirectUrl = payload.redirectUrl + "cl_source2=" + template.materialId() + link
                }
            }
            if (template.extras) {
                def extras = new JsonSlurper().parseText(template.extras) as Map
                log.info("template extras :${extras}")
                def deepLink = getDeepLink(extras, member, link)
                log.info("template extras deepLink :${deepLink}")
                payload.redirectUrl = payload.redirectUrl + deepLink
            }
            payload.redirectUrl = payload.redirectUrl.substring(0, payload.redirectUrl.length() - 1)
        }

        return payload
    }

    def getDeepLink(extrasMap, member, link) {
        def deepLink = ""
        extrasMap.keySet().each { it ->
            if (it.startsWith("deeplink_")) {
                def value = extrasMap.get(it)
                deepLink += it.substring(9) + "=" + value + link
            }
        }
        Optional<String> opt = TemplateUtils.render(deepLink, TemplateUtils.processModel(member))
        return opt.get()
    }

    Map getHeader(AppNotificationChannel channel, AppNotificationTemplate template, String platform, Map payload) {
        return composeNotificationHeader(channel, template, payload)
    }

    Map composeNotificationHeader(AppNotificationChannel channel, AppNotificationTemplate template, Map payload) {
//        def appKey = channel?.parsedPluginMeta?.miniapi?.appKey
//        def salt = channel?.parsedPluginMeta?.miniapi?.salt

        def sign = getMD5(JSONObject.toJSON(payload).toString() + appSalt)
        return [appkey: appAppKey, sign: sign]
    }

    def post(url, payload, Map<String, String> header) {
        ResponseEntity<String> res = null
        HttpEntity entity = null
        RestTemplate restTemplate = HttpClient.restTemplate
        if (payload != null) {
            HttpHeaders headers = new HttpHeaders()
            headers.setContentType(MediaType.APPLICATION_JSON)
            for (String k : header.keySet()) {
                headers.add(k, header.getOrDefault(k, ""));
            }

            entity = new HttpEntity(payload, headers)
        }
        try {
            res = restTemplate.exchange(url, HttpMethod.POST, entity, String.class)
        } catch (RestClientException e) {
            log.error("request body: ${entity}", e)
        }
        if (res?.hasBody()) {
            return new JsonSlurper().parseText(res.getBody())
        } else {
            return ""
        }
    }

    List getPayload(AppNotificationChannel channel, AppNotificationTemplate template, List members, String campaignUuid) {
        def payloads = []

        def encodeResp = [error: "error"]
        log.info("batch template:${template as JSON}")
        if (template.voc()) {
            def encode = []
            members.each { encode.add(String.valueOf(it.id)) }
            encodeResp = batchEncodeId(encode)
        }
        if (template.pushType() == 2 || template.pushType() == "2") {
            polymerList(payloads, members, channel, template, encodeResp, campaignUuid,0);
            polymerList(payloads, members, channel, template, encodeResp, campaignUuid,1);
        } else {
            def ptype=template.pushType() as Integer
            polymerList(payloads, members, channel, template, encodeResp, campaignUuid,ptype);
        }
        return payloads
    }

    def polymerList(payloads, members, channel, template, encodeResp, campaignUuid,pushType) {
        members.each {

            def msgId = "uow-" + UUID.randomUUID().toString().replaceAll("-", "").trim();
            msgId = msgId.length() > 40 ? msgId.substring(0, 40) : msgId;
            def payload = [
                    msgId      : msgId,
                    usid       : it.pushId,
                    msgTitle   : ParamsHandler.handleTemplate(template.title, it),
                    msgDetail  : ParamsHandler.handleTemplate(template.content, it),
                    msgTitleEn : "",
                    msgDetailEn: "",
                    redirectUrl: template.deepLink(),
                    msgType    : pushType,
                    pushType   : template.campaignType(),
                    agentType  : template.agentType(),
                    appType    : "mini"
            ]
            if (template.agentVersionRequired()) {
                payload.targetAgentVersions = filterVersions(template.agentVersionRequired(), template.agentVersion(), channel.versions())
            } else {
                payload.agentVersion = template.agentVersion()
            }

            if (payload.redirectUrl) {
                def link = ParamsHandler.handleLink(template.deepLink())
                payload.redirectUrl = payload.redirectUrl + link
                link = "&"
                /*if (template.voc()) {
                    payload.redirectUrl = encodeResp.error ? payload.redirectUrl : payload.redirectUrl + "cl_cid=" + encodeResp.get(it.id.toString()) + link
                }*/
                if (pushType == 0) {
                    if (payload.redirectUrl.indexOf("mz_cm") < 0) {
                        payload.redirectUrl = payload.redirectUrl + "mz_cm=8081" + link
                    }
                    if (campaignUuid) {
                        payload.redirectUrl = payload.redirectUrl + "cl_cp=" + campaignUuid + link
                    }
                    if (template.materialId()) {
                        payload.redirectUrl = payload.redirectUrl + "cl_source2=" + template.materialId() + link
                    }
                }
                payload.redirectUrl = payload.redirectUrl.substring(0, payload.redirectUrl.length() - 1)
            }
            payloads.add(payload)
        }
    }

    Map getHeader(AppNotificationChannel channel, Map payload) {
//        def appKey = channel?.parsedPluginMeta?.miniapi?.appKey
//        def salt = channel?.parsedPluginMeta?.miniapi?.salt

        def sign = encrypByMd5(JSONObject.toJSON(payload).toString() + appSalt)
        return [appkey: appAppKey, sign: sign]
    }

    /**
     * 版本过滤
     * @param operator
     * @param compareVersion
     * @param versions
     * @return
     */
    def filterVersions(operator, compareVersion, versions) {
        def filterResult = []
        versions.each { version ->
            if (operator) {
                switch (operator) {
                    case ">=":
                        if (compareAppVersion(version, compareVersion) >= 0)
                            filterResult << version
                        break;
                    case "=":
                        if (compareAppVersion(version, compareVersion) == 0)
                            filterResult << version
                        break
                    case "<":
                        if (compareAppVersion(version, compareVersion) < 0)
                            filterResult << version
                        break;
                    default:
                        filterResult << version
                }
            } else {
                filterResult << version
            }
        }
        log.info("filterResult(${operator} ${compareVersion}) ${filterResult}")

        return filterResult
    }

    def compareAppVersion(String version1, String version2) {
        def v1 = version1.tokenize('.')
        def v2 = version2.tokenize('.')

        def commonIndices = Math.min(v1.size(), v2.size())

        def idx = 0, diff = 0
        while (idx < commonIndices
                && (diff = v1[idx].length() - v2[idx].length()) == 0
                && (diff = v1[idx].compareTo(v2[idx])) == 0) {
            ++idx;
        }

        diff = (diff != 0) ? diff : v1.size() - v2.size()

        return diff
    }

    String getMD5(String message) {
        String encodeStr = ""
        try {
            MessageDigest md = MessageDigest.getInstance("MD5")
            md.update(StringEscapeUtils.unescapeJava(formatStr(message)).getBytes())

            encodeStr = byte2Hex(md.digest())
        } catch (Exception e) {
            println "HmacMD5 Exception $e"
        }
        return encodeStr
    }
    String encrypByMd5(String context){
        MessageDigest md = MessageDigest.getInstance("MD5");
        md.update(StringEscapeUtils.unescapeJava(formatStr(context)).getBytes());
        byte[] encryContext = md.digest();
        int i;
        StringBuffer buf = new StringBuffer("");
        for (int offset = 0; offset < encryContext.length; offset++) {
            i = encryContext[offset];
            if (i < 0){i += 256};
            if (i < 16){buf.append("0")};
            buf.append(Integer.toHexString(i));
        }
        return buf.toString();
    }

    /**
     * 将byte转为16进制
     *
     * @param bytes
     * @return
     */
    String byte2Hex(byte[] bytes) {
        StringBuffer stringBuffer = new StringBuffer()
        String temp = null
        for (int i = 0; i < bytes.length; i++) {
            temp = Integer.toHexString(bytes[i] & 0xFF)
            if (temp.length() == 1) {
                // 1得到一位的进行补0操作
                stringBuffer.append("0")
            }
            stringBuffer.append(temp)
        }
        return stringBuffer.toString()
    }

    String formatStr(String str) {
        Pattern p = Pattern.compile("\\s*|\t|\r|\n");
        if (str != null && str.length() > 0) {
            Matcher m = p.matcher(str);
            return m.replaceAll("")
        }
        return str;
    }

    def encodeId(cid) {
        def res = [:]
        try {
            log.info("customerEncodeId customerServiceUrl: ${customerServiceUrl}, cid:${cid}, tid:${tenantId}")
            res = HttpClient.getForObject("$customerServiceUrl/customerservice/encodeId?x_tenant_id=${tenantId}&id=${cid}")
            log.info("customerfindByListId res: ${res}")
        } catch (Exception e) {
            log.error("customerEncodeId error:${cid}", e)
        }
        return res
    }

    def batchEncodeId(ids) {
        def res = [:]
        def event = [ids: ids]
        try {
            log.info("batchEncodeId customerServiceUrl: ${customerServiceUrl}, ids:${ids}, tid:${tenantId}")
            def url = "${customerServiceUrl}/customerservice/batch/encodeId?x_tenant_id=${tenantId}"
            res = HttpClient.postForObject(url, event)
            log.info("customerfindByListId res: ${res}")
        } catch (Exception e) {
            log.error("batchEncodeId error:${ids}", e)
        }
        return res
    }

    //查询客户营销信息
    def findCampaignInfo(contentId) {
        def url = "${cmsServerUrl}/marketingCampaignNew/content?contentType=appPush&controller=marketingCampaignNew&action=listContent&contentId=${contentId}"
        log.info("findCampaignInfo request url:${url}")
        def res = com.convertlab.rest.HttpClient.getForObject(url)
        log.info("findCampaignInfo res :${res}")
        return res
    }
}
