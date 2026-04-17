class UrlMappings {

    static mappings = {
        "/$controller/$action?/$id?(.$format)?" {
            constraints {
                // apply constraints here
            }
        }

        "/ping"(controller: "ping", action: "pong", method: "GET")
        "/"(view: "/index")
        "500"(view: '/error')
        "404"(view: '/notFound')

        "/oauth2"(controller: "oauth", action: "index", method: "GET")
        "/oauth2/callback"(controller: "oauth", action: "callback")

        "/test"(controller: "mmsTest", action: "test")

        group "/mms", {
            "/template/save"(controller: "mmsTemplate", action: "save", method: "POST")
            "/template/update/$id"(controller: "mmsTemplate", action: "update", method: "POST")
            "/template/$id"(controller: "mmsTemplate", action: "get", method: "GET")
            "/template/list"(controller: "mmsTemplate", action: "list", method: "GET")
            "/template/massSend"(controller: "mmsTemplate", action: "massSend", method: "GET")
            "/template/delete/$id"(controller: "mmsTemplate", action: "delete", method: "PUT")
            "/template/singleSend"(controller: "mmsTemplate", action: "singleSend", method: "POST")
            "/template/changeGroup"(controller: "mmsTemplate", action: "changeGroup", method: "POST")

            "/flow/send"(controller: "mmsFlow", action: "send", method: "POST")


            "/massSend/save"(controller: "mmsMassSend", action: "save", method: "POST")
            "/massSend/cancel/$id"(controller: "mmsMassSend", action: "cancel", method: "PUT")
            "/massSend/list"(controller: "mmsMassSend", action: "list", method: "GET")
            "/massSend/monthList"(controller: "mmsMassSend", action: "monthList", method: "GET")

            "/recharge/mount"(controller: "mmsRecharge", action: "remainCount", method: "GET")
            "/recharge/list"(controller: "mmsRecharge", action: "list", method: "GET")
            "/recharge/save"(controller: "mmsRecharge", action: "save", method: "POST")

            "/quota/setting"(controller: "mmsQuota", action: "setting", method: "POST")
            "/quota/read"(controller: "mmsQuota", action: "read", method: "GET")

            "/report/task"(controller: "mmsReport", action: "createTask", method: "POST")
            "/report/task"(controller: "mmsReport", action: "getTask", method: "GET")
            "/report/task/list"(controller: "mmsReport", action: "taskList", method: "GET")

            "/channel/getChannelByTenant"(controller: "mmsChannel", action: "getChannelByTenant", method: "GET")

            //测试
            "/report"(controller: "mmsTest", action: "getReport", method: "GET")
            "/td"(controller: "mmsTest", action: "tdReport", method: "GET")
            "/reportId"(controller: "mmsTest", action: "setReportId", method: "POST")
            "/monthData"(controller: "mmsTest", action: "monthData", method: "GET")
            "/setRedis"(controller: "mmsTest", action: "setRedis", method: "POST")
            "/quota/send"(controller: "mmsTest", action: "send", method: "POST")
            "/file/upload"(controller: "mmsTest", action: "upload", method: "GET")
            "/test"(controller: "mmsTemplate", action: "test", method: "GET")
            "/freeMarkerURL"(controller: "Ums86SendMmsDemo", action: "test", method: "GET")
//            "/person/send"(controller: "mmsTest", action: "sendMmsPerson", method: "POST")
//            "/account/save"(controller: "mmsAccount", action: "save", method: "POST")
            "/account/list"(controller: "mmsAccount", action: "list", method: "GET")

        }

        "/settings"(controller: "mmsChannel", action: "getMms", method: "GET")
        "/settings"(controller: "mmsChannel", action: "setMms", method: "POST")

        "/channel/save"(controller: "mmsChannel", action: "save", method: "POST")
        "/channel/update"(controller: "mmsChannel", action: "update", method: "POST")
        "/channel/get"(controller: "mmsChannel", action: "get", method: "GET")
        "/channel/setDefault"(controller: "mmsChannel", action: "setDefault", method: "POST")
        "/channel/delete"(controller: "mmsChannel", action: "delete", method: "POST")
        "/channel/choose"(controller: "mmsChannel", action: "chooseChannel", method: "POST")
        "/channel/getTenantChannel"(controller: "mmsChannel", action: "getTenantChannel", method: "POST")


        group "/ums86",{
            "/send"(controller: "ums86SendMmsDemo", action: "ums86SendMms", method: "GET")
        }
    }
}
