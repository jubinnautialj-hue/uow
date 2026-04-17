package interceptor

import com.convertlab.constants.LogConstants
import com.convertlab.multitenancy.CurrentTenant
import org.springframework.beans.factory.annotation.Autowired

/**
 * Created by cc on 2020/5/20.
 */
class TenantInterceptor {

    @Autowired
    CurrentTenant currentTenant

    TenantInterceptor() {
        matchAll()
                .except(uri: "/dist/**")
                .except(uri: "/oauth2")
                .except(uri: "/oauth2/callback")
                .except(controller: 'ping', action: 'pong')
                .except(controller: 'PermissionController', action: 'permissionFilter')
                .except(controller: 'PermissionController', action: 'test')
                .except(controller: 'RoleController', action: 'roleSavingFilter')
                .except(uri: "/permissionFilter")
                .except(uri: "/roleSavingFilter")
                .except(uri: "/test")
                .except(uri: "/img/**")
                .except(uri: "/permission/**")
    }

    boolean before() {
        def tenantParameter = request.getHeader(LogConstants.X_TENANT_ID)
       //def tenantParameter ="2"
        if (!tenantParameter) {
            tenantParameter = params.x_tenant_id
            if (!tenantParameter) {
                render status: 400, text: "x_tenant_id parameter is missing in header or parameter."
                return false
            }
        }
        def tenantId

        try {
            tenantId = Integer.parseInt(tenantParameter);
        } catch (NumberFormatException ignored) {
            log.error "invalid tenant id $tenantParameter"
            render status: 400, text: "invalid tenant id $tenantParameter"
            return false
        }

        if (tenantId < 1) {
            String upstream = request.getHeader(LogConstants.X_UPSTREAM)
            currentTenant.set(tenantId)
            log.info "=== tenant id: ${tenantId}, upstream: ${upstream} ==="
            return true
        } else {
            currentTenant.set(tenantId)
        }

        true
    }

    boolean after() {
        currentTenant.set(null)
        true
    }
}
