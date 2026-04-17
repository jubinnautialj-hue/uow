package mms

import grails.converters.JSON

class MmsAccountController {
    def mmsAccountService
    def currentTenant


    def list(){
        def tenantId = currentTenant.get()

        log.info("MmsAccountController list..")
        def res = mmsAccountService.getAccountList(params.type,tenantId)

        render res as JSON

    }
    
}
