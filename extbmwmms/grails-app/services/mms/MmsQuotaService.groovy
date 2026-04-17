package mms

import grails.gorm.transactions.Transactional

@Transactional
class MmsQuotaService {

    def tenantHelper
    def mmsRechargeService
    def dmhubInternalService
    def setting(data,tenantId){
        def enabled = data.enabled
        NotifySetting notifySetting = NotifySetting.findByTypeAndTenantId("mms",tenantId as Integer)
        if(!notifySetting){
            notifySetting = new NotifySetting()
            notifySetting.tenantId = tenantId as Integer
            notifySetting.enabled = enabled
            notifySetting.threshold = data.threshold
            notifySetting.mobile = data.mobile
            notifySetting.type = "mms"
            notifySetting.isSend = false
            notifySetting.save(flush:true)
            return notifySetting
        }else {
            notifySetting.enabled = enabled
            if(enabled){
                notifySetting.threshold = data.threshold
                notifySetting.mobile = data.mobile
            }
            notifySetting.isSend = false
            notifySetting.save(flush:true)
            return notifySetting
        }
    }

    def send(NotifySetting data){
        def enabled = data.enabled
        def isSend = data.isSend
        if(enabled && !isSend){
            def tenantId = (data.tenantId) as Integer
            def threshold = data.threshold
            def mobile = data.mobile
            def  count = mmsRechargeService.getRemainCount(tenantId) as Long
            log.info("now count is ${count},threshold is ${threshold}")
            if(count < threshold){
                //发送短信
                def templateName = "quota_threshold_exceed"
                def mobiles = [mobile]
                def vars = [
                        resourceType:"彩信",
                        threshold:threshold
                ]
                dmhubInternalService.sendSystemMessage(templateName,mobiles,vars,tenantId)
                data.isSend = true
                data.save(flush:true)
            }
        }
    }
}
