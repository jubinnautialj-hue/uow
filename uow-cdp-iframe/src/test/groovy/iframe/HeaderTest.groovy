package iframe

import org.apache.commons.lang3.StringUtils
import org.joda.time.DateTime
import org.joda.time.format.DateTimeFormat
import org.junit.Test

import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec
import java.nio.charset.StandardCharsets

class HeaderTest {

    @Test
    void getHeader() {
        def list = []
        def message = [identity: ["cid1": [[idType: "mobilenumber", idValue: "123"], [idType: "copid", idValue: "1234"]], "cid2": [[idType: "mobilenumber", idValue: "cid2mobile"], [idType: "email", idValue: "cid2email"]]]]
        println message.get("identity")
        message.get("identity").keySet().each { cdmId ->
            println cdmId
            String[] strings = new String[8]
            strings[0] = cdmId
            message.get("identity").get(cdmId).each {
                if (it.idType == "mobilenumber") {
                    strings[1] = it.idValue
                } else if (it.idType == "email") {
                    strings[2] = it.idValue
                } else if (it.idType == "gcid") {
                    strings[3] = it.idValue
                } else if (it.idType == "usid") {
                    strings[4] = it.idValue
                } else if (it.idType == "copid") {
                    strings[5] = it.idValue
                } else if (it.idType == "unionid") {
                    strings[6] = it.idValue
                } else if (it.idType == "openid") {
                    strings[7] = it.idValue
                }
            }
            list.add(strings)
        }
        println list
    }

    @Test
    void hide() {
        def res = [rows: [[id: 1, uuid: "112321312asdas啊1111"], [id: 2, uuid: "12313432513"]]]
        if (res && res.rows) {
            res.rows.each {
                it.uuid = hide(it.uuid, 5, 5)
            }
        }
        println res
    }

    def hide(String aims, Integer before, Integer after) {
        String beforeNum = aims.substring(0, before);
        String afterNum = aims.substring(aims.length() - after, aims.length());
        return beforeNum + "" + StringUtils.leftPad(afterNum, aims.length() - before, "*");
    }

    @Test
    void test1() {
        def dateTime = DateTime.now().plusMinutes(5).toString("yyyy-MM-dd HH:mm:ss")
        def string = "2022-06-13 14:01:50"
        dateTime = "2022-06-13 14:00:00"
        println string
        println dateTime
        println dateTime.compareTo(string)
    }

}
