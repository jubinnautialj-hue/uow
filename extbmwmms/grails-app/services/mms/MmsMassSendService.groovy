package mms

import common.SerialNumberUtils
import grails.converters.JSON
import grails.gorm.transactions.Transactional
import groovy.json.JsonSlurper
import org.hibernate.SQLQuery
import org.springframework.beans.factory.annotation.Value

import java.text.SimpleDateFormat
import java.util.regex.Pattern

class MmsMassSendService {
    @Value('${kafka.getCustomers.topic}')
    String topic

    @Value('${kafka.personSend.topic}')
    String personSendTopic

    @Value('${mmsEventBase.name}')
    def mmsEventBase
    @Value('${mmsClicked.name}')
    def mmsClicked

    def kafkaProducerService
    def tenantHelper
    def mmsWemediaService
    def nativeInsertService
    def sessionFactory
    def redisService
    def mmsRechargeService
    def nativeSqlService
    def mmsMonthDataService
    def commonService
    def ums86SendMmsService
    def dmhubService
    def dataEncapService

    @Transactional
    def save(it){
        def mmsMassSend = new MmsMassSend()
        mmsMassSend.tenantId = it.tenantId
        mmsMassSend.templateId = it.id as Long
        mmsMassSend.batchId = it.batchId
        mmsMassSend.status = "ready"
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss")
        mmsMassSend.scheduledDate = sdf.parse(it.scheduledDate)
        mmsMassSend.sendDate = null
        mmsMassSend.listId = it.listId
        mmsMassSend.meta = it.meta
        mmsMassSend.sendCount = 0 as Long
        mmsMassSend.deliveredCount = 0 as Long
        mmsMassSend.clickCount = 0 as Long
        mmsMassSend.save(flush:true)
        return mmsMassSend
    }

    def sendMass(mass){
        log.info("mass sending for ${mass as JSON}")
        def msgBody = [tenantId: mass.tenantId, id: mass.id,listId:mass.listId]
        kafkaProducerService.send(topic, "${mass.id}_send", msgBody)
        tenantHelper.doWithTenantId(mass.tenantId) {
            mass.status = "sending"
            mass.sendDate = new Date()
            mass.save(flush: true)
        }
    }

    def sendMessage(massSendId,customerDatas,action,total,tenantId) {
        def startTime = System.currentTimeMillis()
        def serialNumber = SerialNumberUtils.getSerialNumber()
        MmsMassSend mmsMassSend
        tenantHelper.doWithTenantId(tenantId){
            mmsMassSend = MmsMassSend.get(massSendId)
        }
        if(!mmsMassSend){
            log.info("MassSend ${massSendId} not found")
            return
        }

        def templateId = mmsMassSend.templateId

        if(action == 'success'){
            tenantHelper.doWithTenantId(tenantId) {
                mmsMassSend['status'] = 'success'
                mmsMassSend['sendCount'] = total as Long
                mmsMassSend.save(flush: true)
            }
            /*def key = "mmsrecharge_${tenantId}"
            def  preCount = mmsRechargeService.getRemainCount(tenantId) as Long
            def  nowCount = preCount - (total as Long)
            redisService.withRedis { jedis ->
                jedis.set(key, nowCount.toString())
            }*/
            mmsMonthDataService.update("total")
            return
        }

        if(!customerDatas){
            return
        }
        MmsTemplate mmsTemplate
        tenantHelper.doWithTenantId(tenantId) {
             mmsTemplate = MmsTemplate.get(templateId as Long)
        }
        if(!mmsTemplate){
            log.info("no template exits")
            return
        }
        List<TemplateMapping> templateMappings
        tenantHelper.doWithTenantId(tenantId) {
            templateMappings = TemplateMapping.findAllByUowTemplateId(templateId as String)
        }
        //组装发送数据
        def sendList = ums86SendMmsService.customerAndMobileMap(customerDatas,mmsMassSend,mmsTemplate,serialNumber,tenantId)
        dataEncapService.sendMms(sendList,tenantId,templateMappings,mmsTemplate,mmsMassSend,serialNumber)
        log.info("=== 群发所需时间: ${(System.currentTimeMillis() - startTime)/1000} s ===")
    }


    def sendPerson(messageBody){
        kafkaProducerService.send(personSendTopic, "${messageBody.customerId}_send_person", messageBody)
    }

