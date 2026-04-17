package cmc

import grails.gorm.MultiTenant

class ExtCampaignGroup implements MultiTenant<ExtCampaignGroup> {

    Integer version
    Integer marketingCampaignId
    Integer extCampaignId
    String uuid
    String name
    String logic
    String channel
    String uowChannel
    String uowSubchannel
    String uowSubchannelId
    String frequency
    String frequency_description
    Date dateCreated
    Date lastUpdated
    static constraints = {
    }
    static mapping = {
        table 'ext_campaign_group'
    }
}
