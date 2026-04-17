package app

import grails.gorm.MultiTenant

class DmhubSetting implements MultiTenant<DmhubSetting> {

    static constraints = {
    }

    Integer tenantId
    String appId 
    String appSecret 
    Date dateCreated
    Date lastUpdated
}
