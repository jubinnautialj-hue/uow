package consumer

import com.convertlab.cd.kafka.KafkaConsumerManager
import common.DateUtil
import grails.converters.JSON
import groovy.json.JsonSlurper
import mms.MonthData
import org.hibernate.query.NativeQuery
import org.springframework.beans.factory.annotation.Value

class MmsTdReportService extends KafkaConsumerManager {

    @Value('${kafkaServer.bootstrap.servers}')
    String bootstrapServers

    @Value('${kafka.tdReport.topic}')
    String topic

    @Value('${kafka.tdReport.groupId}')
    String groupId

    @Value('${kafka.tdReport.numConsumers}')
    Integer numConsumers

    def redisService
    def mmsMassSendService
    def dmhubService
    def mmsCustomerReplyService
    def tenantHelper

    @Override
    void processKafkaMessage(String key, Map message) {
        log.info("MmsReplyReport Service received message: ${message as JSON}")
        def datas = message.datas
        if(datas instanceof Map){
            datas = [message.datas]
        }
        def monthValue = DateUtil.DateToMonthString()
        List list
        tenantHelper.doWithoutTenant {
            list = MonthData.findAllByStatTypeAndStatValue("month",monthValue)
        }
        datas.each{data ->
            list.each {MonthData monthData ->
                def tenantId = (monthData.tenantId) as Integer
                def messageBody = mmsMassSendService.updateTdMessage(data,tenantId)
                if( messageBody != null && messageBody.customerId){
                    log.info("mmsReplyReport batch messageBody is ${messageBody}")
                    def reply = mmsCustomerReplyService.save(messageBody)
                    def text = messageBody.text
                    if(text == "TD" || text == "td" || text == "tD" || text == "Td"){
                        messageBody.sendDate = reply.replyDate
                        dmhubService.addEvent("unsubscribe",messageBody,messageBody.type)
                    }
                }
            }
        }
    }
}
