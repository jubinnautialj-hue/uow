package mms

import grails.gorm.MultiTenant

class MmsAccount{

    Integer tenantId
    Integer version
    String signature
    String type
    String spCode
    String loginName
    String password
    Date dateCreated
    Date lastUpdated
    
    static constraints = {
    }
}
