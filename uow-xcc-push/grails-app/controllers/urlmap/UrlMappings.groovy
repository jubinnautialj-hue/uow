package urlmap

class UrlMappings {

    static mappings = {
        "/ping"(controller: "ping", action: "pong", method: "GET")

        "/oauth2"(controller: "oauth", action: "index", method: "GET")
        "/oauth2/callback"(controller: "oauth", action: "callback")
        group "/campaign", {
            "/templates"(controller: "campaign") {
                action = [POST: "list"]
            }

            "/template"(controller: "campaign") {
                action = [POST: "save"]
            }

            "/template/$id"(controller: "campaign") {
                action = [GET:"findById",PUT: "update", DELETE: "delete"]
            }

            "/template/submit/$id"(controller: "campaign") {
                action = [POST: "submit"]
            }
            "/flow/send"(controller: "campaign") {
                action = [POST: "flowSend"]
            }
            "/template/withdraw/$id"(controller: "campaign") {
                action = [POST: "withdraw"]
            }
            "/template/changeGroup"(controller: "campaign") {
                action = [POST: "changeGroup"]
            }
            "/image/upload"(controller: "campaign", action: "upload", method: "POST")
        }

        "/campaign/statistics"(controller: "campaignStatistics") {
            action = [GET: "list"]
        }

        "/campaigns/$id"(controller: "xcc", action: "findById", method: "GET")
        "/test"(controller: "xcc", action: "test", method: "GET")
        "/"(view: "/index")
        "500"(view: '/error')
        "404"(view: '/notFound')
    }
}
