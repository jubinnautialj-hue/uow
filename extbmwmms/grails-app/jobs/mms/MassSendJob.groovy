package mms

import grails.converters.JSON
import org.hibernate.query.NativeQuery

class MassSendJob {

	def tenantHelper
	def nativeSqlService
	def mmsMassSendService

	static triggers = {
        simple name:"MassSendJob", startDelay : 17000, repeatInterval : 15000
    }

    def execute(){
//    	log.info("query scheudled mass send task.")
		Date d = new Date()
		def list

		tenantHelper.doWithoutTenant {
			def sql = "select id,tenant_id,version,template_id,batch_id,status,scheduled_date,send_date,list_id,meta,send_count,delivered_count,click_count,date_created,last_updated,upload_id from mms_mass_send where scheduled_date < :scheduleDate and status = 'ready'"
			NativeQuery nativeQuery = nativeSqlService.createSqlQuery(sql, MmsMassSend.class)
			nativeQuery.setParameter('scheduleDate', d)
			list = nativeQuery.list()
			if(list.size() > 0){
				log.info("===MassSend list: ${list as JSON}")
			}

			if (!list || list.size() == 0) {
				return
			}
			for(MmsMassSend mass : list){
				try{
					mmsMassSendService.sendMass(mass)
				}catch(Exception e){
					log.error "mass send task ${mass as JSON} can not be send due to ${e.getMessage()}."
					mass.status = "failed"
					mass.sendDate = new Date()
					mass.save(flush: true)
				}
			}
		}
		//
    }

}