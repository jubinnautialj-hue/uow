package uow.madp

class UrlMappings {

    static mappings = {
        "/ping"(controller: "ping") {
            action = [GET: "pong"]
        }

        "/$controller/$action?/$id?(.$format)?" {
            constraints {
            }
        }

        "/"(redirect: "/ping")
        "500"(view: '/error')
        "404"(view: '/notFound')
        "/forbidden"(view: '/forbidden')

        group "/integral",{
            "/integralSendPush"(controller: "integral", action: "integralSendPush", method: "POST")
            "/test02"(controller: "integral", action: "test02", method: "POST")
        }
    }
}
