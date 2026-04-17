package mms

class NotifySetting {

    Integer tenantId
    String type
    Boolean enabled
    Integer threshold
    String mobile
    Boolean isSend

    Date dateCreated
    Date lastUpdated

    static constraints = {
    }
}
