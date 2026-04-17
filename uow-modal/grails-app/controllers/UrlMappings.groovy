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


        group "/approvalService", {
            "/getSettingsByContentType"(controller: "approvalService", action: "getSettingsByContentType", method: "GET")
            "/initiateApprovalProcess"(controller: "approvalService", action: "initiateApprovalProcess", method: "POST")
        }
        group "/flow", {
            "/send"(controller: "extPopupFlowSend", action: "flowSend", method: "POST")
        }
        group "/popup",{
            "/channel/checkingChannelId"(controller: "extPopupChannel", action: "checkingChannelId", method: "POST")
            "/channel/save"(controller: "extPopupChannel", action: "save", method: "POST")
            "/channel/delete"(controller: "extPopupChannel", action: "delete", method: "POST")
            "/channel/update"(controller: "extPopupChannel", action: "update", method: "POST")
            "/channel/$id"(controller: "extPopupChannel", action: "getChannelById", method: "GET")
            "/channel/get"(controller: "extPopupChannel", action: "getChannel", method: "GET")
            "/channel/list"(controller: "extPopupChannel", action: "list", method: "GET")

            "/model/save"(controller: "extPopupModel", action: "save", method: "POST")
            "/model/checkingBannerKey"(controller: "extPopupModel", action: "checkingPopupKey", method: "POST")
            "/model/delete"(controller: "extPopupModel", action: "delete", method: "POST")
            "/model/update"(controller: "extPopupModel", action: "update", method: "POST")
            "/model/changeGroup"(controller: "extPopupModel", action: "changeGroup", method: "POST")
            "/model/$id"(controller: "extPopupModel", action: "getModelById", method: "GET")
            "/model/get"(controller: "extPopupModel", action: "getModelByPopupKey", method: "GET")
            "/model/list"(controller: "extPopupModel", action: "list", method: "GET")

            "/resource/save"(controller: "extPopupResource", action: "save", method: "POST")
            "/resource/delete"(controller: "extPopupResource", action: "delete", method: "POST")
            "/resource/update"(controller: "extPopupResource", action: "update", method: "POST")
            "/resource/$id"(controller: "extPopupResource", action: "getResourceById", method: "GET")
            "/resource/list"(controller: "extPopupResource", action: "list", method: "GET")
            "/resource/disable"(controller: "extPopupResource", action: "disable", method: "PUT")
            "/checkCustomPropertyUsage"(controller: "extPopupResource", action: "checkCustomPropertyUsage", method: "GET")
            "/uploadPath"(controller: "extPopupResource", action: "uploadPath", method: "GET")
            "/image/upload"(controller: "extPopupResource", action: "upload", method: "POST")

            "/test1"(controller: "extPopupResource", action: "test1", method: "GET")

            "/customProperty"(controller: "extPopupConfig", action: "getCustomProperty", method: "GET")
            "/customProperty"(controller: "extPopupConfig", action: "saveCustomProperty", method: "PUT")
        }
    }
}
