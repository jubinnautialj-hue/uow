package common

import com.gexin.fastjson.JSONObject
import com.gexin.fastjson.serializer.SerializerFeature
import grails.converters.JSON
import groovy.json.JsonSlurper
import groovy.util.logging.Slf4j
import model.PlatformInfo
import org.joda.time.DateTime
import org.joda.time.format.DateTimeFormat
import sun.misc.BASE64Encoder

import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec
import java.text.DateFormat
import java.text.SimpleDateFormat

@Slf4j
class ApiKeyUtils {

     static String getApiKey(String timestamp, PlatformInfo platformInfo) {
         def paraMap = [:]
         String plainText=platformInfo.plainText//明文秘钥
         int platform_length= platformInfo.platform.length()
         int plainText_length=plainText.length()
         long timestamp_longdate=getISO8601DtStrDateLong(timestamp);//ISO8601日期的时间Long值

         paraMap.data=(platform_length+plainText_length+timestamp_longdate).toString()
         paraMap.platform=platformInfo.platform
         paraMap.secret=platformInfo.ciphertextBlob
         paraMap.timestamp=timestamp
         String message= paraMap as JSON
         log.info("ApiKeyMessage: ${message}")
         String apiKey=sha256_HMAC_Bytes_ToBase64_Str(message,plainText);
         return apiKey;
    }
     static String getTXSign(String jsonStr, String timestamp, PlatformInfo platformInfo) {
         def jsonSlurper = new JsonSlurper()
         def jsonObject = jsonSlurper.parseText(jsonStr)
        jsonObject.remove("signInfo");
        String dataJson= jsonObject as JSON;
        int dataLength=dataJson.length();
         def paraMap = [:]
         paraMap.platform=platformInfo.platform
         paraMap.secret=platformInfo.ciphertextBlob
         paraMap.timestamp=timestamp
         String plainText=platformInfo.plainText//明文秘钥
         int platform_length= platformInfo.platform.length()
        int plainText_length =plainText.length();
        long timestamp_longdate_length =getISO8601DtStrDateLong(timestamp);
         paraMap.data=(platform_length+plainText_length+timestamp_longdate_length+ dataLength).toString()
        String message=paraMap as JSON
        String signInfo=sha256_HMAC_Bytes_ToBase64_Str(message,plainText);
        return signInfo;
    }
    /**
     * 获取时间long值
     * @param ISO8601DtStr
     * @return
     */
    static long getISO8601DtStrDateLong(String ISO8601DtStr){
        String dateStr=DateTime.parse(ISO8601DtStr, DateTimeFormat.forPattern("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'")).plusHours(-8).toString()
        long timestamp =0;
        SimpleDateFormat df = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'");
        Date date=null;
        try{
            date=df.parse(dateStr);
        }catch (Exception e){
            e.printStackTrace();
        }
        return date.getTime();
    }

    /**
     * sha256_HMAC加密,返回base64字符串
     * @param message 消息
     * @param secret  秘钥
     * @return 加密后字符串
     */
    static String sha256_HMAC_Bytes_ToBase64_Str(String message, String secret) {
        String signStr = "";
        try {
            byte[] bytes = sha256_HMAC_Bytes(message,secret);
            BASE64Encoder encoder = new BASE64Encoder();
            signStr=encoder.encode(bytes);
            //return bytes;
        } catch (Exception e) {
            log.error("HmacSHA256BASE64Error: ${e.getMessage()}")
        }
        return signStr;
    }

    /**
     * sha256_HMAC加密
     * @param message 消息
     * @param secret  秘钥
     * @return 加密后字符串
     */
     static byte[] sha256_HMAC_Bytes(String message, String secret) {
        byte[] bytes = null;
        try {
            Mac sha256_HMAC = Mac.getInstance("HmacSHA256");
            SecretKeySpec secret_key = new SecretKeySpec(secret.getBytes(), "HmacSHA256");
            sha256_HMAC.init(secret_key);
            bytes = sha256_HMAC.doFinal(message.getBytes("UTF-8"));
            return bytes;
        } catch (Exception e) {
            log.error("HmacSHA256Error: ${e.getMessage()}")
        }
        return bytes;
    }
}
