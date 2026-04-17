package mms

class MmsTemplate {

    Integer tenantId
    String name
    String content
    String sign
    Long mmsId
    String status
    String type
    String meta
    String campaignUuid
    String groupId
    String createId
    String createName

    String templateId
    String url

    Date dateCreated
    Date lastUpdated

    static constraints = {
    }
}
