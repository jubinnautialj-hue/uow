package sms

import grails.converters.JSON

class BatchSendSmsJob {

    static triggers = {
        simple name: 'BatchSendSmsJob', startDelay: 1000, repeatCount: 0
    }

    def rabbitMQService
    def smsService

    def execute() {
        (1..10).each {
            rabbitMQService.getMessageFromProducer("bmwsms-batch-exchange", "bmwsms-batch-queue",
                    "sms_batch_key", 1) { message ->
                log.info("got message: ${message as JSON}")
                def batchId = message.batchId
                def templateCode = message.templateCode
                def templateText = message.templateText
                def templateType = message.templateType
                boolean personalized = message.personalized
                def data = message.data as List
                log.info("got ${data.size()} sms to send by batch. batchId:${batchId}, templateCode:${templateCode}, templateText:${templateText}, personalized:${personalized}.")

                if (data) {
                    smsService.sendBatchSms(batchId, templateType, templateText, personalized, data, templateCode)
                }
            }
        }
    }
}
