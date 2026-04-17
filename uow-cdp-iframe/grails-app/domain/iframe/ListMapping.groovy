package iframe

class ListMapping {
    Integer tenantId
    Date dateCreated
    Date lastUpdated

    Long listId
    String segmentId
    Integer type
    String segmentStatus
    String groupStatus
    Date calculateTime

    static constraints = {
    }
    static mapping = {
        table 'cdp_list_mapping'
    }
}
