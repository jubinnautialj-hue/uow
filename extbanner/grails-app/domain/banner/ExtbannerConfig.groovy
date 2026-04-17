package banner

class ExtbannerConfig {

    Integer tenantId
    Long channelId
    String name
    String value
    Integer creatorId = 0
    String creatorName = "我"
    Date dateCreated
    Date lastUpdated

    static constraints = {
    }
}
