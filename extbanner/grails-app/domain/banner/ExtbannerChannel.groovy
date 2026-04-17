package banner

class ExtbannerChannel {

    Integer tenantId
    String name
    String channelId
    String channelType
    String attachInfo

    Integer creatorId = 0
    String creatorName = "我"
    Date dateCreated
    Date lastUpdated

    static constraints = {
    }
}
