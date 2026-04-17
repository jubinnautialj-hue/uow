package interceptor

import com.convertlab.errors.CommonErrors
import com.convertlab.multitenancy.CurrentTenant
import grails.converters.JSON
import org.springframework.beans.factory.annotation.Autowired

class BannerInterceptor {

    @Autowired
    CurrentTenant currentTenant

    int order = HIGHEST_PRECEDENCE + 20

    def modelService

    BannerInterceptor() {
        match(uri: "/get")
        match(uri: "/pgw/get")
    }

    boolean before() {
        def bannerKey = params.banner

        if (!bannerKey) {
            log.info("bannerInterceptor missing params banner")
            render(CommonErrors.MISSING_FIELD.errorObject("missing params banner.") as JSON)
            return false
        }

        def model = modelService.findByBannerKeyFromCache(bannerKey)
        if (!model) {
            log.info("bannerInterceptor banner not found.")
            render(CommonErrors.DATA_NOT_FOUND.errorObject("banner not found.") as JSON)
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
