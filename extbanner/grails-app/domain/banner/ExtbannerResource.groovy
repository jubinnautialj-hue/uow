package banner

class ExtbannerResource {

    Integer tenantId
    String bannerKey
    String bannerFileTitle
    Integer fileType
    String fileUrl
    String tags
    String lists

    String linkType
    String link

    String campaignUuid
    String materialId

    Integer touchType

    String status
    String publishType
    Date startTime
    Date endTime
    Integer index
    String extra
    String customProperty
    Integer creatorId = 0
    String creatorName = "我"
    Date dateCreated
    Date lastUpdated

    static constraints = {
        index column: 'sort_position'
    }
}