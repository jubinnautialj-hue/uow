package urlmap

class UrlMappings {

    static mappings = {
        "/ping"(controller: "ping", action: "pong", method: "GET")
        group "/m2", {
            "/couponList"(controller: "m2Coupon", action: "couponList", method: "POST")
            "/couponSendPush"(controller: "m2Coupon", action: "couponSendPush", method: "POST")
        }

        "/"(view: "/index")
        "500"(view: '/error')
        "404"(view: '/notFound')
        "/oauth2"(controller: "oauth", action: "index", method: "GET")
        "/oauth2/callback"(controller: "oauth", action: "callback")
    }
}
