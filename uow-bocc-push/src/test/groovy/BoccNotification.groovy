import com.convertlab.cd.http.HttpClient
import org.joda.time.DateTime

import java.security.MessageDigest

class BoccNotification {
    static void main(String[] args) {
        try {
            def salt = "LYBoccAppLetter"
            def appId = "1119"
            def timestamp = new DateTime().millis
            def sign = getSHA256(salt + appId + timestamp)

            def payload = [
                    "categoryCode"       : "f4482de6fe1511eaa5bf0242ac110003",
                    "type"               : 0,
                    "receiveCopIds"      : ["97084a98ee194247b471f408b057685e"],
                    "receiveChannelCodes": ["BOCCApp"],
                    "content"            : "中奖啦，豪华大礼等你拿！",
                    "businessType"       : "POST",
                    "businessId"         : "100"]

            def headers = [timestamp: timestamp.toString(), tranSource: "LETTERSource", sign: sign, appId: appId]

            def resp = HttpClient.postForObject("https://mybmwclub-gateway-int.bmw-emall.cn/publicApi/common/v1/letter/sendNotification",
                    payload, headers)
            println "payload: $payload"
            println "headers: $headers"
            println "notification resp: $resp"
        } catch (Exception e) {
            println "HttpClientEnhancer $e"
        }
    }

    def static String getSHA256(String str) {
        MessageDigest messageDigest;
        String encodeStr = "";
        try {
            messageDigest = MessageDigest.getInstance("SHA-256");
            messageDigest.update(str.getBytes("UTF-8"));

            encodeStr = byte2Hex(messageDigest.digest());
        } catch (Exception e) {
            println "SHA256 Exception $e"
        }
        return encodeStr;
    }

    /**
     * 将byte转为16进制
     *
     * @param bytes
     * @return
     */
    def static String byte2Hex(byte[] bytes) {
        StringBuffer stringBuffer = new StringBuffer();
        String temp = null;
        for (int i = 0; i < bytes.length; i++) {
            temp = Integer.toHexString(bytes[i] & 0xFF);
            if (temp.length() == 1) {
                // 1得到一位的进行补0操作
                stringBuffer.append("0");
            }
            stringBuffer.append(temp);
        }
        return stringBuffer.toString();
    }
}
