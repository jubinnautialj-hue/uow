package mms

import common.DateUtil
import grails.converters.JSON
import groovy.json.JsonSlurper
import org.hibernate.query.NativeQuery
import org.springframework.beans.factory.annotation.Value

class MmsTestController {

    @Value('${kafka.uploadFile.topic}')
    String uploadFileTopic

    def mmsMonthDataService
    def reportService
    def currentTenant
    def nativeSqlService
    def redisService
    def tenantHelper
    def kafkaProducerService
    def mmsQuotaService
    def mmsWemediaService
    def commonService
    def mmsFlowService
    def mmsMassSendService

    def getReport(){
        def list
        tenantHelper.doWithoutTenant {
            def sql = "select id,version,name,provider,type,sign,token,date_created,last_updated,is_default from mms_channel"
            NativeQuery nativeQuery = nativeSqlService.createSqlQuery(sql, MmsChannel.class)
            list = nativeQuery.list()
            if(list.size() > 0){
                log.info("===MmsChannel list size is: ${list.size()}")
            }
            if (!list || list.size() == 0) {
                return
            }
            def token
            def deliveredKey
            def tdKey
            for(MmsChannel mmsChannel : list){
                token = mmsChannel.token
                deliveredKey = "mmsDeliveredStartId:channelId:${mmsChannel.id}"
                tdKey = "mmsTdStartId:channelId:${mmsChannel.id}"
                reportService.getSendReport(deliveredKey,token)
                reportService.getTdReport(tdKey,token)
            }
        }
    }

    //测试，获取月发送量，月到达量,type is total/delierved
    def monthData(){
        def type = params.type
        mmsMonthDataService.update(type)
        def res = [code:"success"]
        render res as JSON
    }

    //测试 设置配额
    /*
    {count:34}
    * */
    def setRedis(){
        def tenantId = currentTenant.get()
        def data = request.JSON
        def count = data.count
        def key = "mmsrecharge_${tenantId}"
        redisService.withRedis { jedis ->
            jedis.set(key, count.toString())
        }
        return count
    }

    //测试 设置report开始拉取的点
    def setReportId(){
        def data = request.JSON
        def type = params.type
        def count = data.count
        def key = ""
        if(type == "delivered"){
            key = "mmsDeliveredStartId"
        }else {
            key = "mmsTdStartId"
        }
        redisService.withRedis { jedis ->
            jedis.set(key, count.toString())
        }
        render count
    }

    // 测试，配额不足，发送短信
    def send(){
        List list = NotifySetting.findAllByType("mms")
        log.info("NotifySetting list is ${list as JSON}")
        list.each {it ->
            mmsQuotaService.send(it)
        }
        def res = [code:"success"]
        render res as JSON
    }

    // 测试，获取该端口的剩余数量
    def getRemainCount(){
        render mmsWemediaService.getRemainCount()
    }

    //上传文件 type is month/batch
    def upload(){
        def type = params.type
        log.info(type)
        if(type == "month"){
            mmsMonthDataService.upload()
        }else {
            def time =  DateUtil.getFourDaysAgo()
            def list
            tenantHelper.doWithoutTenant {
                def sql = "select id,tenant_id,version,template_id,batch_id,status,scheduled_date,send_date,list_id,meta,send_count,delivered_count,click_count,date_created,last_updated,upload_id from mms_mass_send where send_date > :sendDate and status = 'success'"
                NativeQuery nativeQuery = nativeSqlService.createSqlQuery(sql, MmsMassSend.class)
                nativeQuery.setParameter('sendDate', time)
                list = nativeQuery.list()
                if(list.size() > 0){
                    log.info("===MassSend list size is: ${list.size()}")
                }
                if (!list || list.size() == 0) {
                    return
                }
                def msg
                for(MmsMassSend mass : list){
                    msg = [:]
                    msg += mass.properties
                    msg.id = mass.id
                    kafkaProducerService.send(uploadFileTopic, "updateReport_${mass.id}".toString(), msg)
                }
            }
        }
    }

    /*def sendMmsPerson(){
        render mmsWemediaService.sendMmsPerson()
    }*/

    /*def test(){
//        commonService.getShortUrl("https://www.mcdonalds.com.cn","click_in_mms",26,"33281624330420224",11,"彩信","M11_674d_t26","cb30242a9b6f4e529f26d05dbd2e9bca","测试更新")
//        def message = [type:"flow", templateId:22, campaignUuid:"", tenantId:26, mobile:18252062352, customerId:714463244592549888, flowId:27963, upstream:"extmms", requestId:10274432069609135]
//        mmsFlowService.send(message)

        def message = [templateId:22, batchId:"M22_4942_t26", phone:"18502565886", status:"sending", customerId:"33281624330420224", tenantId:26, upstream:"extmms", requestId:"6296182577853829"]
        mmsMassSendService.sendMms(message)
    }*/
}
