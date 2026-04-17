package app

import grails.gorm.MultiTenant

/**
 * Created by cc on 2020/5/27.
 */
class AppNotificationChannel implements MultiTenant<AppNotificationChannel> {

    Integer tenantId
    Date dateCreated
    Date lastUpdated

    Long channelId
    String name
    String appKey
    String pluginMeta
    Map parsedPluginMeta

    static mapping = {
        table 'mini_program_notification_channel'
    }

    static transients = ['parsedPluginMeta']

    static constraints = {
        channelId nullable: false
        name nullable: false, blank: false
        appKey nullable: false, blank: false
        pluginMeta nullable: false, blank: false
    }

    String tr() {
        parsedPluginMeta?.channel?.provider
    }

    String appId() {
        parsedPluginMeta?.channel?.appId
    }

    String masterSecret() {
        parsedPluginMeta?.channel?.masterSecret
    }
}
