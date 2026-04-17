package app

import grails.gorm.MultiTenant

class M2CouponResult{
    Integer tenantId
    String serialNumber
    String copId
    String cdmId
    String code
    String campaignId
    String voucherId
    Date lastUpdated
    Date dateCreated

    static mapping = {
        table 'm2_coupon_result'
    }
}
