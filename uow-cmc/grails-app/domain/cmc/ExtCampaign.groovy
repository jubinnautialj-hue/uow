package cmc

import grails.gorm.MultiTenant

class ExtCampaign implements MultiTenant<ExtCampaign> {


    Integer version
    Integer tenantId
    Integer marketingCampaignId
    String uuid
    String cCreateBusinessGroup
    String cChuangjbumen
    String cCreateBusinessTeam
    String cCentralRegion
    String cCampaignYear
    String cCampaignBusinessSector
    String cCampaignBusinessLine
    String cNameCn
    String cNameEn
    String cCmcCoupon
    String couponId
    String couponDescription
    String cCampaignCmcStatus
    Date cCmcCreateTime
    Date cCmcUpdateTime
    Date dateStart
    Date dateFinish
    String cCreateSystem
    String cCar
    String cUowTargetGroup
    String cCampaignProperty
    String cCampaignPhase
    String cCampaignAttribute
    String cCampaignTag
    String cCampaignMediaChannel
    String cCampaignObjective
    String cCampaignDescription
    String cCampaignCmcUrl
    String requestBody
    Date dateCreated
    Date lastUpdated
    static constraints = {
    }
    static mapping = {
        table 'ext_campaign'
    }
}
