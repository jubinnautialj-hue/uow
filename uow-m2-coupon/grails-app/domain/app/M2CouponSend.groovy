package app

import grails.gorm.MultiTenant

class M2CouponSend {
    Integer num
    Integer tenantId
    Date dateCreated
    Date lastUpdated
    String copId
    String cdmId
    String serialNumber
    String campaignId
    String voucherId

    static mapping = {
        table 'm2_coupon_send'
    }
}
