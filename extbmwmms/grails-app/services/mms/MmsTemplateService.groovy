package mms


import common.DateUtil
import common.SerialNumberUtils
import grails.converters.JSON
import grails.gorm.transactions.Transactional
import org.hibernate.SQLQuery
import org.springframework.beans.factory.annotation.Value

@Transactional
class MmsTemplateService {
    def mmsWemediaService
    def commonService
    def sessionFactory
    def nativeSqlService
    def mmsFlowService
    def mmsRechargeService
    def redisService
    def dmhubService
    def dmhubTokenService

    def tenantHelper
    def nativeInsertService

    def ums86SendMmsService

    @Value('${mmsEventBase.name}')
    def mmsEventBase
    @Value('${mmsClicked.name}')
    def mmsClicked

    /*def save(it){
        def url = ""
        if(it.meta.url){
            url = it.meta.url
        }
        def xmlString = commonService.dealWithContent(it.content,it.channelType,it.sign,url)
        log.info("xmlString is ${xmlString}")
        def mmsId = mmsWemediaService.postMessage(xmlString,it.tenantId)

//        if(!validateMmsId(mmsId,it.tenantId)){
//            return RespUtils.errMsg(ErrorCode.GENERAL_ERROR, "mmsId exists")
//        }

        def mmsTemplate = new MmsTemplate();
        mmsTemplate.tenantId = it.tenantId
        mmsTemplate.name = it.name
        mmsTemplate.content = it.content
        mmsTemplate.mmsId = mmsId as Long
        mmsTemplate.status = it.status
        mmsTemplate.type = it.type
        mmsTemplate.meta = it.meta
        mmsTemplate.sign = it.sign
        mmsTemplate.groupId = 0
        mmsTemplate.campaignUuid = it.campaignUuid
        mmsTemplate.createId = it.createId
        mmsTemplate.createName = it.createName
        mmsTemplate.save(flush:true)
        return mmsTemplate
    }*/


    /*模板保存*/

    @Transactional
    def save(it) {
        def res = [:]
        def templateMappings = []
        def mmsTemplate = new MmsTemplate();
        mmsTemplate.tenantId = it.tenantId
        mmsTemplate.name = it.name
        mmsTemplate.content = it.content
        mmsTemplate.mmsId = it.templateId as Long
        mmsTemplate.status = it.status
        mmsTemplate.type = it.type
        mmsTemplate.meta = it.meta
        mmsTemplate.sign = it.sign
        mmsTemplate.groupId = 0
        mmsTemplate.campaignUuid = it.campaignUuid
        mmsTemplate.createId = it.createId
        mmsTemplate.createName = it.createName
        mmsTemplate.templateId = it.templateId
        mmsTemplate.url = it.url
        mmsTemplate.save(flush: true)

        it.template.each {
            row ->
                def templateMapping = new TemplateMapping()
                templateMapping.tenantId = it.tenantId
                templateMapping.templateId = it.templateId
                templateMapping.label = row.label
                templateMapping.mmsKey = row.mmsKey
                templateMapping.defaultValue = row.defaultValue
                templateMapping.uowTemplateId = mmsTemplate.id
                templateMapping.save(flush: true)
                templateMappings.add(templateMapping)
        }
        res.mmsTemplate = mmsTemplate
        res.template = templateMappings
        return res
    }

    def update(data, id) {

        def list = []
        def map = [:]

        MmsTemplate mmsTemplate = MmsTemplate.findById(id as Long)
        mmsTemplate.name = data.name
        mmsTemplate.content = data.content
        mmsTemplate.mmsId = data.templateId as Long
        mmsTemplate.status = data.status
        mmsTemplate.type = data.type
        mmsTemplate.meta = data.meta
        mmsTemplate.sign = data.sign
        mmsTemplate.campaignUuid = data.campaignUuid
        mmsTemplate.templateId = data.templateId
        mmsTemplate.url = data.url
        mmsTemplate.save(flush: true)

        List<TemplateMapping> templateMappings = TemplateMapping.findAllByUowTemplateId(id)
        templateMappings.each {
            it.delete(flush: true)
        }

        map.name = data.name
        map.sign = data.sign
        map.campaignUuid = data.campaignUuid
        map.type = data.type
        map.content = data.content
        map.template = list
        map.templateId = data.templateId
        map.meta = data.meta
        map.status = data.status
        map.url = data.url

        data.template.each {
            def templateMapping = new TemplateMapping()
            templateMapping.tenantId = data.tenantId
            templateMapping.templateId = data.templateId
            templateMapping.label = it.label
            templateMapping.mmsKey = it.mmsKey
            templateMapping.defaultValue = it.defaultValue
            templateMapping.uowTemplateId = id
            templateMapping.save(flush: true)
            list << templateMapping
        }

        return map

    }

