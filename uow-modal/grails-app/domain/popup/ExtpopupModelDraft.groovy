package popup

class ExtpopupModelDraft {
    Integer id
    Integer tenantId
    Long channelId
    String bannerKey
    Integer mode
    String name
    String status
    Integer fileCount
    String size
    Integer groupId
    Integer creatorId = 0
    String creatorName = "我"
    Date dateCreated
    Date lastUpdated
    //CMC Channel ID
    String mzCm
    String type

    static constraints = {
    }
}
