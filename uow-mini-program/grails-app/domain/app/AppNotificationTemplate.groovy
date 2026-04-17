package app

import grails.gorm.MultiTenant

/**
 * Created by cc on 2020/5/27.
 */
class AppNotificationTemplate implements MultiTenant<AppNotificationTemplate> {

    Integer tenantId
    Date dateCreated
    Date lastUpdated

    Long templateId
    Long channelId
    String name
    String type
    String title
    String content
    String extras
    String pluginInfo
    Boolean trackSource
    Boolean isNotification
    Map parsedPluginInfo
    Map parsedExtras

    static mapping = {
        table 'mini_program_notification_template'
    }

    static transients = ['parsedPluginInfo', 'parsedExtras']

    static constraints = {
        templateId nullable: false
        channelId nullable: false
        name nullable: false, blank: false
        type nullable: false, blank: false
        pluginInfo nullable: false, blank: false
    }

    String path() {
        parsedPluginInfo?.path
    }
}
