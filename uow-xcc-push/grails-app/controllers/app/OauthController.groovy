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
    def accessTokenCacheService

    def index() {
        log.info("xcc come into auth index")
        def url = oauthService.getCodeUrl()
        log.info("xcc redirect url is ${url}")
        redirect(url: url)
    }

    def callback() {
        log.info("xcc come into auth callback")
        log.info("xcc request.getHeaders():${request.getHeaders()}!!!${request.headerNames}!!!${request.requestURI}!!!")
        def result = oauthService.getRefreshToken(request)
        if (result['error']) {
            return render(result as JSON)
        }
        session.setAttribute("user", result)
//        redirect(url: "${appServerUrl}/application/mktapp/index.html?install=cp_mms#/market")
        redirect(url: "${appServerUrl}/extension/xcc/dist/index.html#")
    }
    def getAccessToken(){
        def url = "${apiServerUrl}/security/accesstoken?grant_type=client_credentials&appid=${clientId}&secret=${clientSecret}"
        log.info("xcc url is $url")
        def res = HttpClient.getForObject(url)
        render res as JSON
    }
}