    @Transactional
    def sendMms(message){
        def tenantId = message.tenantId as Integer
        MmsTemplate mmsTemplate = MmsTemplate.get(message.templateId as Long)
        def mmsId = mmsTemplate.mmsId

        String mobile = message.phone
        def messageId = message.messageId
        log.info("mobile is ${mobile},mmsId is ${mmsId},tenantId is ${tenantId},messageId is ${messageId}")

        message.mmsName = mmsTemplate.name
        message.campaignUuid = mmsTemplate.campaignUuid
        message.messageId = messageId

        tenantHelper.doWithTenantId(tenantId as Integer){
            nativeInsertService.insertIgnore("batch_report", BatchReport.class, [message])
        }

        return message
    }
    @Transactional
    def updateBatchReport(data){

        def messageId = data.MessageID
        def mobile = data.mobile
        def status = data.statustext
        def messageBody = [:]
        def batchReport =  BatchReport.findByMessageIdAndPhoneAndStatus(messageId,mobile,"sending")
        if(batchReport){
            log.info("batch report is ${batchReport}")
            messageBody.batchId = batchReport.batchId
            messageBody.type = "batch"

            def tenantId = batchReport.tenantId
            def batchId = batchReport.batchId
            MmsMassSend mmsMassSend = MmsMassSend.findByTenantIdAndBatchId(tenantId,batchId)
            if(!mmsMassSend){
                log.info("no mmsMassSend exits")
                return null
            }
            def mmsName = (new JsonSlurper().parseText(mmsMassSend.meta)).mmsName
            messageBody.mmsName = mmsName

        }else {
            batchReport = SingleSendLog.findByMessageIdAndPhoneAndStatus(messageId,mobile,"sending")
            if(!batchReport){
                return null
            }
            log.info("singleSendLog report is ${batchReport}")

            messageBody.type = batchReport.type
            def tenantId = batchReport.tenantId
            def templateId = batchReport.templateId
            MmsTemplate template = MmsTemplate.findByTenantIdAndId(tenantId,templateId)
            if(!template){
                log.info("no template exits")
                return null
            }
            messageBody.mmsName = template.name
        }

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss")
        sdf.setTimeZone(TimeZone.getTimeZone("GMT+8"))
        batchReport.sendDate = sdf.parse(data.inserttime)

        if(status == "1000"){
            batchReport.status = "success"
            batchReport.save(flush: true)
        }else {
            batchReport.status = "failed"
            batchReport.errCode = status
            batchReport.save(flush: true)

//            return null
        }

        messageBody += [
                status:batchReport.status,
                customerId:batchReport.customerId,
                tenantId: batchReport.tenantId,
                campaignUuid: batchReport.campaignUuid,
                sendDate:batchReport.sendDate
        ]


        return messageBody
    }
    @Transactional
    def updateMassSend(tenantId, batchId, count){
        def hql = "update mms_mass_send set delivered_count=delivered_count+ :count where tenant_id= :tenantId and batch_id= :batchId"
        def updateSql = nativeSqlService.createSqlQuery(hql)
        updateSql.setParameter("count",count)
        updateSql.setParameter("tenantId",tenantId)
        updateSql.setParameter("batchId",batchId)
        log.info("MmsMassSendController updateMassSend sql=${hql}")
        q.executeUpdate()
    }
    @Transactional
    def updateTdMessage(data,tenantId){
        def msgContent = data.MsgContent
        def date = data.ReceiveTime
        def messageBody = null

        def customerId = ""
        def phone = data.mobile

        BatchReport batchReport = BatchReport.findByPhoneAndTenantId(phone,tenantId)
        if(batchReport){
            log.info("unsubscribe batch report is ${batchReport}")
            customerId = batchReport.customerId

            messageBody = [
                    type:"batch",
                    customerId : customerId,
                    phone: phone,
//                    batchId: batchReport.batchId,
                    tenantId: tenantId,
                    text:msgContent,
                    sendDate:date
            ]
        }else {
            SingleSendLog flowSendLog = SingleSendLog.findByPhoneAndTenantId(phone,tenantId)
            log.info("unsubscribe singleSendLog is ${flowSendLog}")
            if(!flowSendLog){
                return messageBody
            }
            customerId = flowSendLog.customerId
            tenantId = flowSendLog.tenantId
            messageBody = [
                    type:flowSendLog.type,
                    customerId : customerId,
                    phone: phone,
                    tenantId: tenantId,
                    text:msgContent,
                    sendDate:date
            ]
        }
        return messageBody
    }

    def genarateBatchId() { //发送sendId
        def uuid = java.util.UUID.randomUUID().toString().replace("-", "")
        def shortUrl =uuid.substring(0, 4)
        return shortUrl
    }
    @Transactional
    def cancel(id){
        MmsMassSend massSend = MmsMassSend.findById(id as Long)
        massSend.delete(flush: true)
        def res = [code:'success',id:id]
        return res
    }
    @Transactional
    def list(page,row,q,status,isUpload,tenantId){
        def offset = (page -1) * row
        def andStatus = ""
        if(status){
            andStatus = " and status = :status "
        }
        def andUpload = ""
        if(isUpload){
            andUpload = " and upload_id is not null"
        }

        def sql = """
            select id,tenant_id,version,template_id,batch_id,status,scheduled_date,send_date,list_id,meta,send_count,delivered_count,click_count,date_created,last_updated,upload_id  
                from 
                mms_mass_send 
            where tenant_id = :tenantId
                  ${andStatus}
				  ${andUpload}
			order by send_date desc
            limit :offset, :row
        """
        SQLQuery query = nativeSqlService.createSqlQuery(sql, MmsMassSend.class)
        query.setParameter("tenantId", tenantId)
        //set status according to status param
        if(status){
            query.setParameter("status", status)
        }
        //set 分页参数是否可行
        query.setParameter("offset", offset)
        query.setParameter("row", row)

        def data = query.list()
        def res = [rows: data]

//        查下count
        SQLQuery countSql = createSqlQuery("select count(*) from mms_mass_send where tenant_id = :tenantId ${andStatus}${andUpload}")
        countSql.setParameter("tenantId", tenantId)
        if(status){
            countSql.setParameter("status", status)
        }


        int count = countSql.list()?.getAt(0) ?: 0
        res['records'] = count
        log.info("MmsMassSendController list res:${res} ")
        return res
    }
    @Transactional
    def monthList(){
        return MonthData.list()
    }

    private createSqlQuery(String query){
        final session = sessionFactory.currentSession
        final sqlQuery = session.createSQLQuery(query)

        log.info "==== create native sql query ===="
        log.info "==== ${query} ===="
        return sqlQuery
    }
}


