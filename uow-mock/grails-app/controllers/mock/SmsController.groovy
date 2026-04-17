package mock

import grails.converters.JSON



class SmsController {

    def Send(){
        def data = request.JSON
        log.info("Send.do with data: ${data as JSON}")
        def res = "result=0&description=发送短信成功&taskid=2281183726310696&faillist=&task_id=2281183726310696"
        render res
    }

    def report(){
        def data = request.JSON
        log.info("report.do with data: ${data as JSON}")
        def res = "result=0&out="
        render res
    }
}
