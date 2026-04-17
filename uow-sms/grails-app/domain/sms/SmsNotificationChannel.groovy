package sms

class SmsNotificationChannel {

    Integer tenantId
    String signature
    String smsType
    String spCode
    String loginName
    String passWord
    Date dateCreated
    Date lastUpdated

    static constraints = {
    }

}
