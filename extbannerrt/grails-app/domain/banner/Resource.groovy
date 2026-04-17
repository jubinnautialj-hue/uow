package banner

class Resource {

    String bannerKey
    Integer tenantId
    String bannerFileTitle
    int fileType
    String fileUrl
    String tags
    String lists
    String internalLink
    String link
    String campaignUuid
    String materialId
    String publishType
    Date startTime
    Date endTime
    int index
    String extra
    String customProperty

    static mapping = {
        table 'extbanner_resource'
        index column: 'sort_position'
    }

}
