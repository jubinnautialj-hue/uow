package app

import com.convertlab.cd.http.HttpClient
import com.google.common.cache.CacheBuilder
import com.google.common.cache.CacheLoader
import com.google.common.cache.LoadingCache
import grails.converters.JSON
import org.joda.time.DateTime
import template.ParamsHandler

import java.security.MessageDigest
import java.util.concurrent.TimeUnit

/**
 * Created by cc on 2020/5/28.
 */
class MiniProgramService {
    LoadingCache<String, String> tokenCache = CacheBuilder.newBuilder().maximumSize(500).expireAfterWrite(10, TimeUnit.MINUTES).build(
            new CacheLoader<String, String>() {
                @Override
                String load(String key) throws Exception {
                    loadToken(key)
                }
            }
    )

    def channelService

    def notification(AppNotificationChannel channel, AppNotificationTemplate template, String platform, String unionId, Map message) {
        def sendMessageUrl = channel?.parsedPluginMeta?.bmwwechat?.sendMessageUrl

        def payload = this.getPayload(channel, template, platform, unionId, message)
        def header = this.getHeader(channel)
        log.info("payload: ${payload}")
        log.info("header: ${header}")
        try {
            log.info("notification payload: ${payload as JSON}")
            def resp = HttpClient.postForObject("$sendMessageUrl", payload, header)
            log.info("notification resp: ${resp}")
            return resp;
        } catch (Exception e) {
            log.error("batch pub send event failed", e)
        }
    }

    Map getPayload(AppNotificationChannel channel, AppNotificationTemplate template, String platform, String unionId, Map message) {
        return composeNotificationTemplate(channel, template, unionId, message)
    }

    Map composeNotificationTemplate(AppNotificationChannel channel, AppNotificationTemplate template, String unionId, Map
            message) {
        def title = ParamsHandler.handleTemplate(template.title, message)
        def content = ParamsHandler.handleTemplate(template.content, message)

        def payload = [title: title, memo: content, path: template.path(), receiver: unionId, sender: 0, status: 0, type: 3, createdOn:
                new DateTime().plusHours(8).toString("yyyy-MM-dd HH:mm:ss")]

        return payload
    }

    Map getHeader(AppNotificationChannel channel) {
        return composeNotificationHeader(channel)
    }

    Map composeNotificationHeader(AppNotificationChannel channel) {
        def token = getTokenFromCache(channel.tenantId, channel.channelId)
        if (!token) return

        return [Authorization: "Bearer " + token]
    }

    String getMD5(String message) {
        String encodeStr = ""
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            md.update(message.getBytes());

            encodeStr = byte2Hex(md.digest())
        } catch (Exception e) {
            println "HmacMD5 Exception $e"
        }
        return encodeStr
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

    def getTokenFromCache(tenantId, channelId) {
        tokenCache.get(tokenCacheKey(tenantId, channelId))
    }

    private loadToken(String key) {
        def items = key.tokenize('@')
        getToken(channelService.getFromCache(items[0], items[1]))
    }

    private getToken(AppNotificationChannel channel) {
        def authorizeUrl = channel?.parsedPluginMeta?.bmwwechat?.authorizeUrl
        def userName = channel?.parsedPluginMeta?.bmwwechat?.appId
        def password = channel?.parsedPluginMeta?.bmwwechat?.secret
        def payload = [userName: userName, password: password]
        if (!authorizeUrl || !userName || !password) return
        try {

            def resp = HttpClient.postForObject("$authorizeUrl", payload)
            log.info("get bmwwechat api token resp: ${resp}")
            return resp?.data ?: ""
        } catch (Exception e) {
            log.error("error occurred while get bmwwechat api token request: $payload", e)
        }
        return ""
    }

    static tokenCacheKey(tenantId, channelId) {
        "${tenantId}@${channelId}@miniprogram".toString()
    }
}
