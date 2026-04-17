package popup

import com.carrotsearch.sizeof.RamUsageEstimator
import com.convertlab.redis.LettuceRedisClient
import com.fasterxml.jackson.databind.ObjectMapper
import com.google.common.cache.CacheBuilder
import com.google.common.cache.CacheLoader
import com.google.common.cache.LoadingCache
import common.DateTimeUtils
import common.DateUtil
import common.HttpClientUtil
import grails.converters.JSON
import grails.gorm.transactions.Transactional
import grails.plugin.json.builder.JsonOutput
import groovy.json.JsonSlurper
import org.apache.commons.codec.binary.Base64
import org.apache.commons.lang.StringUtils
import org.springframework.beans.factory.annotation.Value
import org.springframework.http.HttpEntity
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpMethod
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory
import org.springframework.web.client.RestTemplate
import redis.clients.jedis.Jedis

import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec
import java.security.InvalidKeyException
import java.security.NoSuchAlgorithmException
import java.text.MessageFormat
import java.util.concurrent.TimeUnit
import java.util.regex.Matcher
import java.util.regex.Pattern

import static java.util.Calendar.DATE
import static java.util.Calendar.HOUR_OF_DAY

@Transactional
class ExtPopupFlowSendService {

    @Value('${bmw.flow.url}')
    String url
    @Value('${bmw.flow.appId}')
    String appId
    @Value('${bmw.flow.appSecretKey}')
    String appSecretKey

    def commonService

    def tenantHelper

    def serviceMethod() {}

    LoadingCache<String, Object> resourceDraftCache = CacheBuilder.newBuilder().maximumSize(500).expireAfterWrite(10, TimeUnit.MINUTES).build(
            new CacheLoader<String, Object>() {
                @Override
                ExtpopupResourceDraft load(String key) throws Exception {
                    return loadResourceDraft(key, "resource");
                }
            }
    )
    LoadingCache<String, Object> modalDraftCache = CacheBuilder.newBuilder().maximumSize(500).expireAfterWrite(10, TimeUnit.MINUTES).build(
            new CacheLoader<String, Object>() {
                @Override
                ExtpopupModelDraft load(String key) throws Exception {
                    return loadResourceDraft(key, "modal");
                }
            }
    )
    LoadingCache<String, Object> channelDraftCache = CacheBuilder.newBuilder().maximumSize(500).expireAfterWrite(10, TimeUnit.MINUTES).build(
            new CacheLoader<String, Object>() {
                @Override
                ExtpopupChannel load(String key) throws Exception {
                    return loadResourceDraft(key, "channel");
                }
            }
    )

    def loadResourceDraft(String key, String type) {
        def items = key.tokenize('@')
        if (type == "modal") {
            return getModalDraftById(items[0], items[1]) ?: [:]
        } else if (type == "channel") {
            return getChannelDraftById(items[0], items[1]) ?: [:]
        }else {
            return getResourceDraftById(items[0], items[1]) ?: [:]
        }
    }

    def getResourceDraftById(tenantId, id) {
        log.info("loadResourceDraft tenantId: ${tenantId}, id: ${id}")
        ExtpopupResourceDraft rd = null
        if (!tenantId || !id) return rd
        tenantHelper.doWithTenantId(tenantId as Integer) {
            try {
                rd = ExtpopupResourceDraft.findById(id as Long)
            } catch (Exception e) {
                log.error("failed to get resourceDraft, tenantId: ${tenantId}, id: ${id}", e)
            }
        }
        return rd
    }

    def getModalDraftById(tenantId, id) {
        log.info("loadModalDraft tenantId: ${tenantId}, id: ${id}")
        ExtpopupModelDraft rd = null
        if (!tenantId || !id) return rd
        tenantHelper.doWithTenantId(tenantId as Integer) {
            try {
                rd = ExtpopupModelDraft.findById(id as Long)
            } catch (Exception e) {
                log.error("failed to get modalDraft, tenantId: ${tenantId}, id: ${id}", e)
            }
        }
        return rd
    }

