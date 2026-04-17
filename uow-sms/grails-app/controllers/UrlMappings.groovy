class UrlMappings {

    static mappings = {
        "/ping"(controller: "ping") {
            action = [GET: "pong"]
        }

        "/$controller/$action?/$id?(.$format)?" {
            constraints {
            }
        }

        "/"(redirect: "/index.html")
        "500"(view: '/error')
        "404"(view: '/notFound')
        "/forbidden"(view: '/forbidden')


        group "/sms",{
            "/template"(controller: "sms", action: "upsertTemplate", method: "POST")
            "/verifyCode"(controller: "sms", action: "sendVerifyCode", method: "POST")
            "/send"(controller: "sms", action: "sendSms", method: "POST")
            "/batch"(controller: "sms", action: "sendBatchSms", method: "POST")
        }
    }
}
