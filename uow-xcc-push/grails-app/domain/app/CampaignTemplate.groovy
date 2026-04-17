package app

import grails.gorm.MultiTenant

/**
 * Created by look on 02/03/2021.
 */
class CampaignTemplate implements MultiTenant<CampaignTemplate> {

    static final def CAMPAIGN_STATUS = ['PLANNED', 'ACTIVE', 'DELETED', 'EXPIRED']

    static final def TYPES = ['service', 'contract', 'product']

    static final def COMMAND_TYPES = ['CALL', 'NAVICATE', 'YES', 'NO']

    Integer tenantId
    Date dateCreated
    Date lastUpdated

    //DMhub Campaign
    String uuid
    Integer groupId
    Long creatorId
    String creator

    //车辆群组
    Long vinsListId
    String vinsListName
    String taskId

    //预览图片
    String imgUrl

    //xCC Campaign
    String type
    String title
    String text

    Boolean isCall
    String callValue

    String shortText
    Date visibleFrom
    Date visibleTo
    String status
    Long vinsTotal
    //xCC statistics
    Integer downloads
    Integer opens
    Integer actionsTaken
    Integer deletions

    Integer xccCampaignId
    String imgMeta
    String campaignMeta
    Map parsedCampaignMeta
    Map parsedImageMeta


    String name
    String sendType

    static mapping = {
        table 'xcc_campaign_template'
    }

    static transients = ['parsedImageMeta', 'parsedCampaignMeta']
}
