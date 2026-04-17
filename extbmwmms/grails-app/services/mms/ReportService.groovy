package mms

import common.DateUtil
import constants.FileUsage
import grails.converters.JSON
import grails.gorm.transactions.Transactional
import groovy.json.JsonSlurper
import org.hibernate.SQLQuery
import org.hibernate.query.NativeQuery
import org.springframework.beans.factory.annotation.Value

import java.text.SimpleDateFormat

@Transactional
class ReportService {
    def mmsWemediaService
    def redisService
    def kafkaProducerService
    def fileService
    def sessionFactory

    @Value('${kafka.updateReport.topic}')
    String updateReportTopic

    @Value('${kafka.tdReport.topic}')
    String tdReportTopic

    @Value('${kafka.uploadFile.topic}')
    String uploadFileTopic


    public static String newline = System.getProperty("line.separator");

    def nativeSqlService

    def getSendReport(key,token){
        redisService.withRedis { jedis ->
//            jedis.set(key, 0.toString())
            while (true){
                def value = jedis.get(key)

                if (value) {
                    value = value as Long
                } else {
                    value = 0
                }

                def res  = mmsWemediaService.getMmsReport(value,token)

                log.info("${key} value is ${value},get delivered report from wemedia:${res}")

                if(!res.result && !res.NewDataSet){
                    break;
                }
                if(res.NewDataSet){
                    Thread.sleep(3000)
                }
                if(res.result){
                    def nextId = res."@nextID" as String
                    jedis.set(key, nextId)
                    def msgBody = [datas:res.result]
                    kafkaProducerService.send(updateReportTopic, "updateReport_${key}_${value}", msgBody)
                }
            }
        }
    }

    def getTdReport(key,token){
        redisService.withRedis { jedis ->
//            jedis.set(key, 0.toString())
            while (true){
                def value = jedis.get(key)
                if (value) {
                    value = value as Long
                } else {
                    value = 0
                }

                def res = mmsWemediaService.getTdReport(value,token)

                log.info("${key} value is ${value},get td report from wemedia:${res}")

                if(!res.result && !res.NewDataSet){
                    break;
                }

                if(res.NewDataSet){
                    Thread.sleep(3000)
                }

                if(res.result){
                    def nextId = res."@nextID" as String
                    jedis.set(key, nextId)
                    def msgBody = [datas:res.result]
                    kafkaProducerService.send(tdReportTopic, "tdReport_${key}_${value}", msgBody)
                }
            }
        }
    }

    def createReportTask(data){
        MmsReportTask mmsReportTask = new MmsReportTask()
        mmsReportTask.type = data.type
        mmsReportTask.sendStatus = "init"
        mmsReportTask.taskContent = data.taskContent
        mmsReportTask.tenantId = data.tenantId
        mmsReportTask.createId = data.createId
        mmsReportTask.createName = data.createName
        mmsReportTask.save(flush:true)
        return mmsReportTask
    }

    def getReportTask(id){
        MmsReportTask mmsReportTask = MmsReportTask.findById(id)
        if(mmsReportTask.sendStatus == "init" && !mmsReportTask.uploadId){
            mmsReportTask.sendStatus = "processing"
            mmsReportTask.save(flush:true)

            def msgBody = [id: id, tenantId: mmsReportTask.tenantId as Integer, taskContent: mmsReportTask.taskContent, type: mmsReportTask.type]
            log.info("MmsReportController getReportTask():${msgBody} ")
            kafkaProducerService.send(uploadFileTopic, "updateReport_${mmsReportTask.id}".toString(), msgBody)
        }

        return mmsReportTask
    }

    def taskList(page,row,tenantId,status,type){
        def offset = (page -1) * row
        def andStatus = ""
        if(status){
            andStatus = " and status = :status"
        }
        def andType = " and type = :type "
        def sql = """
            select id,version,tenant_id,type,send_status,task_content,upload_id,date_created,last_updated,create_id,create_name,file_count  
                from 
                mms_report_task 
            where tenant_id = :tenantId
                  ${andStatus}
                  ${andType}
			order by last_updated desc
            limit $offset, $row
        """
        SQLQuery query = nativeSqlService.createSqlQuery(sql, MmsReportTask.class)

        query.setParameter("tenantId", tenantId)
        query.setParameter("type", type)

        if(status){
            query.setParameter("status", status)
        }
        def data = query.list()
        def res = [rows: data]
        SQLQuery countSql = createSqlQuery("select count(*) from mms_report_task where tenant_id = :tenantId ${andStatus}${andType}")
        countSql.setParameter("tenantId", tenantId)
        int count = countSql.list()?.getAt(0) ?: 0
        res['records'] = count

        return  res
    }

