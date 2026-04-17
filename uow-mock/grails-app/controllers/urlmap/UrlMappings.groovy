package urlmap

class UrlMappings {

    static mappings = {
        "/ping"(controller: "ping", action: "pong", method: "GET")

        /*MyBMW*/
        group "/partner/notificationcenter/api/v1/notification", {
            "/send_uow_notification"(controller: "myBMW", action: "sendUowNotification", method: "POST")
            "/batch_send_uow_notification"(controller: "myBMW", action: "batchSendUowNotification", method: "POST")
        }

        /*短信*/
        group "/sms/Api", {
            "/Send"(controller: "sms", action: "Send", method: "POST")
            "/report"(controller: "sms", action: "report", method: "POST")
        }

        /*弹窗*/
        group "/mypg-ciamms/api/v1", {
            "/messagetemplate"(controller: "modal", action: "messagetemplate", method: "POST")
            "/message"(controller: "modal", action: "message", method: "POST")
            "/message/${id}/usidmapping"(controller: "modal", action: "usidmapping", method: "PUT")
            "/message/${id}/publish"(controller: "modal", action: "publish", method: "PUT")
            "/message/${msgId}/disable"(controller: "modal", action: "disable", method: "PUT")
        }
        "/publicApi/common/v1/file/upload"(controller: "modal", action: "upload", method: "POST")
        "/api/gateway/authtoken"(controller: "modal", action: "authtoken", method: "POST")

        /*彩信*/
        group "/api/mms", {
            "/report"(controller: "mms", action: "report", method: "POST")
            "/send"(controller: "mms", action: "send", method: "POST")
        }

        /*xcc*/
        group "/campaigns/api/v2", {
            "/image-infos"(controller: "xcc", action: "imageInfos", method: "POST")
            "/campaigns/serviceinformation"(controller: "xcc", action: "serviceinformation", method: "POST")
        }
        "/cmgr/api/v1/vininfos/campaign"(controller: "xcc", action: "campaign", method: "POST")
        "/statistics/api/v1/activities/conversion-rates/${id}"(controller: "xcc", action: "conversionRates", method: "GET")


        /*开屏*/
        "/api/v3/profile"(controller: "banner", action: "profile", method: "GET")


        "500"(view: '/error')
        "404"(view: '/notFound')
    }
}
