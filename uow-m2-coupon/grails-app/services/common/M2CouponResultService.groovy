package common

import app.M2CouponResult
import grails.gorm.transactions.Transactional
import org.joda.time.DateTime

class M2CouponResultService {

    def synchronized save(Integer tenantId, String serialNumber, String copId, String cdmId, String campaignId, String voucherId, String code) {
        create(tenantId,serialNumber,copId,cdmId,campaignId,voucherId,code)
    }

    @Transactional
    def create(Integer tenantId, String serialNumber, String copId, String cdmId, String campaignId, String voucherId, String code) {
        def today = DateTime.now();
        def task = new M2CouponResult()
        task.tenantId=tenantId
        task.serialNumber=serialNumber
        task.copId=copId
        task.cdmId=cdmId
        task.campaignId=campaignId
        task.voucherId=voucherId
        task.code=code
        task.lastUpdated=today.toDate()
        task.dateCreated=today.toDate()
        task.save(flush: true)
        log.info("saveM2CouponSend: ${task}")
    }

}
