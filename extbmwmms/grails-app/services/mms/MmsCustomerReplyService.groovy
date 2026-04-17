package mms

import grails.gorm.transactions.Transactional

import java.text.SimpleDateFormat

@Transactional
class MmsCustomerReplyService {

    def tenantHelper
    def redisService
    def nativeInsertService

    def save(data){
        def content = data.text
        def td = false
        if(content == "TD" || content == "td" || content == "tD" || content == "Td"){
            td = true
        }
        def tenantId = data.tenantId as Integer
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss")
        sdf.setTimeZone(TimeZone.getTimeZone("GMT+8"))

        def messageBody = [
                customerId:data.customerId,
                phone:data.phone,
                replyDate:sdf.parse(data.sendDate),
                content:content,
                td:td
        ]

        tenantHelper.doWithTenantId(tenantId){
            nativeInsertService.insertIgnore("customer_reply",CustomerReply.class,[messageBody])
        }
        return messageBody
    }
}
