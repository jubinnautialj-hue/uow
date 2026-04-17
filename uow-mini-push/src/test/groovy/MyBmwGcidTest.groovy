import com.alibaba.fastjson.JSONObject
import com.convertlab.cd.http.HttpClient
import groovy.json.JsonSlurper
import org.apache.commons.lang.StringEscapeUtils
import org.springframework.http.*
import org.springframework.web.client.RestClientException
import org.springframework.web.client.RestTemplate

import java.security.MessageDigest
import java.util.regex.Matcher
import java.util.regex.Pattern

class MyBmwGcidTest {
    private static Pattern STRING_PATTERN = Pattern.compile("\\s*|\t|\r|\n");

    static void main(String[] args) {
        INT()
//        INT_BATCH()
//        STG()
//        STG_BATCH()
//        PROD()
    }

    static def INT() {
        try {
//            def gcid = "6a31fbc1-6fd4-484c-b4e6-0efb39a8cd1e"//海珠
            def gcid = "133e594d-494c-4a5c-9e50-95c4e76d6d59"//许娜
            def usid = "8040581987d94c739ce6066dbbe39a47"//许娜

            def payload = [
//                    gcid        : gcid,
                    usid        : usid,
                    msgTitle    : "Winter tire activity",
                    msgDetail   : "Dear Miss Ma，please check the exclusive Joy coins.",
                    redirectUrl : "bmw://connected/vehicle/",
                    msgType     : "1",
                    msgTitleEn  : "",
                    msgDetailEn : "",
                    agentType   : 0,
                    agentVersion: "11"
            ]
            def header = [appkey: "uow", sign: getMD5(JSONObject.toJSON(payload).toString() + "561b3ed3b57349c2ebd3fe60d9613024")]
            println("header: $header")
            def resp = HttpClient.postForObject("https://mybmwapi-dev.bmw-emall.cn/partner/notificationcenter/api/v1/notification/send_uow_notification", payload, header)
            println("int resp$resp")
        } catch (Exception e) {
            println(e)
        }
    }

    static def INT_BATCH() {
        try {
            def gcid1 = "6a31fbc1-6fd4-484c-b4e6-0efb39a8cd1e"//海珠
            def gcid2 = "133e594d-494c-4a5c-9e50-95c4e76d6d59"//许娜

            def payload = [
                    [
                            "gcid"        : gcid1,
                            "msgTitle"    : "Winter tire activity",
                            "msgDetail"   : "Dear Miss Ma，please check the exclusive Joy coins.",
                            "msgTitleEn"  : "",
                            "msgDetailEn" : "",
                            "redirectUrl" : "bmw://connected/vehicle/",
                            "msgType"     : "1",
                            "agentType"   : 0,
                            "agentVersion": "11"],
                    [
                            "gcid"        : gcid2,
                            "msgTitle"    : "Winter tire activity",
                            "msgDetail"   : "Dear Miss Ma，please check the exclusive Joy coins.",
                            "msgTitleEn"  : "",
                            "msgDetailEn" : "",
                            "redirectUrl" : "bmw://connected/vehicle/",
                            "msgType"     : "1",
                            "agentType"   : 0,
                            "agentVersion": "11"]
            ]
//            def header = [appkey: "uow", sign: "b15e610e9f80e3aba2e8799830fe3a8a"]
            def header = [appkey: "uow", sign: getMD5(JSONObject.toJSON(payload).toString() + "561b3ed3b57349c2ebd3fe60d9613024")]
            println("header: $header")

            def resp

//            def http = new HTTPBuilder('https://mybmwapi-int.bmw-emall.cn/partner/notificationcenter/api/v1/notification/batch_send_uow_notification')
//            http.setHeaders(header)
//            def resp = http.request(Method.POST, ContentType.JSON) {
//                body = payload
//            }
//            println("resp: $resp")

//            resp = HttpClient.postForObject("https://mybmwapi-int.bmw-emall.cn/partner/notificationcenter/api/v1/notification/batch_send_uow_notification", payload, header)

            resp = post("https://mybmwapi-int.bmw-emall.cn/partner/notificationcenter/api/v1/notification/batch_send_uow_notification", payload, header)
            println("resp: $resp")
        } catch (Exception e) {
            println(e)
        }
    }

    static def STG() {
        try {
//            def gcid = "60ed6001-724a-484f-8cf5-c478867a9a50"//海珠
//            def gcid = "4f6be11d-322f-469b-ad07-1ceab2306ef5"//思琦
//            def gcid = "3a74d19e-5dc6-40a9-a7ac-ca9d7b83379b"//田央
//            def gcid = "8a89ed83-c5ff-49f3-92f6-c139095234a9"//MYBMW
            def gcid = "3089106d-e752-4ec9-9304-86eeceaa99cc"//MYBMW

            def payload = [
                    gcid        : gcid,
                    msgTitle    : "创新BMW 2系四门轿跑车锋芒登场",
                    msgDetail   : "2020安全抵达，2021重新出发。新一年，创新BMW 2系四门轿跑车与您一起再悦征途。点击了解。",
                    redirectUrl : "bmw://connected/serviceHubCn/new_car_detail_cn?arg=aba968d64b7e4b518a09a3a1faf6f557&style=full_modal_without_title",
                    picUrl      : "",
                    msgType     : "2",
                    msgTitleEn  : "",
                    msgDetailEn : "",
                    agentType   : 0,
                    agentVersion: "11"
            ]
            def header = [appkey: "uow", sign: getMD5(JSONObject.toJSON(payload).toString() + "561b3ed3b57349c2ebd3fe60d9613024")]
            println("header: $header")
            println("payload: ${JSONObject.toJSON(payload).toString()}")
            def resp = HttpClient.postForObject("https://mybmw25api-stg.bmw-emall.cn/partner/notificationcenter/api/v1/notification/send_uow_notification", payload, header)
            println("prod resp: $resp")
        } catch (Exception e) {
            println(e)
        }
    }