    def uploadProcessing(message){
        def type = message.type
//        def taskContent = message.taskContent
        def taskContent = new JsonSlurper().parseText(message.taskContent)
        log.info("taskContent is ${taskContent} ")
        def uploadType = taskContent.uploadType
        def tenantId = message.tenantId as Integer
        def dateFrom
        def dateTo
//        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss")
//        sdf.setTimeZone(TimeZone.getTimeZone("GMT+8"))
        if(taskContent.dateFrom){
            dateFrom = DateUtil.formatDate(taskContent.dateFrom);
//            dateFrom = sdf.parse(taskContent.dateFrom)
        }
        if(taskContent.dateTo){
            dateTo = DateUtil.formatDate(taskContent.dateTo);
//            dateTo = sdf.parse(taskContent.dateTo)
        }
        def templateId = taskContent.templateId

        if(type == "batch"){
            if(uploadType == "batch"){
                def batchId = taskContent.batchId
                if(batchId){
                    MmsMassSend mmsMassSend = MmsMassSend.findByTenantIdAndBatchId(tenantId,batchId)
                    def mmsName = (new JsonSlurper().parseText(mmsMassSend.meta)).mmsName
                    def reportList = BatchReport.findAllByBatchIdAndTenantId(batchId,tenantId)
                    def uploadId = uploadReport(reportList,tenantId,mmsName,batchId)
                    log.info("mass send ${batchId} uploadId is :${uploadId}")
                    mmsMassSend.uploadId = uploadId as Long
                    mmsMassSend.save(flush:true)
                    def res = [uploadId:uploadId,count:reportList.size()]
                    return res
                }else {
                    def sql = "select id,tenant_id,version,batch_id,message_id,phone,status,customer_id,campaign_uuid,err_code,send_date,date_created,last_updated,template_id from batch_report where tenant_id = :tenantId and date_created between :dateFrom and :dateTo"
                    NativeQuery nativeQuery = nativeSqlService.createSqlQuery(sql, BatchReport.class)
                    nativeQuery.setParameter('tenantId', tenantId)
                    nativeQuery.setParameter('dateFrom', dateFrom)
                    nativeQuery.setParameter('dateTo', dateTo)

                    def reportList = nativeQuery.list()
                    def uploadId = uploadReport(reportList,tenantId,"",dateFrom)

                    def res = [uploadId:uploadId,count:reportList.size()]
                    return res
                }
            }else {
                def sql = "select id,version,date_created,last_updated,tenant_id,customer_id,phone,content,reply_date,td from customer_reply where tenant_id = :tenantId and date_created between :dateFrom and :dateTo"
                NativeQuery nativeQuery = nativeSqlService.createSqlQuery(sql, CustomerReply.class)
                nativeQuery.setParameter('tenantId', tenantId)
                nativeQuery.setParameter('dateFrom', dateFrom)
                nativeQuery.setParameter('dateTo', dateTo)
                def reportList = nativeQuery.list()
                def uploadId = uploadReplyReport(reportList,"time",tenantId)
                log.info("customerReply uploadId is ${uploadId}")
                def res = [uploadId:uploadId,count:reportList.size()]
                return res
            }
        }else {
            //拼接sql源头head
            def andStatus = ""
            if(taskContent.status){
                andStatus = " and status = :status "
            }
            def andTemplate = ""
            if(templateId){
                andTemplate = " and template_id = :templateId "
            }
            def sql = "select id,tenant_id,version,batch_id,message_id,phone,status,customer_id,campaign_uuid,err_code,send_date,date_created,last_updated,template_id from batch_report where tenant_id = :tenantId and date_created between :dateFrom and :dateTo"
            sql += andStatus
            sql += andTemplate

            NativeQuery nativeQuery = nativeSqlService.createSqlQuery(sql, BatchReport.class)
            nativeQuery.setParameter('tenantId', tenantId)
            nativeQuery.setParameter('dateFrom', dateFrom)
            nativeQuery.setParameter('dateTo', dateTo)

            if(taskContent.status){
                nativeQuery.setParameter('status', taskContent.status)
            }
            if(templateId){
                nativeQuery.setParameter('templateId', templateId)
            }
            def batchList = nativeQuery.list()

            def sql1 = "select id,tenant_id,version,type,flow_id,customer_id,template_id,phone,message_id,status,campaign_uuid,err_code,send_date,date_created,last_updated from single_send_log where tenant_id = :tenantId and date_created between :dateFrom and :dateTo"
            sql1 += andStatus
            sql1 += andTemplate
            NativeQuery nativeQuery1 = nativeSqlService.createSqlQuery(sql1, SingleSendLog.class)
            nativeQuery1.setParameter('tenantId', tenantId)
            nativeQuery1.setParameter('dateFrom', dateFrom)
            nativeQuery1.setParameter('dateTo', dateTo)
            if(taskContent.status){
                nativeQuery1.setParameter('status', taskContent.status)
            }
            if(templateId){
                nativeQuery1.setParameter('templateId', templateId)
            }


            def singleList = nativeQuery1.list()

            def reportList = batchList.each {it ->
                return [
                        customerId:it.customerId,
                        phone:it.phone,
                        status:it.status,
                        errCode:it.errCode,
                        templateId:it.templateId,
                        dateCreated:it.dateCreated,
                        sendDate:it.sendDate
                ]
            }

            singleList.each {it ->
                reportList.push([customerId:it.customerId,
                                 phone:it.phone,
                                 status:it.status,
                                 errCode:it.errCode,
                                 templateId:it.templateId,
                                 dateCreated:it.dateCreated,
                                 sendDate:it.sendDate])
            }

            def uploadId = uploadCustomerReport(reportList,tenantId)
            log.info("customer uploadId is ${uploadId}")
            def res = [uploadId:uploadId,count:reportList.size()]
            return res

        }
    }

