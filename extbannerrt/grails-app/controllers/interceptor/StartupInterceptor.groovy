package interceptor

import com.convertlab.errors.CommonErrors
import com.convertlab.multitenancy.CurrentTenant
import grails.converters.JSON
import org.springframework.beans.factory.annotation.Autowired

class StartupInterceptor {

    @Autowired
    CurrentTenant currentTenant

    int order = HIGHEST_PRECEDENCE + 20

    def modelService

    StartupInterceptor() {
        match(uri: "/api/startup")
    }

    boolean before() {
        def bannerKey = params.banner

        if (!bannerKey) {
            log.info("startupInterceptor missing params banner")
            render(CommonErrors.MISSING_FIELD.errorObject("missing params banner.") as JSON)
            return false
        }

        def model = modelService.findByBannerKeyFromCache(bannerKey)
        if (!model) {
            log.info("startupInterceptor banner not found.")
            render(CommonErrors.DATA_NOT_FOUND.errorObject("Banner key not found.") as JSON)
            return false
        }

        currentTenant.set(model.tenantId)
        true
    }

    boolean after() {
        currentTenant.set(null)
        true
    }

    void afterView() {
    }

}
