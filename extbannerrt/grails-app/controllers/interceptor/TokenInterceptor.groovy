package interceptor


import com.convertlab.errors.CommonErrors
import com.convertlab.multitenancy.CurrentTenant
import com.convertlab.rest.HttpClient
import com.google.common.cache.Cache
import com.google.common.cache.CacheBuilder
import grails.converters.JSON
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.beans.factory.annotation.Value

import java.util.concurrent.TimeUnit

class TokenInterceptor {

    Cache<String, Integer> tenantCache = CacheBuilder.newBuilder()
            .maximumSize(1000)
            .expireAfterWrite(1, TimeUnit.MINUTES)
            .build()

    @Value('${apiServer.publicServerUrl}')
    String apiServerUrl

    @Autowired
    CurrentTenant currentTenant

    int order = HIGHEST_PRECEDENCE + 20

    TokenInterceptor() {
        match(uri: "/api/get")
    }

    boolean before() {
        def accessToken = request.getHeader("access_token")
        if(!accessToken){
            accessToken = request.getHeader("access-token")
        }

        if (!accessToken) {
            render(CommonErrors.MISSING_FIELD.errorObject("missing header access_token/access-token.") as JSON)
            return false
        }

        def tenantId = tenantCache.getIfPresent(accessToken)
        if (tenantId) {
            currentTenant.set(tenantId)
            return true
        } else {
            def res = HttpClient.getForObject("$apiServerUrl/v2/users/current?access_token=${accessToken}")
            if (res.error) {
                log.error("verify token failed: ${res as JSON}")
                render(res as JSON)
                return false
            }
            log.info("TokenInterceptor  access_token get current user info:${res as JSON}")
            currentTenant.set(res.tenant.id as Integer)
            tenantCache.put(accessToken as String, res.tenant.id as Integer)
            return true
        }

//        def res = HttpClient.getForObject("$apiServerUrl/v2/users/current?access_token=${accessToken}")
//        if (res.error) {
//            render res as JSON
//            return false
//        }
//        log.info("TokenInterceptor  access_token get current user info:${res as JSON}")
//        log.info("TokenInterceptor  access_token get current tenantId:${res.tenant.id as Integer}")
//        currentTenant.set(res.tenant.id as Integer)
//        true
    }

    boolean after() {
        currentTenant.set(null)
        true
    }

    void afterView() {
    }

}
