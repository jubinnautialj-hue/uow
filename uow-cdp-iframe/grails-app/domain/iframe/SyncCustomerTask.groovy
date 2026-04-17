package iframe

class SyncCustomerTask {
    Integer tenantId

    Long listId

    String path
    String segmentId
    Integer segmentCount
    Integer segmentIdx
    Integer segmentRow
    Integer uowIdx
    Integer uowCount
    Integer type
    String remark
    String status
    Date dateCreated
    Date lastUpdated
    Date startTimeOfConsumption
    String sourcePath

    static constraIntegers = {
    }
}
