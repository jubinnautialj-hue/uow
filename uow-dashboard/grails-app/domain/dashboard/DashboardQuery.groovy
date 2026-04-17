package dashboard

import grails.gorm.MultiTenant

class DashboardQuery implements MultiTenant<DashboardQuery> {

    Integer tenantId

    String name
    String period
    String type
    String queryUrl
    String paramMeta
    String queryMeta
    Map parsedParamMeta
    Map parsedQueryMeta

    long expired = 300l
    boolean isCached = false
    boolean isDefault = false
    boolean isValid = false

    Date dateCreated
    Date lastUpdated

    static constraints = {
        name nullable: false, blank: false
        type nullable: false, blank: false
        queryUrl nullable: false, blank: false
        queryMeta nullable: false, blank: false
    }

    static mapping = {
        table 'dashboard_query'
    }

    static transients = ['parsedParamMeta', 'parsedQueryMeta']
}
