package app

import com.convertlab.cd.http.HttpClient
import grails.converters.JSON
import org.springframework.beans.factory.annotation.Value

class OauthController {
    @Value('${apiServer.serverUrl}')
    String apiServerUrl
    @Value('${app.serverUrl}')
    String appServerUrl
    @Value('${oauth.clientId}')
    String clientId
    @Value('${oauth.clientSecret}')
    String clientSecret

    def oauthService

    def index() {
        log.info("come intoAuthIndex")
        def url = oauthService.getCodeUrl()
        log.info("redirectUrlIs ${url}")
        redirect(url: url)
    }

    def callback() {
        log.info("come intoAuthCallback")
        log.info("requestGetHeaders():${request.getHeaders()}!!!${request.headerNames}!!!${request.requestURI}!!!")
        def result = oauthService.getRefreshToken(request)
        if (result['error']) {
            return render(result as JSON)
        }
        session.setAttribute("user", result)
//        redirect(url: "${appServerUrl}/application/mktapp/index.html?install=cp_mms#/market")

        redirect(url: "${appServerUrl}/extension/uow-m2-coupon/dist/index.html#")
    }

    def getAccessToken() {
        def url = "${apiServerUrl}/security/accesstoken?grant_type=client_credentials&appid=${clientId}&secret=${clientSecret}"
        log.info("url is $url")
        def res = HttpClient.getForObject(url)
        render res as JSON
    }
}
