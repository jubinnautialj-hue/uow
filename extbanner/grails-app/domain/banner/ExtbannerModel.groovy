package banner

class ExtbannerModel {
    Integer tenantId
    Long channelId
    String bannerKey
    String type
    String name
    String cmcChannelId
    String status
    Integer fileCount
    String size
    Integer groupId
    Integer creatorId = 0
    String creatorName = "我"
    Date dateCreated
    Date lastUpdated

    static constraints = {
    }
}
