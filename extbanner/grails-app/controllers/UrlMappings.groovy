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

        group "/banner",{
            "/customProperty"(controller: "extbannerConfig", action: "getCustomProperty", method: "GET")
            "/customProperty"(controller: "extbannerConfig", action: "saveCustomProperty", method: "PUT")

            "/config/delete"(controller: "extbannerConfig", action: "delete", method: "GET")
            "/config/list"(controller: "extbannerConfig", action: "list", method: "GET")

            "/channel/checkingChannelId"(controller: "extBannerChannel", action: "checkingChannelId", method: "POST")
            "/channel/save"(controller: "extBannerChannel", action: "save", method: "POST")
            "/channel/delete"(controller: "extBannerChannel", action: "delete", method: "POST")
            "/channel/update"(controller: "extBannerChannel", action: "update", method: "POST")
            "/channel/$id"(controller: "extBannerChannel", action: "getChannelById", method: "GET")
            "/channel/get"(controller: "extBannerChannel", action: "getChannel", method: "GET")
            "/channel/list"(controller: "extBannerChannel", action: "list", method: "GET")

            "/model/save"(controller: "extBannerModel", action: "save", method: "POST")
            "/model/checkingBannerKey"(controller: "extBannerModel", action: "checkingBannerKey", method: "POST")
            "/model/delete"(controller: "extBannerModel", action: "delete", method: "POST")
            "/model/update"(controller: "extBannerModel", action: "update", method: "POST")
            "/model/changeGroup"(controller: "extBannerModel", action: "changeGroup", method: "POST")
            "/model/$id"(controller: "extBannerModel", action: "getModelById", method: "GET")
            "/model/get"(controller: "extBannerModel", action: "getModel", method: "GET")
            "/model/list"(controller: "extBannerModel", action: "list", method: "GET")

            "/resource/save"(controller: "extBannerResource", action: "save", method: "POST")
            "/resource/delete"(controller: "extBannerResource", action: "delete", method: "POST")
            "/resource/update"(controller: "extBannerResource", action: "update", method: "POST")
            "/resource/$id"(controller: "extBannerResource", action: "getResourceById", method: "GET")
            "/resource/list"(controller: "extBannerResource", action: "list", method: "GET")
            "/checkCustomPropertyUsage"(controller: "extBannerResource", action: "checkCustomPropertyUsage", method: "GET")
            "/uploadPath"(controller: "extBannerResource", action: "uploadPath", method: "GET")
            "/image/upload"(controller: "extBannerResource", action: "upload", method: "POST")
        }

        group "/approvalService", {
            "/getSettingsByContentType"(controller: "approvalService", action: "getSettingsByContentType", method: "GET")
            "/initiateApprovalProcess"(controller: "approvalService", action: "initiateApprovalProcess", method: "POST")
        }
    }
}
