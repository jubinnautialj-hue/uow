package urlmap

class UrlMappings {

    static mappings = {
        "/ping"(controller: "ping", action: "pong", method: "GET")
        "/"(view: "/index")
        "500"(view: '/error')
        "404"(view: '/notFound')

        group "/pgw/oauth2", {
            "/token"(controller: "sso", action: "getToken", method: "POST")
            "/users"(controller: "sso", action: "createAccount", method: "POST")
            "/sign"(controller: "sso", action: "getSign", method: "POST")
        }
        "/sign"(controller: "sso", action: "sign", method: "GET")

        "/syncAttrMapping"(controller: "sso", action: "syncAttrMapping", method: "POST")

        "/lists"(controller: "listObj", action: "list", method: "POST")
        "/lists/$id"(controller: "listObj", action: "listById", method: "GET")
        "/groupSave"(controller: "listObj", action: "groupSave", method: "POST")
        "/queryByFolder"(controller: "listObj", action: "queryByFolder", method: "POST")
        "/deleteList"(controller: "listObj", action: "deleteList", method: "POST")
        "/updateSegmentExecuteStatus"(controller: "listObj", action: "updateSegmentExecuteStatus", method: "POST")
        "/updateMapping/$id"(controller: "listObj", action: "updateMapping", method: "PUT")


        group "/goods/list", {
            "/"(method: 'GET', controller: 'goods', action: 'indexList')
            "/queryByFolder"(method: 'POST', controller: 'goods', action: 'listQueryByFolder')
            "/$id"(method: 'GET', controller: 'goods', action: 'getListById')
            "/save"(method: 'POST', controller: 'goods', action: 'save')
        }

        "/goods/list/index"(method: 'POST', controller: 'goods', action: 'index')
        "/goods/id/$id"(controller: "goods", action: "goodsId", method: "GET")
    }
}
