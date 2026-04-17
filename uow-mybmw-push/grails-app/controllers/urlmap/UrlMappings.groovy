package urlmap

class UrlMappings {

    static mappings = {
        "/ping"(controller: "ping", action: "pong", method: "GET")

        group "/appPush", {
            "/channels"(controller: "appPush", action: "saveChannel", method: "POST")
            "/channels/delete"(controller: "appPush", action: "deleteChannel", method: "POST")
            "/templates"(controller: "appPush", action: "saveTemplate", method: "POST")
            "/templates/delete"(controller: "appPush", action: "deleteTemplate", method: "POST")
            "/massSend"(controller: "appPush", action: "saveMassSend", method: "POST")
            "/massSendBatch"(controller: "appPush", action: "massSendBatch", method: "POST")
            "/massSendSingle"(controller: "appPush", action: "massSendSingle", method: "POST")
            "/flowSendBatch"(controller: "appPush", action: "flowSendBatch", method: "POST")
            "/massSendReport/trigger"(controller: "appPush", action: "triggerMassSendReport", method: "POST")
        }

        "/"(view: "/index")
        "500"(view: '/error')
        "404"(view: '/notFound')
    }
}