    def getChannelDraftById(tenantId, id) {
        log.info("loadChannelDraft tenantId: ${tenantId}, id: ${id}")
        ExtpopupChannel rd = null
        if (!tenantId || !id) return rd
        tenantHelper.doWithTenantId(tenantId as Integer) {
            try {
                rd = ExtpopupChannel.findById(id as Long)
            } catch (Exception e) {
                log.error("failed to get channelDraft, tenantId: ${tenantId}, id: ${id}", e)
            }
        }
        return rd
    }

    ExtpopupResourceDraft getResourceFromCache(tenantId, id) {
        log.info("getFromCache rd before: ${tenantId} ,id ${id}");
        def rd = resourceDraftCache.get(resourceDraftCacheKey(tenantId, id))
        log.info("getFromCache rd : ${rd as JSON},tenantId:${tenantId},id:${id}")
        rd instanceof ExtpopupResourceDraft ? rd : null
    }

    ExtpopupModelDraft getModalFromCache(tenantId, id) {
        log.info("getFromCache modal before: ${tenantId} ,id ${id}");
        def rd = modalDraftCache.get(modalDraftCacheKey(tenantId, id))
        log.info("getFromCache modal : ${rd as JSON},tenantId:${tenantId},id:${id}")
        rd instanceof ExtpopupModelDraft ? rd : null
    }

    ExtpopupChannel getChannelFromCache(tenantId, id) {
        log.info("getFromCache channel before: ${tenantId} ,id ${id}");
        def rd = channelDraftCache.get(channelDraftCacheKey(tenantId, id))
        log.info("getFromCache channel : ${rd as JSON},tenantId:${tenantId},id:${id}")
        rd instanceof ExtpopupChannel ? rd : null
    }

    static resourceDraftCacheKey(tenantId, id) {
        "${tenantId}@${id}@modal@resource".toString()
    }

    static modalDraftCacheKey(tenantId, id) {
        "${tenantId}@${id}@modal@modal".toString()
    }

    static channelDraftCacheKey(tenantId, id) {
        "${tenantId}@${id}@modal@channel".toString()
    }

