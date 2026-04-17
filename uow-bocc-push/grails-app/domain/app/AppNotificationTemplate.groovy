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
        table 'bocc_app_notification_template'
    }

    static transients = ['parsedPluginInfo', 'parsedExtras']

    static constraints = {
        templateId nullable: false
        channelId nullable: false
        name nullable: false, blank: false
        type nullable: false, blank: false
        pluginInfo nullable: false, blank: false
    }

    String pushType() {
        parsedPluginInfo?.pushType
    }

    String pushMenu() {
        parsedPluginInfo?.pushMenu
    }

    String notificationMenu() {
        parsedPluginInfo?.notificationMenu
    }

    String notificationAccount() {
        parsedPluginInfo?.notificationAccount
    }

    String businessId() {
        parsedExtras?.id ? parsedExtras?.id : parsedExtras?.ID
    }

    String icon() {
        parsedExtras?.icon
    }
}
