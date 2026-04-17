package mms

class BatchReport {

    Integer tenantId

    String batchId
    String messageId
    String phone
    String status
    String customerId
    String campaignUuid
    String templateId
    String errCode
    Date sendDate

    Date dateCreated
    Date lastUpdated

    static constraints = {
    }
}
