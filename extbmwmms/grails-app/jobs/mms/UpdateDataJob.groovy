package mms

import grails.converters.JSON
import org.hibernate.query.NativeQuery
import common.DateUtil
import org.springframework.beans.factory.annotation.Value

class UpdateDataJob {

    @Value('${kafka.uploadFile.topic}')
    String uploadFileTopic


    def mmsMonthDataService
    def tenantHelper
    def nativeSqlService
    def kafkaProducerService

	static triggers = {
//       cron name:"UpdateDataJob", cronExpression: "0 0 5 * * ?"
//        simple name:"UpdateDataJob", startDelay: 2000 , repeatInterval: 6000000
    }

    def execute(){
        mmsMonthDataService.update("total")
        mmsMonthDataService.update("delivered")

//        mmsMonthDataService.upload()

//        def time =  DateUtil.getFourDaysAgo()
//        def list
//        tenantHelper.doWithoutTenant {
//            def sql = "select * from mms_mass_send where send_date > :sendDate and status = 'success'"
//            NativeQuery nativeQuery = nativeSqlService.createSqlQuery(sql, MmsMassSend.class)
//            nativeQuery.setParameter('sendDate', time)
//            list = nativeQuery.list()
//            if(list.size() > 0){
//                log.info("===MassSend list size is: ${list.size()}")
//            }
//            if (!list || list.size() == 0) {
//                return
//            }
//            def msg
//            for(MmsMassSend mass : list){
//                msg = [:]
//                msg += mass.properties
//                msg.id = mass.id
//                kafkaProducerService.send(uploadFileTopic, "updateReport_${mass.id}".toString(), msg)
//            }
//        }
    }

}