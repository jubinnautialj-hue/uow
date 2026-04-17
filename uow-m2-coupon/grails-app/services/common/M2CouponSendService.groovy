package common

import app.M2CouponSend
import grails.gorm.transactions.Transactional
import org.joda.time.DateTime

class M2CouponSendService {

    def synchronized save(Integer tenantId, String serialNumber, String copId, String cdmId, String campaignId, String voucherId, Integer num) {
        create(tenantId,serialNumber,copId,cdmId,campaignId,voucherId,num)
    }

    @Transactional
    def create(Integer tenantId, String serialNumber, String copId, String cdmId, String campaignId, String voucherId, Integer num) {
        def today = DateTime.now();
        def task = new M2CouponSend()
        task.tenantId=tenantId
        task.serialNumber=serialNumber
        task.copId=copId
        task.cdmId=cdmId
        task.num=num
        task.campaignId=campaignId
        task.voucherId=voucherId
        task.lastUpdated=today.toDate()
        task.dateCreated=today.toDate()
        task.save(flush: true)
        log.info("saveM2CouponSend: ${task}")
    }
    @Transactional
    def  checkTask(String cdmId,String copId) {
        def couponSend
        try {
            couponSend=M2CouponSend.findByCdmIdAndCopId(cdmId,copId)
        } catch (Exception e) {
            log.error("M2CouponSendFail:" + e.getMessage())
        }
       return couponSend
    }
}
