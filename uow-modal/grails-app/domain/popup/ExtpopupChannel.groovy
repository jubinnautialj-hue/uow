package popup

class ExtpopupChannel {

    Integer id
    Integer tenantId
    String name
    String channelId
    String attachInfo

    Integer creatorId = 0
    String creatorName = "我"
    Date dateCreated
    Date lastUpdated

    static constraints = {
    }
}
