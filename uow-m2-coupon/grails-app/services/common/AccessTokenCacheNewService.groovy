package common

import app.M2CouponPluginToken
import com.convertlab.cd.http.HttpClient
import grails.converters.JSON
import org.springframework.beans.factory.annotation.Value
import redis.clients.jedis.Jedis

class AccessTokenCacheNewService {
    public static map = new HashMap<String, String>()

    @Value('${convertlab.appId}')
    String appId

    @Value('${convertlab.appSecret}')
    String appSecret

    @Value('${convertlab.serviceUrl}')
    String serviceUrl

    def get(key) {
        def value = map.get(key)
        return value
    }

    def set(key, value) {
        map.put(key, value)
    }

    def refreshAll() {
        log.info("refreshAppId:${appId}")
        def res = HttpClient.getForObject("${serviceUrl}/v2/oauth2/token?grant_type=client_credentials&app_id=${appId}&secret=${appSecret}")
        log.info("getRefreshTokenResult ${res as JSON}")
        if (res.access_token) {
            this.set(Constants.CLTOKEN, res.access_token)
        }
    }
}