    /**
     * send by messages
     * @param data
     */
    def send(messages) {
        def httpVerb = "post"
        def contentType = "application/json"
        def version = "v1"
        def currentDate = new Date().format("yyyyMMdd'T'HH:mm:ss.SSS'Z'")
        def sign = this.getStringToSign(httpVerb, contentType, currentDate, version, appSecretKey)
        def token = this.doSignatureBase64(sign, appSecretKey)
        //=================header=================

        Map header = new HashMap();
        header.put("Content-Type", contentType)
        header.put("x-bmw-date", currentDate)
        header.put("x-bmw-signature-version", "v1")
        header.put("Authorization", "bmw:${appId}:${token}")

        //=================body=================

        def bodyList = [];
        def customerEvents = [];
        messages.each { it ->
            log.info("messages value:${it as JSON}")
            def msg = it.getValue()
            def tenantId = msg.tenantId
            def flowId = msg.flowId
            def customerId_ = msg.customerId
            def resourceId = msg.resourceId
            def cId = msg.channelId
            def modelId = msg.modellId
            def validTime_ = msg.validTime
            def campaignId = msg.campaign
            def resourceExtra = JsonOutput.toJson(msg.resourceExtra)
            def resourceExt = new ObjectMapper().readValue(resourceExtra, Map.class)
            def resourceDraft = this.getResourceFromCache(tenantId, resourceId)
            def platform = resourceDraft.platform
            def agentType = ""
            if (platform == "1") {
                agentType = "IOS"
            } else if (platform == "2") {
                agentType = "ANDROID"
            } else if (platform == "3") {
                agentType = "IOS&ANDROID"
            }
            def modalDraft = this.getModalFromCache(tenantId, modelId)
            def channelDraft = this.getChannelFromCache(tenantId, cId)
            def buildInfo = buildBody(bodyList, resourceDraft, resourceExt, cId, validTime_, customerId_,msg.currentTime, campaignId);
            if (buildInfo && buildInfo.containsKey("endExcute")) {
                log.info("messages endExcute: ${buildInfo as JSON}")
                return
            }
            if (buildInfo && !buildInfo.isEmpty()) {
                log.info("messages buildinfo: ${buildInfo as JSON}")
            }
            def appVersionReqStr = buildInfo?.appVersionRequired
            def appVersionStr = buildInfo?.appVersion
            def sourceStartTime = DateTimeUtils.addHours(resourceDraft.startTime, 8).format(DateTimeUtils.formatStrings[5])
            def sourceEndTime = DateTimeUtils.addHours(resourceDraft.endTime, 8).format(DateTimeUtils.formatStrings[5])
            def modelValidDate = sourceStartTime + "-" + sourceEndTime

            def eventMap = [customerId         : customerId_, date: currentDate, c_model: modalDraft.name,
                            c_model_id         : modelId, c_channel_name: channelDraft.name, c_channel_id: cId,
                            c_resource_bit_name: resourceDraft.popupName, c_resource_bit_id: resourceId,
                            campaign         : campaignId, c_model_valid_date: modelValidDate, c_user_valid_date: validTime_,
                            c_agent_type       : agentType, c_show_crowd: "", c_agent_version_required: appVersionReqStr, c_agent_version: appVersionStr, c_batch_id: flowId
            ]
            customerEvents.add(eventMap)
        }
        if (bodyList.size() < 1) {
            log.info("body list is empty: ${messages as JSON}")
            return
        }
        //调用批量添加事件api
        def batchEventMap = [events: customerEvents, commonProps: [event: "c_in_app_message"]]
        def eventResult = commonService.bulkAddCustomerEvents(batchEventMap)
        log.info("flow send add send events:${batchEventMap as JSON} addToBsiEventResult:${eventResult as JSON}")
        log.info("flow send header:${header as JSON} ,sign:${sign}, appid${appId} ,appSecretKey${appSecretKey}")
        //=================request=================
        def res = resp_post_list("${url}/mypg-ciamms/api/v2/message/create-custom-message-batch", bodyList, header)
        log.info("flow send res: ${res}")
        def resMap = new ObjectMapper().readValue(res, Map.class)
        customerEvents.each { it ->
            if (resMap.code && resMap.code == 20000 && resMap.data) {
                it.c_result_code = "操作成功"
            } else {
                it.c_result_code = "操作失败"
            }

            if (resMap.description && resMap.description == "ok" && resMap.data) {
                it.c_result_message = "操作成功"
            } else {
                it.c_result_message = "操作失败"
            }
        }
        def batchEventResultMap = [events: customerEvents, commonProps: [event: "c_in_app_message_result"]]
        def eventSendResult = commonService.bulkAddCustomerEvents(batchEventResultMap)
        log.info("flow send add result events:${batchEventResultMap as JSON} addToBsiEventResult:${eventSendResult as JSON}")

        return resMap
    }

    def getStringToSign(String httpVerb, String contentType, String date, String version, String secretKey) {
//        StringToSign = postapplication/json20210719T05:40:01.755Zv132
        StringBuffer sb = new StringBuffer();
        sb.append(httpVerb);
        sb.append(contentType);
        sb.append(date);
        sb.append(version);
        sb.append(secretKey.length());
        return sb.toString();
    }


    def doSignatureBase64(String message, String secret) throws Exception {
        final String algorithm = "HmacSHA256";
        Mac hmacSha256;
        String digestBase64 = null;
        try {
            hmacSha256 = javax.crypto.Mac.getInstance(algorithm);
            byte[] keyBytes = secret.getBytes("UTF-8");
            byte[] messageBytes = message.getBytes("UTF-8");
            hmacSha256.init(new SecretKeySpec(keyBytes, 0, keyBytes.length, algorithm));
            byte[] digestBytes = hmacSha256.doFinal(messageBytes);
            digestBase64 = new String(Base64.encodeBase64(digestBytes), "UTF-8");
        } catch (Exception e) {
            log.error("签名错误", e)
        }
        return digestBase64;
    }

