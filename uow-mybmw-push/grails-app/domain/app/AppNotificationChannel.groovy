package app

import grails.gorm.MultiTenant

import java.util.concurrent.ConcurrentHashMap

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
    HashMap parsedPluginMeta

    static mapping = {
        table 'mybmw_app_notification_channel'
    }

    static transients = ['parsedPluginMeta']

    static constraints = {
        channelId nullable: false
        name nullable: false, blank: false
        appKey nullable: false, blank: false
        pluginMeta nullable: false, blank: false
    }

    String provider() {
        parsedPluginMeta?.channel?.provider
    }

    def versions() {
        def agentVersions = []

        parsedPluginMeta?.ui?.find { it -> it?.name == "agentVersion" }?.options?.each { it ->
            agentVersions << it.key
        }
        return agentVersions.sort()
    }
}
