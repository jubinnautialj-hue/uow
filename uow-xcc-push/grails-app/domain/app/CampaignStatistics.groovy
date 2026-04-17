package app

import grails.gorm.MultiTenant

/**
 * xcc statistics
 * Created by look on 02/03/2021.
 */
class CampaignStatistics implements MultiTenant<CampaignStatistics> {

    Integer tenantId
    Date dateCreated
    Date lastUpdated

    Long templateId

    //DMhub Campaign
    String uuid

    //车辆群组
    Long vinsListId
    String vinsListName
    Long vinsTotal

    //xCC Campaign
    String type
    String title
    String text
    String shortText
    Date visibleFrom
    Date visibleTo
    String status

    //xCC statistics
    Integer downloads
    Integer opens
    Integer actionsTaken
    Integer deletions

    static mapping = {
        table 'xcc_campaign_statistics'
    }
}
