package mms

import common.DateUtil
import grails.converters.JSON
import grails.gorm.transactions.Transactional
import groovy.json.JsonSlurper
import org.hibernate.SQLQuery
import org.hibernate.query.NativeQuery

@Transactional
class MmsMonthDataService {

    def nativeInsertService
    def tenantHelper
    def nativeSqlService
    def sessionFactory
    def reportService
    def mmsRechargeService
    def redisService

    final static def STAT_TYPE_MONTH = "month"

    def update(type){

//        def time =  DateUtil.getYesterday()
        def time =  DateUtil.getToday()
//        log.info("time is ${time}")
        def batchCountObj = getBatchCount(time,type)
        def singleCountObj = getSingleCount(time,type)
        def totalCountObj = [:]


        batchCountObj.each{tenantId,count->
            if (singleCountObj.get(tenantId)){
                totalCountObj[tenantId] = batchCountObj[tenantId] + singleCountObj[tenantId]
            }else{
                totalCountObj[tenantId] = batchCountObj[tenantId]
            }
        }
        singleCountObj.each {tenantId,count->
            if (!totalCountObj.get(tenantId)){
                totalCountObj[tenantId] = singleCountObj[tenantId]
            }
        }

        log.info("totalCountObj is :${totalCountObj}")

        def monthValue = DateUtil.DateToMonthString()
        totalCountObj.each {tenantId,count->
            def statistics = MonthData.findByTenantIdAndStatTypeAndStatValue(tenantId as Integer, STAT_TYPE_MONTH, monthValue)
            if (!statistics){
                statistics = new MonthData()
                statistics.tenantId = tenantId as Integer
                statistics.statType = STAT_TYPE_MONTH
                statistics.statValue = monthValue
                statistics.count = 0
                statistics.singleCount = 0
                statistics.batchCount = 0
                statistics.deliveredCount = 0
                statistics.batchDeliveredCount = 0
                statistics.singleDeliveredCount = 0
                statistics.failedCount = 0
            }
            if(type == "total"){
                statistics.count = count as Long
                if(batchCountObj[tenantId]){
                    statistics.batchCount = batchCountObj[tenantId] as Long
                }
                if(singleCountObj[tenantId]){
                    statistics.singleCount = singleCountObj[tenantId] as Long
                }
            }else {
                statistics.deliveredCount = count as Long
                if(batchCountObj[tenantId]){
                    statistics.batchDeliveredCount = batchCountObj[tenantId] as Long
                }
                if(singleCountObj[tenantId]){
                    statistics.singleDeliveredCount = singleCountObj[tenantId] as Long
                }
            }
            statistics.save(flush:true)
        }
    }

    def updateFailedCount(tenantId,count){
        def monthValue = DateUtil.DateToMonthString()
        def hql = "update month_data set failed_count=failed_count+ :count where tenant_id= :tenantId and stat_value= :monthValue"
        def q = nativeSqlService.createSqlQuery(hql)
        q.setParameter("count",count)
        q.setParameter("tenantId",tenantId)
        q.setParameter("monthValue",monthValue)
        q.executeUpdate()

        def key = "mmsrecharge_${tenantId}"
        def  preCount = mmsRechargeService.getRemainCount(tenantId) as Long
        def  nowCount = preCount + (count as Long)
        redisService.withRedis { jedis ->
            jedis.set(key, nowCount.toString())
        }
    }

    def upload(){
        def monthValue = DateUtil.DateToMonthString()
        List list = MonthData.findAllByStatTypeAndStatValue("month",monthValue)
        list.each {MonthData monthData ->
            def uploadId = uploadBatchReport(monthData)
            def replyUploadId = uploadCustomerReply(monthData)
            monthData.uploadId = uploadId as Long
            monthData.replyUploadId = replyUploadId as Long
            monthData.save(flush:true)
        }
    }

