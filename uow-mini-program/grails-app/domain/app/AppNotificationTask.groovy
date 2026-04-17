package app

import grails.gorm.MultiTenant

/**
 * Created by cc on 2020/5/27.
 */
class AppNotificationTask implements MultiTenant<AppNotificationTask> {

    Integer tenantId
    Date dateCreated
    Date lastUpdated

    Long taskId
    Long templateId
    Long channelId
    Integer batchId
    String campaignUuid
    String info
    Date sentDate

    static mapping = {
        table 'mini_program_notification_task'
    }
}
