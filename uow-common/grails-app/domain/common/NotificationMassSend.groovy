package common


class NotificationMassSend {

    Integer tenantId
    String messageId
    String formUuid
    String formName
    String targetName
    String path
    String pageId
    String openType
    String clFormType
    String clCid
    String action
    Long submitId
    Long customerId
    Date submitDate
    Date dateCreated
    Date lastUpdated
    static constraints = {
    }

    static mapping = {
        table 'voc_notification_mass_send'
    }
}
