package bmw

import common.HttpClient
import common.TimeUtils
import constants.Constants
import grails.converters.JSON
import groovy.json.JsonSlurper
import org.joda.time.DateTime
import org.joda.time.format.DateTimeFormat
import org.springframework.beans.factory.annotation.Value

class BatchAddEventJob {

    def clApiService

    static triggers = {
       // cron name: "BatchAddEventJob", cronExpression: "0 40 9 22 7 ? 2020"
    }

    def execute() {

        println("---------start-----")
        //def all=SmsRecord.count
        def all=5
        log.info("SmsRecordCount:${all}")
        int size = 5;
        int threadNum = all / size + 1;

        for (int i = 0; i < threadNum; i++) {
            def  parm=[:]
            //分批查询
            parm.offset = i*size
            parm.max = size
            //用 paramMap 去分页查询数据库
            def   c1=SmsRecord.createCriteria()
            def newList = c1.list(parm, {
                eq('sendResult', "success")
            })
            if(newList.size() >0){
                def map=[:]
                newList.each {
                    def resultMsg=""
                    def sendStatus="0"
                    if(it.sendResult == "success"){
                        resultMsg=Constants.smsStatusMapping.get(sendStatus)
                        def  serialNumber=""
                        def  mobile=""
                        def  sendDateUtcStr=""
                        def  reportDateUtcStr=""
                        def messageContent=""
                        def templateId=""
                        def sendResult=""
                        serialNumber=it.serialNumber
                        mobile=it.mobile
                        messageContent=it.messageContent
                        templateId=it.templateId
                        sendResult=it.sendResult
                        if(it.sendDate){
                            def  sendDate=it.sendDate
                            String  sendDateStr=TimeUtils.dateToString(sendDate,"yyyy-MM-dd HH:mm:ss")
                            sendDateUtcStr=DateTime.parse(sendDateStr,DateTimeFormat.forPattern("yyyy-MM-dd HH:mm:ss")).toString()
                        }
                        if(it.reportDate){
                            def  reportDate=it.reportDate
                            String  reportDateStr=TimeUtils.dateToString(reportDate,"yyyy-MM-dd HH:mm:ss")
                            reportDateUtcStr=DateTime.parse(reportDateStr,DateTimeFormat.forPattern("yyyy-MM-dd HH:mm:ss")).toString()

                        }
                        def  eventMap=[c_serial_nimber:serialNumber,c_message_content:messageContent,c_template_id:templateId,c_send_time:sendDateUtcStr,c_report_time:reportDateUtcStr,c_send_result:sendResult,c_result_code:sendStatus,c_result_msg:resultMsg,campagin:""]
                        log.info("${it.id} serialNumber：${serialNumber} mobile：${mobile} BatchAddMap:${eventMap}")
                        def key=serialNumber+mobile
                        map[key]=eventMap
                    }
                }
                if(map.values().size() >0){
                    //调用批量添加事件api
                    def batchEventMap=[events:map.values(),commonProps:[event:"c_sms_send"]]
                    def batchEventResult = clApiService.batchpushCustomerEvent(batchEventMap)
                    log.info("AddEventMap:${batchEventMap} eventJobResult:${batchEventResult as JSON}")
                    map.clear()
                }

            }

        }
       println("---------BatchAddEventJobOver-----")




    }
}
