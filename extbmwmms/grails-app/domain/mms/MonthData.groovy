package mms

class MonthData {

    Integer tenantId
    Long count
    String statType
    String statValue
    Long deliveredCount
    Long batchCount
    Long singleCount
    Long batchDeliveredCount
    Long singleDeliveredCount
    Long failedCount
    Long uploadId
    Long replyUploadId

    Date dateCreated
    Date lastUpdated

    static constraints = {
    }
}