    private uploadBatchReport(MonthData monthData){
        def tenantId = (monthData.tenantId) as Integer
        def time =  DateUtil.getToday()
        def sql = "select br.*,ms.meta from batch_report br left join mms_mass_send ms" +
                " on br.tenant_id=ms.tenant_id and br.batch_id=ms.batch_id" +
                " where date_format(br.date_created, '%Y%m' ) = date_format( :time , '%Y%m' )" +
                " and br.tenant_id = :tenantId"
        NativeQuery nativeQuery = nativeSqlService.createSqlQuery(sql)

        nativeQuery.setParameter('time', time)
        nativeQuery.setParameter('tenantId', tenantId)
        def reportList = nativeQuery.list()
        def meaasgeBody
        def resultList = []
        reportList.each {it ->
            def mmsName = ""
            if(it[13]){
                mmsName = (new JsonSlurper().parseText(it[13])).mmsName
            }
            meaasgeBody = [:]
            meaasgeBody.batchId = it[3]
            meaasgeBody.phone = it[5]
            meaasgeBody.customerId = it[7]
            meaasgeBody.mmsName = mmsName
            meaasgeBody.dateCreated = it[11]
            meaasgeBody.sendDate = it[10]
            meaasgeBody.status = it[6]
            resultList.push(meaasgeBody)
        }
//            log.info("reportList is :${resultList as JSON}")
        def uploadId = reportService.uploadReport(resultList,tenantId,"",monthData.statValue)
        log.info("month uploadId is ${uploadId}")
        return uploadId
    }

    def uploadCustomerReply(MonthData monthData){
        def tenantId = (monthData.tenantId) as Integer
        def time =  DateUtil.getToday()
        def sql = "select id,version,date_created,last_updated,tenant_id,customer_id,phone,content,reply_date,td from customer_reply where date_format( reply_date, '%Y%m' ) = date_format( :time , '%Y%m' ) and tenant_id = :tenantId"
        NativeQuery nativeQuery = nativeSqlService.createSqlQuery(sql,CustomerReply)
        nativeQuery.setParameter('tenantId', tenantId)
        nativeQuery.setParameter('time', time)


        def reportList = nativeQuery.list()
        def uploadId = reportService.uploadReplyReport(reportList,monthData.statValue,tenantId)
        log.info("month customerReply uploadId is ${uploadId}")
        return uploadId

    }

    private getBatchCount(time,type){
        def sql = "select distinct(tenant_id) from mms_mass_send where date_format( date_created, '%Y%m' ) = date_format( :time , '%Y%m' )"
        NativeQuery nativeQuery = nativeSqlService.createSqlQuery(sql)
        nativeQuery.setParameter('time', time)

        def list = nativeQuery.list()
        log.info("list is :${list}")
        def result = [:]
        if(list.size() > 0){
            list.each {it ->
                def sql1 = ""
                if(type == "total"){
                    sql1 = "select sum(send_count) from mms_mass_send where date_format( send_date, '%Y%m' ) = date_format( '${time}' , '%Y%m' ) and tenant_id = :tenantId and status = :status"
                }else {
                    sql1 = "select sum(delivered_count) from mms_mass_send where date_format( send_date, '%Y%m' ) = date_format( '${time}' , '%Y%m' ) and tenant_id = :tenantId and status = :status"
                }
                SQLQuery countSql = createSqlQuery(sql1)
                countSql.setParameter("tenantId", it as Long)
                countSql.setParameter("status", "success")
                def count = countSql.list()?.getAt(0) ?: 0
                result[it] = count
            }
        }
        log.info("type is :${type},getBatchCount is :${result}")
        return result
    }

    private getSingleCount(time,type){
        def sql = "select distinct(tenant_id) from single_send_log where date_format( date_created, '%Y%m' ) = date_format( :time , '%Y%m' )"
        NativeQuery nativeQuery = nativeSqlService.createSqlQuery(sql)
        nativeQuery.setParameter('time', time)
        def list = nativeQuery.list()
        def result = [:]
        if(list.size() > 0){
            list.each {it ->
                def andStatus = ""
                if(type != "total"){
                    def status = "success"
                    andStatus = " and status = '${status}'"
                }
                def sql1 = "select count(*) from single_send_log where date_format( date_created, '%Y%m' ) = date_format( '${time}' , '%Y%m' ) and tenant_id = :tenantId ${andStatus}"
                SQLQuery countSql = createSqlQuery(sql1)
                countSql.setParameter("tenantId", it as Long)
//                countSql.setParameter("status", "success")
                def count = countSql.list()?.getAt(0) ?: 0
                result[it] = count
            }
        }
        log.info("type is :${type},getSingleCount is :${result}")
        return result

    }

    private createSqlQuery(String query){
        final session = sessionFactory.currentSession
        final sqlQuery = session.createSQLQuery(query)

        log.info "==== create native sql query ===="
        log.info "==== ${query} ===="
        return sqlQuery
    }
}
