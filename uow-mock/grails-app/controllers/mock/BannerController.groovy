package mock

import grails.converters.JSON

class BannerController {

    def profile() {
        def info = request.pathInfo
        def header = request.getHeader("Authorization")
        log.info("profile info: ${info}")
        log.info("profile header: ${header}")
        render([msg:"success", code: 200, data:[gcid:"1234",ucid:"asfdfa"]] as JSON)
    }


}
