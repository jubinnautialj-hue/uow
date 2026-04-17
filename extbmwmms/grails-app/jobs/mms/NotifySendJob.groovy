package mms

import grails.converters.JSON

class NotifySendJob {

    def mmsQuotaService
    def mmsMonthDataService

	static triggers = {
//        simple name:"NotifySendJob", startDelay: 2000 , repeatInterval: 7000000 //refresh every 6000s
    }

    def execute(){
    	log.info("notifiy send and update month data")
        List list = NotifySetting.findAllByType("mms")
        list.each {it ->
            mmsQuotaService.send(it)
        }
//        mmsMonthDataService.update("total")
    }

}