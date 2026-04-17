package mms

class MmsReportTask {

    Integer tenantId

    String type
    String sendStatus
    String taskContent
    String uploadId
    String createId
    String createName

    Integer fileCount

    Date dateCreated
    Date lastUpdated

    static constraints = {
    }
}
