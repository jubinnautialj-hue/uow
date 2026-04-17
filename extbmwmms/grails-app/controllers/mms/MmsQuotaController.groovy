package mms

import grails.converters.JSON
import org.springframework.beans.factory.annotation.Value

class MmsQuotaController {
    def currentTenant
    def mmsQuotaService

    def setting(){
        def data = request.JSON
        def tenantId = currentTenant.get()
        log.info("tenantId is :${tenantId}")
        def result = mmsQuotaService.setting(data,tenantId)
        render result as JSON
    }

    def read(){
        def tenantId = currentTenant.get()
        def result = NotifySetting.findByTypeAndTenantId("mms",tenantId as Integer)
        if(!result){
            result = [:]
            result.enabled = false
        }
        render result as JSON
    }

}
