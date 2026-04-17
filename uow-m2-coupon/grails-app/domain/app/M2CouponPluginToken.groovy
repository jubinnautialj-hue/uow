package app

import grails.gorm.MultiTenant

class M2CouponPluginToken{
    Integer tenantId
    Date lastUpdated
    Date dateCreated
    String refreshToken

    static mapping = {
        table 'm2_coupon_plugin_token'
    }
}
