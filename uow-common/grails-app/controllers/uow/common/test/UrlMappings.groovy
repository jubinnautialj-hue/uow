package uow.common.test

class UrlMappings {

    static mappings = {

        "/ping"(controller: "ping", action: "pong", method: "GET")
        "/encodeClCidWithVer"(controller: "dataKeyAdapter", action: "encodeClCidWithVer", method: "GET")
        "/encodeClCid"(controller: "dataKeyAdapter", action: "encodeClCid", method: "GET")
        "/decodeClCid"(controller: "dataKeyAdapter", action: "decodeClCid", method: "GET")
        "/batchEncodeClCid"(controller: "dataKeyAdapter", action: "batchEncodeClCid", method: "POST")
        "/permissionFilter"(controller: "permission", action: "permissionFilter", method: "GET")
        "/roleSavingFilter"(controller: "role", action: "roleSavingFilter", method: "POST")
        "/roleSavingFilter"(controller: "role", action: "roleUpdatingFilter", method: "PUT")
        "/test"(controller: "permission", action: "test", method: "GET")
        "/webhook"(controller: "webhook", action: "webhook", method: "POST")
        "500"(view:'/error')
        "404"(view:'/notFound')
    }
}