    def buildBody(payloadList, resourceDraft, resourceExtra, channelId, validTime, customerId, startTime, campaignId) {
        log.info("buildBody begin erd: ${resourceDraft as JSON} , customer:${customerId}")
        def buildRes = [:];
        def addHours = 0;

        if (!validTime) {
            log.info("validTime missing ${customerId}")
        }
        if(validTime.contains("w")){
            addHours = Integer.parseInt(validTime.substring(0, validTime.length() - 1)) * 7 * 24
        }else if (validTime.contains("d")){
            addHours = Integer.parseInt(validTime.substring(0, validTime.length() - 1)) * 24
        }else if (validTime.contains("h")) {
            addHours = Integer.parseInt(validTime.substring(0, validTime.length() - 1))
        }
        def sourceStartTime = resourceDraft.startTime
        def sourceEndTime = resourceDraft.endTime
        def currentStartTime = DateTimeUtils.parse(DateTimeUtils.formatStrings[5],startTime)

        //如果当次开始时间晚于资源栏位的结束时间，则丢弃本条推送
        if (currentStartTime > sourceEndTime) {
            log.info("currentStartTime gt sourceEndTime:${customerId}")
            buildRes.endExcute = true
            return buildRes
        }
        //客户进入时间如果在 弹框开始时间之前 以弹窗开始时间为 startTime(谁靠后已谁为开始时间)
        if (currentStartTime < sourceStartTime) {
            currentStartTime = sourceStartTime
        }
        //结束时间为startTime+有效期
        def currentEndTime = DateTimeUtils.addHours(currentStartTime, addHours)

        //startTime+有效期还需要和弹窗结束时间比较，哪个在前，用哪个作为结束时间。 或者有效期没填为空
        if (sourceEndTime < currentEndTime || addHours == 0) {
            currentEndTime = sourceEndTime
        }

        //  如果结束时间早于资源栏位的开始时间，则丢弃本条推送
        if (currentEndTime < sourceStartTime) {
            log.info("currentEndTime lt sourceStartTime:${customerId}")
            buildRes.endExcute = true
            return buildRes
        }

        def payload = [:]
        def actions = new ObjectMapper().readValue(resourceDraft.actions, List.class)

        def userUsidAndGcid = commonService.bulkGetByCustomerId(customerId);
        //如果获取客户身份为空 丢弃本次操作
        if (userUsidAndGcid.isEmpty() || !userUsidAndGcid.containsKey("gcid")) {
            log.info("customer identity is empty:${customerId}")
            buildRes.endExcute = true
            return buildRes
        }
        //获取userList
        def userList = []
        userList.add(userUsidAndGcid)
        payload.userList = userList
        //sourceId
        def sourceId = java.util.UUID.randomUUID().toString()
        payload.sourceId = sourceId
        //message
        def reqMessage = [:];
        reqMessage.title = resourceDraft.bannerFileTitle
        reqMessage.content = resourceDraft.content
        reqMessage.actionLayout = resourceDraft.actionLayout ? resourceDraft.actionLayout : "vertical"
        //秒针加参
        def actionsReturn = sendHandPlusRef(actions, resourceDraft, resourceExtra, campaignId);

        log.info("buildBody actionsReturn : ${actionsReturn as JSON}")
        reqMessage.actions = JsonOutput.toJson(actionsReturn)
        reqMessage.media = resourceDraft.fileUrl ? resourceDraft.fileUrl : null
        reqMessage.mediaType = resourceDraft.fileUrl ? "image" : null
        reqMessage.srcMessageId = sourceId

        def configInfo = getConfigInfo(resourceDraft, channelId)
        log.info("buildBody configInfo : ${configInfo as JSON}")
        reqMessage.serviceTypeId = configInfo?.serviceTypeId
        reqMessage.aspectRatio = resourceDraft.imageScale ? resourceDraft.imageScale as Double : 0
        reqMessage.layout = resourceDraft.layout ? resourceDraft.layout : "alertDialog"
        reqMessage.prirotiy = resourceDraft.prirotiy ? resourceDraft.prirotiy : 1
        reqMessage.popupTime = resourceDraft.popupTime ? resourceDraft.popupTime : 3
        reqMessage.brand = resourceDraft.brand as Integer
        reqMessage.platform = resourceDraft.platform as Integer
        reqMessage.language = resourceDraft.language
        reqMessage.version = configInfo?.version
        def finalStartTimeStr = currentStartTime.format(DateTimeUtils.formatStrings[3])
        def finalEndTimeStr = currentEndTime.format(DateTimeUtils.formatStrings[3])
        reqMessage.startTime = finalStartTimeStr
        reqMessage.endTime = finalEndTimeStr
        reqMessage.userOriented = true
        payload.message = reqMessage

        //sourceAppId
        payload.sourceAppId = "UOW"
        log.info("buildBody payload : ${payload as JSON}")
        payloadList.add(payload)

        buildRes.appVersion = configInfo.appVersion ?: ""
        buildRes.appVersionRequired = configInfo.appVersionRequired ?: ""
        return buildRes;
    }

