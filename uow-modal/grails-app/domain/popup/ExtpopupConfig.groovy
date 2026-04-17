package popup

class ExtpopupConfig {

    Integer id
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