    def uploadCustomerReport(reportList,tenantId){
        def size = reportList.size()
        SimpleDateFormat datetimeFormater = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        StringBuilder builder = new StringBuilder()
        builder.append("客户id").append(",")
        builder.append("手机号码").append(",")
        builder.append("彩信名称").append(",")
        builder.append("发送时间").append(",")
        builder.append("返回时间").append(",")
        builder.append("发送状态").append(",")
        builder.append(newline)

        for(int i=0;i<size;i++){
            def customerId = reportList[i].customerId
            def phone = reportList[i].phone

            def mmsName = getMmsName(reportList[i].templateId,tenantId)

            def sendTime = null
            def returnTime = null

            if(reportList[i].dateCreated){
                reportList[i].dateCreated?.hours += 8
                sendTime = (reportList[i].dateCreated).format("yyyy-MM-dd HH:mm:ss")
            }
            if(reportList[i].sendDate){
                reportList[i].sendDate?.hours += 8
                returnTime = (reportList[i].sendDate).format("yyyy-MM-dd HH:mm:ss")
            }

            def status = "1000"
            if(reportList[i].status == "failed"){
                status = reportList[i].errCode
            }
            if(reportList[i].status == "sending"){
                status = "未返回"
            }

            def line = "=\"${customerId}\",\"${phone}\",\"${mmsName}\",\"${sendTime}\",\"${returnTime}\",\"${status}\","

//            log.info("line is :${line}")
            builder.append(line).append(newline)
        }
        def date = new Date().format('yyyy-MM-dd-HH_mm_ss')
        def bytes = builder.toString().getBytes("GBK")
        def fileName = "mmsReport_customer_${date}.csv"
        def attachment = fileService.upload(fileName,
                new ByteArrayInputStream(bytes),"csv",bytes.size(), FileUsage.EXPORT,tenantId)
//        log.info("attachment is ${attachment as JSON}")
        def uploadId = attachment.id

        return uploadId
    }

