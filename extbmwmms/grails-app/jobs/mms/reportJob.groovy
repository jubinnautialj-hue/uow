package mms

import grails.converters.JSON
import org.hibernate.query.NativeQuery
import org.springframework.beans.factory.annotation.Value

class reportJob {
    def reportService
    def tenantHelper
    def nativeSqlService

    static triggers = {
//        cron name:"reportJob", cronExpression: "0 0 1 * * ?"
//        simple name:"reportJob", startDelay: 2000 , repeatInterval: 2*6000000
    }

    def execute() {
        log.info("get report job start!")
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

}