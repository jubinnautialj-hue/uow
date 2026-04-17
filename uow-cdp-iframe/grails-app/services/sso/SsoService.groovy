package sso

import com.convertlab.cd.http.HttpClient
import grails.converters.JSON
import groovy.json.JsonSlurper
import org.springframework.beans.factory.annotation.Value

class SsoService {

    @Value('${uow.serviceUrl}')
    String apiServerUrl

    @Value('${uow.accessId}')
    String accessId

    @Value('${uow.accessKey}')
    String accessKey

    def cdpApiService

    def getToken(appId, appSecret) {
        def url = "${apiServerUrl}/v2/oauth2/token?grant_type=client_credentials&app_id=${appId}&secret=${appSecret}"
        log.info("url is $url")
        def res = HttpClient.getForObject(url)
        if (res.access_token) {
            return res as JSON
        }
        return null
    }

    def createAccount(def token, def data) {
        data = new JsonSlurper().parseText(data) as Map
        def event = [identity: data.email]
        def url = "${apiServerUrl}/v2/oauth2/users?access_token=${token}"
        log.info("url is $url")
        def res = HttpClient.postForObject(url, event)
        return res
    }

    Map composeSign() {
        return cdpApiService.getHeader()
    }
}
