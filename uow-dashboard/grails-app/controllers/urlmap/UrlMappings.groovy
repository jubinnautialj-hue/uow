package urlmap

class UrlMappings {

    static mappings = {
        "/ping"(controller: "ping", action: "pong", method: "GET")

        "/user/all"(controller: "customer", action: "user", method: "GET")
        "/user/all"(controller: "customer", action: "user", method: "POST")

        "/customer/all"(controller: "customer", action: "customer", method: "GET")
        "/customer/all"(controller: "customer", action: "customer", method: "POST")

        "/prospect/all"(controller: "customer", action: "prospect", method: "GET")
        "/prospect/all"(controller: "customer", action: "prospect", method: "POST")

        "/campaign/top10"(controller: "campaign", action: "top10", method: "GET")
        "/campaign/top10"(controller: "campaign", action: "top10", method: "POST")

        "/campaign/map"(controller: "campaign", action: "map", method: "GET")
        "/campaign/map"(controller: "campaign", action: "map", method: "POST")

        "/campaign/rtcp"(controller: "campaign", action: "rt_cp", method: "GET")
        "/campaign/rtcp"(controller: "campaign", action: "rt_cp", method: "POST")

        "/campaign/overview"(controller: "campaign", action: "cp_data_overview", method: "GET")
        "/campaign/overview"(controller: "campaign", action: "cp_data_overview", method: "POST")

        "/campaign/channel"(controller: "campaign", action: "cp_data_channel", method: "GET")
        "/campaign/channel"(controller: "campaign", action: "cp_data_channel", method: "POST")

        "/campaign/sector"(controller: "campaign", action: "cp_data_by_sector", method: "GET")
        "/campaign/sector"(controller: "campaign", action: "cp_data_by_sector", method: "POST")

        "/campaign/funnel"(controller: "campaign", action: "funnel", method: "GET")
        "/campaign/funnel"(controller: "campaign", action: "funnel", method: "POST")
        "/"(view: "/index")
        "500"(view: '/error')
        "404"(view: '/notFound')
    }
}
