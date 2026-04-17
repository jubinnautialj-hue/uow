package sms

class SmsRecord {

    String batchId
    String serialNumber
    String mobile
    String messageContent
    String msgType
    Date sendDate
    Date reportDate
    String sendResult
    String errorMsg
    String templateId
    String customerId

    Date dateCreated
    Date lastUpdated

    static constraints = {
    }

}
