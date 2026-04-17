package uow.screenad

class UrlMappings {

    static mappings = {
        "/ping"(controller: "ping", action: "pong", method: "GET")
        "/"(view:"/index")
        "500"(view:'/error')
        "404"(view:'/notFound')
    }
}
