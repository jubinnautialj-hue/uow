package banner

class UrlMappings {

    static mappings = {
        "/ping"(controller: "ping", action: "pong")

        "/get"(controller: "bannerService", action: "index", method: "GET")
        "/pgw/get"(controller: "bannerService", action: "index", method: "GET")
        "/api/get"(controller: "bannerService", action: "index", method: "GET")
        "/api/startup"(controller: "startupService", action: "index", method: "GET")

        "500"(view: '/error')
        "404"(view: '/notFound')
    }

}
