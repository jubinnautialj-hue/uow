package app

import cn.jpush.api.JPushClient
import cn.jpush.api.push.PushResult
import cn.jpush.api.push.model.Options
import cn.jpush.api.push.model.Platform
import cn.jpush.api.push.model.PushPayload
import cn.jpush.api.push.model.audience.Audience
import cn.jpush.api.push.model.notification.AndroidNotification
import cn.jpush.api.push.model.notification.IosAlert
import cn.jpush.api.push.model.notification.IosNotification
import cn.jpush.api.push.model.notification.Notification
import template.ParamsHandler

/**
 * Created by cc on 2020/5/28.
 */
class JiguangService {

    static final platform_ios = "ios"
    static final platform_android = "android"

    def pushByAlias(AppNotificationChannel channel, AppNotificationTemplate template, String platform, String cid, Map message) {
        JPushClient jpushClient = new JPushClient(channel.masterSecret(), channel.appKey)
        def payload = this.getPayload(channel, template, platform, cid, message)
        log.info("payload: ${payload}")
        PushResult result = jpushClient.sendPush(payload);

        log.info("result: ${result}")
        return result
    }

    PushPayload getPayload(AppNotificationChannel channel, AppNotificationTemplate template, String platform, String cid, Map message) {
        PushPayload payload
        if (platform == platform_ios && template.type == "notification") {
            payload = composeIosNotificationTemplate(channel, template, cid, message)
        } else if (platform == platform_android && template.type == "notification") {
            payload = composeAndroidNotificationTemplate(channel, template, cid, message)
        } else {
            log.warn("getPayload invalid os ${platform} ")
        }
        return payload
    }

    PushPayload composeAndroidNotificationTemplate(AppNotificationChannel channel, AppNotificationTemplate template, String cid, Map
            message) {
        def title = ParamsHandler.handleTemplate(template.title, message)
        def content = ParamsHandler.handleTemplate(template.content, message)

        def notification = AndroidNotification.newBuilder()
                .setAlert(content)
                .setTitle(title)
                .setLargeIcon(template.icon())

        template.parsedExtras?.each { k, v -> notification.addExtra(k as String, v as String) }

        PushPayload payload = PushPayload.newBuilder()
                .setPlatform(Platform.android())
                .setAudience(Audience.alias(cid as String))
                .setNotification(Notification.newBuilder()
                        .addPlatformNotification(notification.build()).build())
                .setOptions(Options.sendno(cid as Integer))
                .build();

        return payload
    }

    PushPayload composeIosNotificationTemplate(AppNotificationChannel channel, AppNotificationTemplate template, String cid, Map
            message) {
        def title = ParamsHandler.handleTemplate(template.title, message)
        def content = ParamsHandler.handleTemplate(template.content, message)

        def alert = IosAlert.newBuilder().setTitleAndBody(title, "", content).build();

        def notification = IosNotification.newBuilder().setAlert(alert)

        template.parsedExtras?.each { k, v -> notification.addExtra(k as String, v as String) }

        PushPayload payload = PushPayload.newBuilder()
                .setPlatform(Platform.ios())
                .setAudience(Audience.alias(cid as String))
                .setNotification(Notification.newBuilder()
                        .addPlatformNotification(notification.build()).build())
                .setOptions(Options.sendno(cid as Integer))
                .build();

        return payload
    }
}
