package bmw

class SmsReportMQJob {

    static triggers = {
        simple name: 'SmsReportMQJob', startDelay: 1000, repeatCount: 0
    }

    def rabbitMQService
    def smsService

    def execute() {
        /*(1..10).each {
            rabbitMQService.getMessageFromProducer("bmwsms-report-exchange", "bmwsms-report-queue",
                    "sms_report_key", 1) { message ->
                def list = message.data
                if (list) {
                    smsService.smsReport(list)
                }
            }
        }*/
    }
}
