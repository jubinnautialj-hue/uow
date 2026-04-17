package interceptor

import com.convertlab.constants.LogConstants
import groovy.transform.CompileStatic
import org.slf4j.MDC

import javax.servlet.http.HttpServletRequest

@CompileStatic
class LogInterceptor {

    int order = 100

    LogInterceptor() {
        matchAll().except(uri: "/api/createCampaign").except(uri: "/api/updateCampaign").except(uri: "/api/updateCampaignStatus")
    }

    boolean before() {
        HttpServletRequest req = request as HttpServletRequest
        String x_request_id = req.getHeader(LogConstants.X_REQUEST_ID)
        if (!x_request_id) {
            x_request_id = UUID.randomUUID().toString().replace("-", "")
        }
        MDC.put(LogConstants.X_REQUEST_ID, x_request_id)

        long beginTime = System.currentTimeMillis();
        req.setAttribute("begin_time", beginTime);

        String tenantId = params.x_tenant_id
        if (!tenantId) {
            tenantId = req.getHeader(LogConstants.X_TENANT_ID)
        }
        if (tenantId) {
            MDC.put(LogConstants.X_TENANT_ID, tenantId)
        }

        String suId = req.getHeader(LogConstants.X_SU_ID)
        if (suId) {
            MDC.put(LogConstants.X_SU_ID, suId)
        }

        String loginName = req.getHeader(LogConstants.LOGIN_NAME)
        if (loginName) {
            MDC.put(LogConstants.LOGIN_NAME, loginName)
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

        long beginTime = (Long) request.getAttribute("begin_time")
        long interval = System.currentTimeMillis() - beginTime
        String uri = request.requestURI
        if (interval > 3000) {
            log.info("Request time：" + interval + " url：" + uri)
        }

        MDC.remove(LogConstants.X_REQUEST_ID)
        MDC.remove(LogConstants.X_TENANT_ID)
        MDC.remove(LogConstants.LOGIN_NAME)

        true
    }

}
