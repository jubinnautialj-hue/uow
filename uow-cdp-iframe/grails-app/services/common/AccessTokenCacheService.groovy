package common

import com.convertlab.cd.http.HttpClient
import grails.converters.JSON
import org.joda.time.DateTime
import org.springframework.beans.factory.annotation.Value

class AccessTokenCacheService {
    public static map = new HashMap<String, String>()

    @Value('${uow.appIdv2}')
    String appIdv2

    @Value('${uow.appSecretv2}')
    String appSecretV2

    @Value('${uow.serviceUrl}')
    String serviceUrl

    def get(key) {
        def value = map.get(key)
        return value
    }

    def set(key, value) {
        map.put(key, value)
    }

    def refreshAll() {
        def result = HttpClient.getForObject("${serviceUrl}/v2/oauth2/token?grant_type=client_credentials&app_id=${appIdv2}&secret=${appSecretV2}")
        log.info("refreshing token appId:${appIdv2}, appSecret:${appSecretV2}, get token result ${result as JSON}")
        if (result.access_token) {
            this.set(Constants.CLTOKENV2, result.access_token)
        }
    }
}