    def get(id, tenantId) {
        def sql = """
            select 
                id,
                tenant_id,
                name,
				content,
                sign,
                mms_id,
                status,
				type,
				campaign_uuid,
                meta,
                url
            from 
                mms_template 
            where tenant_id = :tenantId and id in (${id})
		"""
        SQLQuery query = createSqlQuery(sql)
        query.setParameter("tenantId", tenantId)
        def data = query.list()
        def list = []
        data.each {
            def map = [:]
            def templateMapping = TemplateMapping.findAllByUowTemplateId(id)
            map['id'] = it[0]
            map['tenantId'] = it[1]
            map['name'] = it[2]
            map['content'] = it[3]
            map['sign'] = it[4]
            map['mmsId'] = it[5]
            map['status'] = it[6]
            map['type'] = it[7]
            map['campaignUuid'] = it[8]
            map['meta'] = it[9]
            map['templateId'] = id
            map['url'] = it[10]
            map['template'] = templateMapping
            list << map
        }
        return list
    }

    def list(page, row, q, groupId, tenantId, status) {
        def offset = (page - 1) * row
        def andName = ""
        if (q) {
//            andName = " and (name like '%${q}%' or content like '%${q}%')"
            andName = " and (name like :q1 or content like :q2)"
        }
        def andGroup = ""
        if (groupId != "-1") {
//            andGroup = " and group_id = ${groupId}"
            andGroup = " and group_id = :groupId"
        }

        def andStatus = ""
        if (status) {
//            andStatus = " and status = '${status}'"
            andStatus = " and status = :status"
        }
        def sql = """
            select id,tenant_id,version,name,sign,content,mms_id,status,type,meta,campaign_uuid,create_id,create_name,date_created,last_updated,group_id,template_id,url  
                from 
                mms_template 
            where tenant_id = :tenantId
                  ${andGroup}
				  ${andName}
                  ${andStatus}
			order by last_updated desc
            limit $offset, $row
        """
        SQLQuery query = nativeSqlService.createSqlQuery(sql, MmsTemplate.class)
//        query.setParameter("groupId", groupId)
        query.setParameter("tenantId", tenantId)
        if (groupId != "-1") {
            query.setParameter("groupId", groupId)
        }
        if (status) {
            query.setParameter("status", status)
        }
        if (q) {
            query.setParameter("q1", "%${q}%".toString())
            query.setParameter("q2", "%${q}%".toString())
        }
        def data = query.list()
        def list = []
        data.each {
            def demo = [:]
            def templateMapping = TemplateMapping.findAllByUowTemplateId(it.id)
            demo.id = it.id
            demo.dateCreated = it.dateCreated
            demo.meta = it.meta
            demo.sign = it.sign
            demo.groupId = it.groupId
            demo.lastUpdated = it.lastUpdated
            demo.content = it.content
            demo.templateId = it.templateId
            demo.mmsId = it.mmsId
            demo.tenantId = it.tenantId
            demo.name = it.name
            demo.createName = it.createName
            demo.type = it.type
            demo.createId = it.createId
            demo.status = it.status
            demo.campaignUuid = it.campaignUuid
            demo.url = it.url
            demo.template = templateMapping
            list << demo
        }
        def res = [rows: list]
        SQLQuery countSql = createSqlQuery("select count(*) from mms_template where tenant_id = :tenantId${andName}${andGroup}")
//        countSql.setParameter("groupId", groupId)
        countSql.setParameter("tenantId", tenantId)
        if (groupId != "-1") {
            countSql.setParameter("groupId", groupId)
        }
        if (q) {
            countSql.setParameter("q1", "%${q}%".toString())
            countSql.setParameter("q2", "%${q}%".toString())
        }
        int count = countSql.list()?.getAt(0) ?: 0
        res['records'] = count

        return res

    }

    def delete(id) {
        MmsTemplate mmsTemplate = MmsTemplate.findById(id as Long)
        mmsTemplate.delete(flush: true)
        List<TemplateMapping> templateMappings = TemplateMapping.findAllByUowTemplateId(id)
        templateMappings.each {
            it.delete(flush: true)
        }
        def res = [code: 'success', id: id]
        return res
    }

    def getMassSend(id, tenantId) {
        def sql = """
            select 
                id,
                tenant_id,
                template_id,
				batch_id,
                status,
                scheduled_date,
                send_date,
				list_id,
				send_count,
                delivered_count,
                meta
            from 
                mms_mass_send 
            where tenant_id = :tenantId and template_id in (:ids)
		"""
        SQLQuery query = createSqlQuery(sql)
        query.setParameter("tenantId", tenantId)
        query.setParameterList("ids", id.split(","));
        def data = query.list()
//        log.info("data is:${data}")
        def list = []
        data.each {
            def map = [:]
            map['id'] = it[0]
            map['tenantId'] = it[1]
            map['templateId'] = it[2]
            map['batchId'] = it[3]
            map['status'] = it[4]
            map['scheduledDate'] = it[5]
            map['sentDate'] = it[6]
            map['listId'] = it[7]
            map['sendCount'] = it[8]
            map['deliveredCount'] = it[9]
            map['meta'] = it[10]
            list << map
        }
        return list
    }

