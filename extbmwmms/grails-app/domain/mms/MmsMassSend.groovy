package mms

class MmsMassSend {

    Integer tenantId

    Long templateId
    String batchId
    String status
    Date scheduledDate
    Date sendDate
    String listId
    String meta
    Long uploadId
    Long sendCount
    Long deliveredCount
    Long clickCount


    Date dateCreated
    Date lastUpdated

    static constraints = {
    }
}
