package app

import com.convertlab.cd.http.HttpClient
import grails.converters.JSON
import org.joda.time.DateTime
import template.ParamsHandler

import java.security.MessageDigest

class BoccService {

    def sendNotification(AppNotificationChannel channel, AppNotificationTemplate template, String platform, String copid, Map message) {
        def url = channel?.parsedPluginMeta?.notification?.url
        def source = channel?.parsedPluginMeta?.notification?.source
        def salt = channel?.parsedPluginMeta?.notification?.salt
        log.info("notification config: $url $source $salt")
        def payload = this.getPayload(channel, template, platform, copid, message)
        def header = this.getHeader(channel, template, platform, copid, message)
        try {
            log.info("notification header: ${header as JSON}")
            log.info("notification payload: ${payload as JSON}")
            log.info("push template: ${template as JSON}")
            def resp = HttpClient.postForObject("$url/publicApi/common/v1/letter/sendNotification", payload, header)
            log.info("notification resp: ${resp}")
            return resp
        } catch (Exception e) {
            log.error(" send notification failed: ${message}", e)
        }
    }

    Map getPayload(AppNotificationChannel channel, AppNotificationTemplate template, String platform, String copid, Map message) {
        return composeNotificationTemplate(channel, template, copid, message)
    }

    Map composeNotificationTemplate(AppNotificationChannel channel, AppNotificationTemplate template, String copid, Map
            message) {
        def content = ParamsHandler.handleTemplate(template.content, message)

        def payload = [
                categoryCode       : template.notificationAccount(),
                type               : 0,
                receiveCopIds      : [copid],
                receiveChannelCodes: ["BOCCApp"],
                content            : content,
                businessType       : template.notificationMenu(),
                businessId         : template.businessId()
        ]

        return payload
    }


    Map getHeader(AppNotificationChannel channel, AppNotificationTemplate template, String platform, String copid, Map message) {
        return composeNotificationHeader(channel, template, copid, message)
    }

    Map composeNotificationHeader(AppNotificationChannel channel, AppNotificationTemplate template, String copid, Map
            message) {
        def source = channel?.parsedPluginMeta?.notification?.source
        def salt = channel?.parsedPluginMeta?.notification?.salt
        def timestamp = new DateTime().millis
        def sign = this.getSHA256(salt + copid + timestamp)

        def header = [timestamp: timestamp.toString(), tranSource: source, sign: sign, appId: copid]

        return header
    }

    String getSHA256(String str) {
        MessageDigest messageDigest
        String encodeStr = ""
        try {
            messageDigest = MessageDigest.getInstance("SHA-256")
            messageDigest.update(str.getBytes("UTF-8"))

            encodeStr = byte2Hex(messageDigest.digest())
        } catch (Exception e) {
            println "SHA256 Exception $e"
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
}