    def uploadReplyReport(reportList,month,tenantId){
//        def reportList = BatchReport.findAllByBatchIdAndTenantId(batchId,tenantId)
        def size = reportList.size()

        SimpleDateFormat datetimeFormater = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        StringBuilder builder = new StringBuilder()
        builder.append("客户id").append(",")
        builder.append("手机号码").append(",")
        builder.append("内容").append(",")
        builder.append("时间").append(",")
        builder.append("是否退订").append(",")
        builder.append(newline)

        for(int i=0;i<size;i++){
            def customerId = reportList[i].customerId
            def phone = reportList[i].phone
            def content = reportList[i].content

            reportList[i].replyDate?.hours += 8
            def replyDate = (reportList[i].replyDate).format("yyyy-MM-dd HH:mm:ss")

            def td = 0
            if(content == "TD"){
                td = 1
            }

            def line = "=\"${customerId}\",\"${phone}\",\"${content}\",\"${replyDate}\",\"${td}\","
//            log.info("line is :${line}")
            builder.append(line).append(newline)
        }

        def date = new Date().format('yyyy-MM-dd-HH_mm_ss')
        def bytes = builder.toString().getBytes("GBK")
        def fileName = "customeReply_${month}_${date}.csv"

        def attachment = fileService.upload(fileName,
                new ByteArrayInputStream(bytes),"csv",bytes.size(), FileUsage.EXPORT,tenantId)
        log.info("attachment is ${attachment as JSON}")
        def uploadId = attachment.id

        return uploadId
    }


    def uploadReport(reportList,tenantId,name,batchIdOrMonth){
//        def reportList = BatchReport.findAllByBatchIdAndTenantId(batchId,tenantId)
        def size = reportList.size()

        SimpleDateFormat datetimeFormater = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        StringBuilder builder = new StringBuilder()
        builder.append("发送批次").append(",")
        builder.append("客户id").append(",")
        builder.append("手机号码").append(",")
        builder.append("彩信名称").append(",")
        builder.append("发送时间").append(",")
        builder.append("返回时间").append(",")
        builder.append("发送状态").append(",")
        builder.append(newline)

        for(int i=0;i<size;i++){
            def customerId = reportList[i].customerId
            def phone = reportList[i].phone
            def batch = reportList[i].batchId
            def mmsName = name
            if(name == ""){
                mmsName = getMmsName(reportList[i].templateId,tenantId)
            }

            def sendTime = null
            def returnTime = null

            if(reportList[i].dateCreated){
                reportList[i].dateCreated?.hours += 8
                sendTime = (reportList[i].dateCreated).format("yyyy-MM-dd HH:mm:ss")
            }
            if(reportList[i].sendDate){
                reportList[i].sendDate?.hours += 8
                returnTime = (reportList[i].sendDate).format("yyyy-MM-dd HH:mm:ss")
            }

            def status = "1000"
            if(reportList[i].status == "failed"){
                status = reportList[i].errCode
            }
            if(reportList[i].status == "sending"){
                status = "未返回"
            }

            def line = "\"${batch}\",=\"${customerId}\",\"${phone}\",\"${mmsName}\",\"${sendTime}\",\"${returnTime}\",\"${status}\","

//            log.info("line is :${line}")
            builder.append(line).append(newline)
        }

        def date = new Date().format('yyyy-MM-dd-HH_mm_ss')
        def bytes = builder.toString().getBytes("GBK")
        def fileName = ""
        if(name != ""){
            fileName = "${batchIdOrMonth}_${date}.csv"
        }else {
            fileName = "mmsReport_${batchIdOrMonth}_${date}.csv"
        }
        log.info("文件名称"+fileName);
        def attachment = fileService.upload(fileName,
                new ByteArrayInputStream(bytes),"csv",bytes.size(), FileUsage.EXPORT,tenantId)
//        log.info("attachment is ${attachment as JSON}")
        def uploadId = attachment.id

        return uploadId
    }

    private getMmsName(templateId,tenantId){
        def key = "mmsName:${tenantId}:${templateId}"
        def templateName = ""
        redisService.withRedis { jedis ->
            def value = jedis.get(key)
            if (value) {
                templateName = value
            } else {
                MmsTemplate mmsTemplate = MmsTemplate.findByIdAndTenantId(templateId as Integer,tenantId as Integer)
                templateName  = mmsTemplate.name
                jedis.set(key, templateName,"nx", "ex", 5 * 60)
            }
        }
//        log.info("templateName is ${templateName}")
        return templateName
    }

    private createSqlQuery(String query){
        final session = sessionFactory.currentSession
        final sqlQuery = session.createSQLQuery(query)

        log.info "==== create native sql query ===="
        log.info "==== ${query} ===="
        return sqlQuery
    }

}
