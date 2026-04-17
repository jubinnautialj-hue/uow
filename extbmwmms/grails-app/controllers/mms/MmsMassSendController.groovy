package mms

import grails.converters.JSON

class MmsMassSendController {
    def mmsMassSendService
    def currentTenant
    def tenantHelper

    def save(){
        log.info("come in")
        def data = request.JSON
        def tenantId = currentTenant.get()
        def templateId = data.id
        def batchId = 'M' + templateId +"_" + mmsMassSendService.genarateBatchId()+"_t"+tenantId
        data.tenantId = tenantId
        data.batchId = batchId
        if(!data.meta){
            data.meta = ""
        }

        def res = mmsMassSendService.save(data)
        render res as JSON
    }

    def cancel(){
        def id = params.id
        def result = mmsMassSendService.cancel(id)
        render result as JSON
    }

    def list(){
        def page = params.page
        if(!page || page==null){
            page = 1
        }else {
            page = page as Integer
        }
        def row = params.rows
        if(!row || row==null){
            row = 10
        } else {
            row = row as Integer
        }
        def q = params.q
        def status = params.status
        def isUpload = params.isUpload
        def tenantId = currentTenant.get()
        def result = mmsMassSendService.list(page,row,q,status,isUpload,tenantId)
        render result as JSON
    }

    def monthList(){
        def tenantId = currentTenant.get()
        def result
        result =  MonthData.findAllByTenantId(tenantId as Integer)
        log.info("MmsMassSendController monthList():${result} ")
        render result as JSON
    }

}
