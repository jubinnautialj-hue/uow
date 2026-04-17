package mms

import grails.converters.JSON

class MmsReportController {
    def reportService
    def currentTenant

    def createTask(){
        def data = request.JSON
        log.info("MmsReportController createTask():${data} ")
        data.tenantId = currentTenant.get() as Integer
        def userId = request.getHeader("x_user_id")
        def userName = request.getHeader("x_user_name")

        if(!userId){
            userId = "0" //consider as system
        }

        data.createId = userId
        data.createName = URLDecoder.decode(userName, "UTF-8")

        def res = reportService.createReportTask(data)
        log.info("MmsReportController createTask res:${res} ")
        render res as JSON
    }

    def getTask(){
        def id = params.id
        def res = reportService.getReportTask(id)
        log.info("MmsReportController getTask res:${res} ")
        render res as JSON
    }

    def taskList(){
        def data = request.JSON
        log.info("MmsReportController taskList():${data} ")
        def page = params.page
        if(!page || page==null){
            page = 1
        }else {
            page = page as Integer
        }
        def row = params.row
        if(!row || row==null){
            row = 10
        } else {
            row = row as Integer
        }
        def type = "all"
        def status = params.status
        def tenantId = currentTenant.get()
        def res = reportService.taskList(page,row,tenantId,status,type)

        render res as JSON
    }
}
