package sms

class SmsTemplate {

    Integer tenantId
    String code
    String text
    String type
    Date dateCreated
    Date lastUpdated
    String signature

    static constraints = {
    }

}
