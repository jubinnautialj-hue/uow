package urlmap

class UrlMappings {

    static mappings = {

        "/ping"(controller: "ping", action: "pong", method: "GET")

        "/api/createCampaign"(controller: "cmcService", action: "createCampaign", method: "POST")
        "/api/updateCampaign"(controller: "cmcService", action: "updateCampaign", method: "PUT")
        "/api/updateCampaignStatus"(controller: "cmcService", action: "updateCampaignStatus", method: "PUT")

        "500"(view:'/error')
        "404"(view:'/notFound')
    }
}
