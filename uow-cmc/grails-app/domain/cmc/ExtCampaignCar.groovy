package cmc

import grails.gorm.MultiTenant

class ExtCampaignCar implements MultiTenant<ExtCampaignCar> {
    Integer version
    Integer marketingCampaignId
    Integer extCampaignId
    String uuid
    String brandCode
    String brandName
    String series
    Date dateCreated
    Date lastUpdated
    static constraints = {
    }
    static mapping = {
        table 'ext_campaign_car'
    }
}
