package uow.job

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

    }
}
