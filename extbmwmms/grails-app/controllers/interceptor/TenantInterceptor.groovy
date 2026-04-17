package interceptor

import com.convertlab.cd.multitenancy.CurrentTenant
import common.LogUtils
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired

@CompileStatic
class TenantInterceptor {

    @Autowired
    CurrentTenant currentTenant

    int order = 99

    TenantInterceptor() {
        matchAll()
                .except(uri: "/dist/**")
                .except(uri: "/oauth2")
                .except(uri: "/oauth2/callback")
                .except(controller: 'ping', action: 'pong')
    }

    boolean before() {
        def tenantParameter = request.getHeader(LogUtils.X_TENANT_ID)
        if (!tenantParameter) {
            tenantParameter = params.x_tenant_id

            if (!tenantParameter) {
                return false
            }
        }

        try {
            Integer tenantId = Integer.valueOf(tenantParameter as String)
            currentTenant.set(tenantId)
        } catch (NumberFormatException e) {
            log.error "invalid tenant id $tenantParameter"
            return false
        }

        true
    }

    boolean after() {
        currentTenant.set(null)
        true
    }

    void afterView() {
    }

}
