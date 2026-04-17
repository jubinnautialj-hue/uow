package common

import com.convertlab.cd.http.HttpClient
import common.Constants
import grails.converters.JSON
import org.apache.http.HttpEntity
import org.apache.http.HttpResponse
import org.apache.http.client.methods.HttpPost
import org.apache.http.entity.StringEntity
import org.apache.http.impl.client.HttpClientBuilder
import org.joda.time.DateTime
import org.json.JSONObject
import org.springframework.beans.factory.annotation.Value

import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec
import java.nio.charset.StandardCharsets

class CdpApiService {

    @Value('${cdp.serviceUrl}')
    String cdpServiceUrl

    @Value('${uow.accessId}')
    String accessId

    @Value('${uow.accessKey}')
    String accessKey

    @Value('${uow.ssoUser}')
    String user

    //修改群组执行状态
    def updateSegmentExecuteStatus(event) {
        def url = "${cdpServiceUrl}/v2/segment/updateSegmentExecuteStatus"
        def res = HttpClient.postForObject(url, event, getHeader())
        return res
    }

    //删除指定群组
    def deleteSegment(event) {
        def url = "${cdpServiceUrl}/v2/segment/deleteSegment"
        def res = HttpClient.postForObject(url, event, getHeader())
        return res
    }

    //批次获取用户属性
    def getAttributeBatch(event) {
        def res
        try {
            def url = "${cdpServiceUrl}/v2/profile/getAttributeBatch"
            res = HttpClient.postForObject(url, event, getHeader())
        } catch (Exception e) {
            log.error("getAttributeBatch error: ${e.message}", e)
        }
        log.info("getAttributeBatch body: ${event as JSON}, res: ${res as JSON}")
        return res
    }

    //批量用户列表指定系统的id
    def getIdMappingBatch(event) {
        def res
        try {
            def url = "${cdpServiceUrl}/v2/identity/getIdMappingBatch"
            res = HttpClient.postForObject(url, event, getHeader())
        } catch (Exception e) {
            log.error("getIdMappingBatch error: ${e.message}", e)
        }
        log.info("getIdMappingBatch body: ${event as JSON}, res: ${res as JSON}")
        return res
    }

    /**
     * 获取文件流
     * @param segmentId
     * @return 文件流
     */
    def fileStream(def segmentId) {
        def ips
        def result
        def httpClient = HttpClientBuilder.create().build()
        try {
            def timestamp = new DateTime().millis
            def sign = hmacSHA256("accessId=${accessId}&userId=${user}&time=${timestamp}&accessKey=${accessKey}", accessKey)
            HttpPost httpPost = new HttpPost("${cdpServiceUrl}/v2/file/getFileBySegId")
            JSONObject requestObject = new JSONObject();
            requestObject.put("segmentId", segmentId)
            HttpEntity entity1 = new StringEntity(requestObject.toString());
            httpPost.addHeader("Content-Type", "application/json")
            httpPost.addHeader("accessId", accessId)
            httpPost.addHeader("userId", user)
            httpPost.addHeader("time", timestamp.toString())
            httpPost.addHeader("sign", sign)
            httpPost.setEntity(entity1);
            HttpResponse resp = httpClient.execute(httpPost);
            def entity = resp.entity
            if (resp.statusLine.statusCode == 200) {
                ips = entity.content
                result = ips.bytes
            }
        } catch (Exception e) {
            log.error("[fileStream] error", e)
        } finally {
            if (ips) {
                ips.close()
            }
            if (httpClient) {
                httpClient.close();
            }
        }
        return result
    }

    def getHeader() {
        def timestamp = new DateTime().millis
        def sign = hmacSHA256("accessId=${accessId}&userId=${user}&time=${timestamp}&accessKey=${accessKey}", accessKey)
        def header = [accessId: accessId, userId: user, time: timestamp.toString(), sign: sign]
        return header
    }

    String hmacSHA256(String data, String key) throws Exception {
        Mac sha256_HMAC = Mac.getInstance("HmacSHA256");
        SecretKeySpec secret_key = new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
        sha256_HMAC.init(secret_key);
        byte[] array = sha256_HMAC.doFinal(data.getBytes(StandardCharsets.UTF_8));
        StringBuilder sb = new StringBuilder();
        for (byte item : array) {
            sb.append(Integer.toHexString((item & 0xFF) | 0x100).substring(1, 3));
        }
        return sb.toString().toUpperCase();
    }
}