    /*def singleSend(type,data){
        def phone = data.mobile.toString()
        def mmsId = data.mmsId
        def tenantId = data.tenantId as Integer
        def templateId = data.templateId

        def url = ""
        MmsTemplate mmsTemplate = MmsTemplate.findById(templateId)
        if(!mmsTemplate){
            log.info("no template exits")
            return
        }

        def meta = new JsonSlurper().parseText(mmsTemplate.meta)
        if(meta.url){
            def event = mmsEventBase + mmsClicked
            url = commonService.getShortUrl(meta.url,event,tenantId,data.customerId,mmsTemplate.id,mmsTemplate.name)
        }

        def messageId = mmsWemediaService.sendMmsPerson(phone,mmsId,tenantId,url)

        def messageBody = [
                type:type,
                tenantId:tenantId,
                mmsName:data.mmsName,
                templateId:templateId,
                phone:phone,
                messageId:messageId,
                status:"sending",
                campaignUuid:mmsTemplate.campaignUuid
        ]

        if(type == "customer"){
            messageBody.customerId = data.customerId
        }

        def key = "mmsrecharge_${tenantId}"
        def preCount = mmsRechargeService.getRemainCount(tenantId) as Long
        def nowCount = preCount - 1
        redisService.withRedis { jedis ->
            jedis.set(key, nowCount.toString())
            log.info("now count is ${jedis.get(key)}")
        }

        def monthValue = DateUtil.DateToMonthString()
        def hql = "update month_data set count=count+1,single_count=single_count+1 where tenant_id=${tenantId} and stat_value='${monthValue}'"
        def q = nativeSqlService.createSqlQuery(hql)
        q.executeUpdate()

        def sendLog = mmsFlowService.save(messageBody)
        //添加发送事件
//        dmhubService.addEvent("send",messageBody,type)
        return sendLog
    }*/

    /*发送彩信*/

    def singleSend(type, data) {
        def phone = data.mobile.toString()
        def tenantId = data.tenantId as Integer
        def customerId = data.customerId
        def serialNumber = SerialNumberUtils.getSerialNumber()

        MmsTemplate mmsTemplate = MmsTemplate.findById(data.id)
        if (!mmsTemplate) {
            log.info("no template exits")
            return
        }
        def messageBody = [
                type        : type,
                tenantId    : tenantId,
                mmsName     : data.mmsName,
                templateId  : data.id,
                phone       : phone,
                messageId   : serialNumber,
                status      : "sending",
                campaignUuid: mmsTemplate.campaignUuid
        ]
        if (type == "customer") {
            messageBody.customerId = data.customerId
        }
        List<TemplateMapping> templateMappings = TemplateMapping.findAllByUowTemplateId(data.id)

        if (!templateMappings) {
            def res = ums86SendMmsService.um86SendMms(mmsTemplate, null, serialNumber, phone, null)
            if (!res || !res.ok) {
                log.info("=== MMS failed to send：${res as JSON} ===")
                return res
            }
            dmhubService.addEvent("send", messageBody, "single")
            return mmsreCharge(messageBody)
        } else {
            def dynamicData = ums86SendMmsService.ums86DynamicData(tenantId, data.id, phone, customerId, templateMappings)
            if (mmsTemplate.url) {
                dynamicData = ums86SendMmsService.addUrl(dynamicData, mmsTemplate.url, tenantId, customerId, data.id, mmsTemplate.name, mmsTemplate.campaignUuid)
            }
            def res = ums86SendMmsService.um86SendMms(mmsTemplate, dynamicData, serialNumber, null, null)
            if (!res || !res.ok) {
                log.info("=== MMS failed to send：${res as JSON} ===")
                return res
            }
            dmhubService.addEvent("send", messageBody, "single")
            return mmsreCharge(messageBody)
        }
    }

    def mmsreCharge(messageBody) {
        def key = "mmsrecharge_${messageBody.tenantId}"
        def preCount = mmsRechargeService.getRemainCount(messageBody.tenantId) as Long
        def nowCount = preCount - 1
        redisService.withRedis { jedis ->
            jedis.set(key, nowCount.toString())
            log.info("now count is ${jedis.get(key)}")
        }

        def monthValue = DateUtil.DateToMonthString()
        def hql = "update month_data set count=count+1,single_count=single_count+1 where tenant_id= :tenantId and stat_value= :monthValue"
        def q = nativeSqlService.createSqlQuery(hql)

        q.setParameter('tenantId', messageBody.tenantId)
        q.setParameter('monthValue', monthValue)
        q.executeUpdate()
        return mmsFlowService.save(messageBody)
    }

    def changeGroup(templateIds, groupId) {
        templateIds.each { it ->
            MmsTemplate mmsTemplate = MmsTemplate.findById(it as Long)
            mmsTemplate.groupId = groupId as Long
            mmsTemplate.save(flush: true)
        }
        def res = [code: "success"]
        res.groupId = groupId
        return res
    }

    private validateMmsId(mmsId, tenantId) {
        MmsTemplate mmsTemplate = MmsTemplate.findByMmsIdAndTenantId(mmsId, tenantId)
        if (mmsTemplate) {
            return false
        }
        return true
    }

    private createSqlQuery(String query) {
        final session = sessionFactory.currentSession
        final sqlQuery = session.createSQLQuery(query)

        log.info "==== create native sql query ===="
        log.info "==== ${query} ===="
        return sqlQuery
    }


}


