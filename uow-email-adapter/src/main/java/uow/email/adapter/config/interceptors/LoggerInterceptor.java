package uow.email.adapter.config.interceptors;

import org.slf4j.MDC;
import org.springframework.web.servlet.HandlerInterceptor;
import uow.email.adapter.config.Constants;
import uow.email.adapter.config.RequestAttributes;
import uow.email.adapter.util.StringUtils;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.UUID;

public class LoggerInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String requestId = request.getHeader(Constants.X_REQUEST_ID);
        if (StringUtils.isNullOrEmpty(requestId)) {
            requestId = request.getHeader(Constants.X_REQUEST_ID);
        }
        if (StringUtils.isNullOrEmpty(requestId)) {
            requestId = UUID.randomUUID().toString().replace("-", "");
        }

        request.setAttribute(RequestAttributes.REQUEST_ID, requestId);

        String tenantId = StringUtils.toString(request.getAttribute(RequestAttributes.TENANT_ID), false);

        MDC.put(Constants.X_REQUEST_ID, requestId);
        MDC.put(Constants.X_TENANT_ID, tenantId);

        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
        MDC.remove(Constants.X_REQUEST_ID);
        MDC.remove(Constants.X_TENANT_ID);
    }
}