    def sendHandPlusRef(actions, erd, extra, campaignId) {
        def actionsReturn = []
        actions.each { field ->
            if ((field.type == "applink" || field.type == "weblink") && field.action != null) {
                //加campaignId
                if (StringUtils.isNotBlank(campaignId) && StringUtils.isNotEmpty(campaignId) && !field.action.contains("cl_cp")) {
                    if (field.action.contains("?")) {
                        field.action += "&cl_cp=" + campaignId
                    } else {
                        field.action += "?cl_cp=" + campaignId
                    }
                }
                //加channelId
                if (erd.mzCm != null && !field.action.contains("mz_cm")) {
                    if (field.action.contains("?")) {
                        field.action += "&mz_cm=" + erd.mzCm
                    } else {
                        field.action += "?mz_cm=" + erd.mzCm
                    }
                }
                //加素材id
                if (StringUtils.isNotBlank(erd.clSource2) && StringUtils.isNotEmpty(erd.clSource2) && !field.action.contains("cl_source2")) {
                    if (field.action.contains("?")) {
                        field.action += "&cl_source2=" + erd.clSource2
                    } else {
                        field.action += "?cl_source2=" + erd.clSource2
                    }
                }

                //加deepLink_参数
                if (extra && !extra.isEmpty()) {
                    extra.each { it ->
                        if (it.key && it.key.startsWith("deeplink_")) {
                            def value = it.value
                            String key = it.key.substring(9)
                            if (field.action.contains("?")) {
                                field.action += "&${key}=" + value
                            } else {
                                field.action += "?${key}=" + value
                            }
                        }
                    }
                }
            }
            actionsReturn.add(field)
        }
        return actionsReturn
    }

    def getConfigInfo(erd, channelid) {
        def returnConfig = [:]
        def tenantId = erd.tenantId
        //附加信息解析
        def customProperty = new ObjectMapper().readValue(erd.customProperty, Map.class)
        //附加信息中选择的版本范围符号，如:>=、=、<
        def versionScrope
        //附加信息中选择的版本值，如:1.6.0
        String applicationVersion
        def serviceType
        Set<String> list1 = customProperty.keySet()
        def list = ExtpopupConfig.findAllByTenantIdAndChannelId(tenantId as Long, channelid)
        list.each { extcf ->
            def aa = new JsonSlurper().parseText(extcf.value)
            list1.each { it2 ->
                aa.each { it ->
                    if (it2 as Long == it.id) {
                        def version = it.label
                        if ("AppVersion".equals(version)) {
                            applicationVersion = customProperty."${it2}"
                            returnConfig.appVersion = applicationVersion;
                        }
                        if ("AppVersionRequired".equals(version)) {
                            versionScrope = customProperty."${it2}"
                            returnConfig.appVersionRequired = versionScrope;
                        }
                        if ("ServiceTypeId".equals(version)) {
                            serviceType = customProperty."${it2}" ? customProperty."${it2}" as int : null
                        }
                    }
                }
            }
        }
        def version
        if (!versionScrope) {
            log.info("getConfigInfo versionScrope : ${versionScrope}")
            return returnConfig
        }
        if (">=".equals(versionScrope)) {
            version = applicationVersion
        } else if ("=".equals(versionScrope)) {
            version = applicationVersion + "~" + applicationVersion
        } else if ("<=".equals(versionScrope)) {
            version = "0.0.1" + "~" + versionScrope
        } else if ("<".equals(versionScrope)) {
            Pattern p = Pattern.compile("\\d");
            Matcher m = p.matcher(applicationVersion); // 获取 matcher 对象
            def b = ""
            while (m.find()) {
                b += applicationVersion.charAt(m.start())
            }
            log.info("===>sendPopupDataPublish b: ${b}")
            def aa = Integer.parseInt(b) - 1 as String
            def g = aa.toCharArray()
            version = "0.0.1" + "~" + g.join(".")
        }
        returnConfig.version = version
        //查询或生成消息的类型servicetype（GET||POST  {{Url}}/api/v1/servicetype）该接口中的ID 作为serviceId
        def subscriber
        if (serviceType == 1) {
            subscriber = 1
        } else {
//            def subscribers = new JsonSlurper().parseText(erd.subscribers)
//            if (subscribers.size() == 1) {
//                if ("7".equals(subscribers[0])) {
//                    subscriber = 7
//                } else if ("6".equals(subscribers[0])) {
//                    subscriber = 6
//                }
//            } else if (subscribers.size() == 2) {
//                subscriber = 4
//            }
            subscriber = 6
        }
        returnConfig.serviceTypeId = subscriber
        return returnConfig
    }

