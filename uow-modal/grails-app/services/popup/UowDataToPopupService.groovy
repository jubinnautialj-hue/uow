package popup

import common.HttpClientUtil
import grails.converters.JSON
import grails.gorm.transactions.Transactional
import groovy.json.JsonSlurper
import org.apache.commons.codec.binary.Base64
import org.springframework.beans.factory.annotation.Value
import org.springframework.http.HttpEntity
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpMethod
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.web.client.RestTemplate

import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

@Transactional
class UowDataToPopupService {

    @Value('${bmw.flow.url}')
    String url
    @Value('${bmw.flow.appId}')
    String appId
    @Value('${bmw.flow.appSecretKey}')
    String appSecretKey

    def commonService
    def serviceMethod() {}

    /**
     * servicetype
     * @param data
     */
    def servicetype(params){
        def token = commonService.getBmw()
        def value = "Bearer "+token
        def res1 = HttpClientUtil.doPost("${url}/mypg-ciamms/api/v1/servicetype",(params  as JSON) as String,"gbk",[Authorization:value])
        def re = new JsonSlurper().parseText(res1)
        log.info("servicetype re: ${re as JSON}")
        return re
    }

    /**
     * 推送标题、内容、按钮数据信息
     * @param data
     */
    def messagetemplate(params){

        def data = (params  as JSON) as String

        def reqUrl = "${url}/mypg-ciamms/api/v1/messagetemplate"
        log.info("messagetemplate res url: ${reqUrl},payload:${data}")
        def res1 = HttpClientUtil.doPostV2(reqUrl,data,appId,appSecretKey)
        log.info("messagetemplate rep: ${res1}")
        def re = new JsonSlurper().parseText(res1)
        return re
    }

    /**
     * 推送弹窗配置
     * @param data
     */
    def message(params){

        def data = (params  as JSON) as String

        def reqUrl = "${url}/mypg-ciamms/api/v2/message"
        log.info("message res url: ${reqUrl} ,payload:${data}")
        def res1 = HttpClientUtil.doPostV2(reqUrl,data,appId,appSecretKey)
        log.info("message rep: ${res1}")
        def re = new JsonSlurper().parseText(res1)

        return re
    }

    /**
     * 推送usid
     * @param data
     */
    def usidmapping(id,params){

        def data = (params  as JSON) as String

        def requestUrl = "${url}/mypg-ciamms/api/v1/message/${id}/usidmapping"

        log.info("usidmapping requst: ${requestUrl},size:${params?.size()}, data:${data}")
        def res1 = HttpClientUtil.putForObjectV2(requestUrl,data,appId,appSecretKey)
        if (res1 == null || res1.isEmpty()) {
            log.warn("usidmapping, res1 is null , data:${data}")
            return [:]
        }
        log.info("usidmapping re: ${res1}")
        def re = new JsonSlurper().parseText(res1)

        return re
    }

    /**
     * 推送gcid
     * @param data
     */
    def gcidmapping(id,params){

        def data = (params  as JSON) as String

        def requestUrl = "${url}/mypg-ciamms/api/v2/message/gcid/${id}/white/userlist"

        log.info("gcidmapping requst: ${requestUrl},size:${params?.size()}, data:${data}")
        def res1 = HttpClientUtil.putForObjectV2(requestUrl,data,appId,appSecretKey)
        if (res1 == null || res1.isEmpty()) {
            log.warn("gcidmapping, res1 is null, data:${data}")
            return [:]
        }
        log.info("gcidmapping re: ${res1}")
        def re = new JsonSlurper().parseText(res1)
        return re
    }
    /**
     * 弹窗发布
     * @param data
     */
    def publish(id,params){

        def data = (params  as JSON) as String

        def reqUrl = "${url}/mypg-ciamms/api/v1/message/${id}/publish"

        log.info("publish res url: ${reqUrl} ,payload:${data}")
        def res1 = HttpClientUtil.putForObjectV2(reqUrl,data,appId,appSecretKey)
        log.info("publish rep: ${res1}")
        def re = new JsonSlurper().parseText(res1)
        return re
    }

    /**
     * 取消已发布的消息
     * @param msgId
     * @param params
     */
    def disable(msgId,params){

        def data = (params  as JSON) as String

        def reqUrl = "${url}/mypg-ciamms/api/v1/message/${msgId}/disable"

        log.info("disable res url: ${reqUrl} ,payload:${data}")
        def res1 = HttpClientUtil.putForObjectV2(reqUrl,data,appId,appSecretKey)
        log.info("disable rep: ${res1}")
        def re = new JsonSlurper().parseText(res1)
        return re
    }


    def doPostV2(url,data){
        def httpVerb = "post"
        def contentType = "application/json"
        def version = "v1"
        def currentDate = new Date().format("yyyyMMdd'T'HH:mm:ss.SSS'Z'")
        def sign = this.getStringToSign(httpVerb, contentType, currentDate, version, appSecretKey)
        def token = this.doSignatureBase64(sign, appSecretKey)

        MediaType type = MediaType.parseMediaType("application/json");
        RestTemplate restTemplate = new RestTemplate();
//        restTemplate.setRequestFactory(new HttpComponentsClientHttpRequestFactory());
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(type);
        headers.add("x-bmw-date", currentDate)
        headers.add("x-bmw-signature-version", "v1")
        headers.add("Authorization", "bmw:${appId}:${token}")
        HttpEntity<String> requestEntity = new HttpEntity<>(data, headers);
        log.info("doPostV2 reqeust url: ${url} ,request entity:${requestEntity as JSON}")
        ResponseEntity<String> resEntity = restTemplate.exchange(url.toString(), HttpMethod.POST, requestEntity, String.class);
        def res = resEntity.getBody()
        log.info("doPostV2 send res: ${res}")
        return res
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
}