    static def STG_BATCH() {
        try {
//            def gcid = "60ed6001-724a-484f-8cf5-c478867a9a50"//海珠
//            def gcid = "4f6be11d-322f-469b-ad07-1ceab2306ef5"//思琦
//            def gcid = "3a74d19e-5dc6-40a9-a7ac-ca9d7b83379b"//田央

            def payload = [[
                                   gcid        : "b966a4ce-e91b-45cf-bfe8-4c5baad3aa19",
                                   msgTitle    : "创新BMW 2系四门轿跑车锋芒登场【群发】",
                                   msgDetail   : "2020安全抵达，2021重新出发。新一年，创新BMW 2系四门轿跑车与您一起再悦征途。点击了解。",
                                   redirectUrl : "bmw://connected/serviceHubCn/new_car_detail_cn?arg=aba968d64b7e4b518a09a3a1faf6f557&style=full_modal_without_title",
                                   picUrl      : "",
                                   msgType     : "2",
                                   msgTitleEn  : "",
                                   msgDetailEn : "",
                                   agentType   : 0,
                                   agentVersion: "11"
                           ],
                           [
                                   gcid        : "3089106d-e752-4ec9-9304-86eeceaa99cc",
                                   msgTitle    : "创新BMW 2系四门轿跑车锋芒登场【群发】",
                                   msgDetail   : "2020安全抵达，2021重新出发。新一年，创新BMW 2系四门轿跑车与您一起再悦征途。点击了解。",
                                   redirectUrl : "bmw://connected/serviceHubCn/new_car_detail_cn?arg=aba968d64b7e4b518a09a3a1faf6f557&style=full_modal_without_title",
                                   picUrl      : "",
                                   msgType     : "2",
                                   msgTitleEn  : "",
                                   msgDetailEn : "",
                                   agentType   : 0,
                                   agentVersion: "11"
                           ]]
            def header = [appkey: "uow", sign: getMD5(JSONObject.toJSON(payload).toString() + "561b3ed3b57349c2ebd3fe60d9613024")]
            println("header: $header")
            println("payload: $payload")
            def resp = post("https://mybmw25api-stg.bmw-emall.cn/partner/notificationcenter/api/v1/notification/batch_send_uow_notification", payload, header)
            println("stg resp: $resp")
        } catch (Exception e) {
            println(e)
        }
    }

    static def PROD() {
        try {
            def gcid = "60ed6001-724a-484f-8cf5-c478867a9a50"//海珠
//            def gcid = "4f6be11d-322f-469b-ad07-1ceab2306ef5"//思琦
//            def gcid = "3a74d19e-5dc6-40a9-a7ac-ca9d7b83379b"//田央

            def payload = [
                    gcid        : gcid,
                    msgTitle    : "创新BMW 2系四门轿跑车锋芒登场",
                    msgDetail   : "2020安全抵达，2021重新出发。新一年，创新BMW 2系四门轿跑车与您一起再悦征途。点击了解。",
                    redirectUrl : "bmw://connected/serviceHubCn/new_car_detail_cn?arg=aba968d64b7e4b518a09a3a1faf6f557&style=full_modal_without_title",
                    picUrl      : "",
                    msgType     : "2",
                    msgTitleEn  : "",
                    msgDetailEn : "",
                    agentType   : 0,
                    agentVersion: "11"
            ]
            def header = [appkey: "uow", sign: getMD5(JSONObject.toJSON(payload).toString() + "561b3ed3b48348c2ebd3fe60d9613023")]

            def resp = HttpClient.postForObject("https://mybmw25api.bmw-emall.cn/partner/notificationcenter/api/v1/notification/send_uow_notification", payload, header)
            println("prod resp: $resp")
        } catch (Exception e) {
            println(e)
        }
    }

    static def post(url, payload, Map<String, String> header) {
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
            println(e)
        }
        if (res?.hasBody()) {
            return new JsonSlurper().parseText(res.getBody())
        } else {
            return ""
        }
    }

    static String getMD5(String message) {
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

    /**
     * 将byte转为16进制
     *
     * @param bytes
     * @return
     */
    static String byte2Hex(byte[] bytes) {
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

    static String formatStr(String str) {
        Pattern p = STRING_PATTERN;
        if (str != null && str.length() > 0) {
            Matcher m = p.matcher(str);
            return m.replaceAll("")
        }
        return str;
    }
}