    def resp_post(String url, String reqStr, Map header) {
//        MediaType type = MediaType.parseMediaType("application/json");
        log.info("resp_post reqStr :${reqStr}")
        RestTemplate restTemplate = new RestTemplate();
//        restTemplate.setRequestFactory(new HttpComponentsClientHttpRequestFactory());
        HttpHeaders headers = new HttpHeaders();
//        headers.setContentType(type);
        if (header == null) {
            return null;
        }
        header.each {
            headers.add(it.key, it.value);
        }

        HttpEntity<String> requestEntity = new HttpEntity<>(reqStr, headers);
        log.info("resp_post reqeust url : ${url} ,request entity:${requestEntity as JSON}, headers: ${headers as JSON}")
        ResponseEntity<String> resEntity = restTemplate.exchange(url.toString(), HttpMethod.POST, requestEntity, String.class);
        return resEntity.getBody();
    }

    def resp_post_list(String url, List req, Map header) {
//        MediaType type = MediaType.parseMediaType("application/json");
        RestTemplate restTemplate = new RestTemplate();
//        restTemplate.setRequestFactory(new HttpComponentsClientHttpRequestFactory());
        HttpHeaders headers = new HttpHeaders();
//        headers.setContentType(type);
        if (header == null) {
            return null;
        }
        header.each {
            headers.add(it.key, it.value);
        }

        HttpEntity<List> requestEntity = new HttpEntity<>(req, headers);
        log.info("resp_post reqeust url list: ${url} ,size:${req.size()} ,request entity:${requestEntity as JSON}, headers: ${headers as JSON}")
        ResponseEntity<String> resEntity = restTemplate.exchange(url.toString(), HttpMethod.POST, requestEntity, String.class);
        return resEntity.getBody();
    }

    static void main(String[] args) {
        println "start"
        def aa = "{\"key\":\"d2903475-79c6-4b1b-b8fc-1a5dbe8c4ed8\",\"value\":{\"resourceId\":558,\"upstream\":\"uow-modal\",\"modellId\":55,\"resourceExtra\":{},\"requestId\":\"b7e4e539fb2447989b34ecca24ad973c\",\"tenantId\":2,\"customerId\":\"1160077398306404352\",\"resourceModel\":{\"bannerFileTitle\":null,\"actionLayout\":\"\",\"fileUrl\":\"https://uowint-host.lingyue-digital.com/image/151e56c6cfa14952a3e78f785c972075\",\"startTime\":\"2022-05-31T16:00:00Z\",\"id\":558,\"endTime\":\"2022-06-09T03:59:59Z\",\"actions\":[{\"action\":\"bmw://connected/socialCn/community-cn/article-detail?articleId=1982532&detailType=article&style=full_push_with_title&isCustomRoute=true&minimumVersion=1.3.0\",\"title\":\"OK\",\"type\":\"applink\"}],\"content\":null,\"status\":\"P\"},\"campaign\":null,\"validTime\":\"\",\"flowId\":\"1508\",\"channelId\":7}}"
        def resourceExt = new ObjectMapper().readValue(aa, Map.class)
        println "single size:" + RamUsageEstimator.humanReadableUnits(RamUsageEstimator.sizeOf(resourceExt))
        println "total size:" + RamUsageEstimator.humanReadableUnits(RamUsageEstimator.sizeOf(resourceExt) * 8)
        println "end"
    }
}
