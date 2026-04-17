package interceptor

import com.convertlab.constants.LogConstants
import org.slf4j.MDC

import javax.servlet.http.HttpServletRequest

/**
 * Created by cc on 2020/5/20.
 */
class LogInterceptor {

    int order = 100

    LogInterceptor() {
        matchAll()
    }

    boolean before() {
        HttpServletRequest req = request as HttpServletRequest
        String x_request_id = req.getHeader(LogConstants.X_REQUEST_ID)
        if (!x_request_id) {
            x_request_id = UUID.randomUUID().toString().replace("-", "")
        }
        MDC.put(LogConstants.X_REQUEST_ID, x_request_id)

        String tenantId = params.x_tenant_id
        if (!tenantId) {
            tenantId = req.getHeader(LogConstants.X_TENANT_ID)
        }
        if (tenantId) {
            MDC.put(LogConstants.X_TENANT_ID, tenantId)
        }

        def path = ""
        if (req.servletPath) {
            path += req.servletPath
        }
        if (req.contextPath) {
            path += req.contextPath
        }
        if (req.pathInfo) {
            path += req.pathInfo
        }

        def queryString = req.queryString ?: ""
        if (queryString) {
            queryString = "?" + queryString
        }

        log.info "==== request url: ${req.method} ${path}${queryString} ===="

        true
    }

    boolean after() {
        MDC.remove(LogConstants.X_REQUEST_ID)
        MDC.remove(LogConstants.X_TENANT_ID)

        true
    }
}
