package common

import com.convertlab.cd.http.HttpClient
import constants.Constants
import grails.converters.JSON
import org.springframework.beans.factory.annotation.Value

class AccessTokenCacheService {
    public static map = new HashMap<String, String>()

    @Value('${convertlab.appId}')
    String appId

    @Value('${convertlab.appSecret}')
    String appSecret

    @Value('${convertlab.serviceUrl}')
    String serviceUrl

    @Value('${convertlab.appIdv2}')
    String appIdv2

    @Value('${convertlab.appSecretv2}')
    String appSecretV2

    def get(key) {
        def value = map.get(key)
        return value
    }

    def set(key, value) {
        map.put(key, value)
    }

    def refreshAll() {
        log.info("refreshing")
        log.info("smsAppid:${appId}")
        def res = HttpClient.getForObject("${serviceUrl}/security/accesstoken?grant_type=client_credentials&appid=${appId}&secret=${appSecret}")
        log.info("get token result ${res as JSON}")
        if (res.access_token) {
            this.set(Constants.CLTOKEN, res.access_token)
        }

        log.info("refreshing appId:${appIdv2}")
        def result = HttpClient.getForObject("${serviceUrl}/v2/oauth2/token?grant_type=client_credentials&app_id=${appIdv2}&secret=${appSecretV2}")
        log.info("get v2 token result ${result as JSON}")
        if (result.access_token) {
            this.set(Constants.CLTOKENV2, result.access_token)
        }
    }
}