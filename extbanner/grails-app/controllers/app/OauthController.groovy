package app

import grails.converters.JSON
import org.springframework.beans.factory.annotation.Value

class OauthController {
    @Value('${app.serverUrl}')
    String appServerUrl
    def oauthService

    def index() {
        log.info("come into auth index")
        def url = oauthService.getCodeUrl()
        redirect(url: url)
    }

    def callback() {
        log.info("come into auth callback")
        def result = oauthService.getRefreshToken(request)
        if (result['error']) {
            return render(result as JSON)
        }
        session.setAttribute("user", result)
        redirect(url: "${appServerUrl}/application/mktapp/index.html?install=cp_banner#/market")
    }
}
