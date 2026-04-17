package app

import grails.gorm.MultiTenant

/**
 * Created by cc on 2020/5/27.
 */
class AppNotificationMassSend implements MultiTenant<AppNotificationMassSend> {

    Integer tenantId
    Date dateCreated
    Date lastUpdated

    Long massSendId
    Long templateId
    Long channelId
    Integer batchId
    Date sentDate
    Integer sentCount = 0
    Integer deliveredCount = 0
    Integer clickedCount = 0
    String info

    static mapping = {
        table 'mini_program_notification_mass_send'
    }
}
