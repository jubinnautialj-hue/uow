import cn.jpush.api.JPushClient
import cn.jpush.api.push.PushResult
import cn.jpush.api.push.model.Options
import cn.jpush.api.push.model.Platform
import cn.jpush.api.push.model.PushPayload
import cn.jpush.api.push.model.audience.Audience
import cn.jpush.api.push.model.notification.AndroidNotification
import cn.jpush.api.push.model.notification.Notification
import com.convertlab.cd.http.HttpClient
import org.apache.commons.lang3.RandomUtils
import org.joda.time.DateTime

import java.security.MessageDigest

class BoccPush {
    static void main(String[] args) {
        try {
            def title = "勋章"
            def content = "12311@@@@@"
            def cid = "DEV8040581987d94c739ce6066dbbe39a47"

            def notification = AndroidNotification.newBuilder()
                    .setAlert(content)
                    .setTitle(title)
                    .setLargeIcon("")
            notification.addExtra("msgCode", "MSG_CMS_06")

            PushPayload payload = PushPayload.newBuilder()
                    .setPlatform(Platform.android())
                    .setAudience(Audience.alias(cid as String))
                    .setNotification(Notification.newBuilder()
                            .addPlatformNotification(notification.build()).build())
                    .setOptions(Options.sendno(RandomUtils.nextInt()))
                    .build()

            JPushClient jpushClient = new JPushClient("c5e806baa9226fe71321cf88", "0dca43cb2df81b827b21adb5")
            PushResult result = jpushClient.sendPush(payload)

            println "payload: $payload"
            println "headers: $result"
        } catch (Exception e) {
            println "HttpClientEnhancer $e"
        }
    }
}
