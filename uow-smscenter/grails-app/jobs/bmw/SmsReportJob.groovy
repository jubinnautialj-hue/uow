package bmw

import common.HttpClient
import grails.converters.JSON
import org.springframework.beans.factory.annotation.Value

class SmsReportJob {

    @Value('${ums.reportUrl}')
    String reportUrl
    @Value('${ums.spCode}')
    String spCode
    @Value('${ums.loginName}')
    String loginName
    @Value('${ums.password}')
    String password

    @Value('${ums.spMarketCode}')
    String spMarketCode
    @Value('${ums.marketLoginName}')
    String marketLoginName
    @Value('${ums.marketPassword}')
    String marketPassword

    @Value('${kafkaServer.report.topic}')
    String topic

    static triggers = {
        cron name: "SmsReportJob", cronExpression: "0 0/5 * * * ?"
    }

    def kafkaProducerService
    def execute() {
        def map = [SpCode:"${spCode}",LoginName:"${loginName}",Password:"${password}"]
        def res = HttpClient.post(reportUrl,map)
        log.info("res:${res}") //result=0&out=20200520083446291604,18910481650,0;
        def result = HttpClient.stringToMap(res)
        log.info("===SmsReportJob-stringToMap-result:${result as JSON}")
        if(!result.out){
            log.info("===no-report-data")
        }else{
            def list = HttpClient.stringToMapForReport(result.out)
            log.info("get-smsReportResult:${list as JSON}")
            list.collate(500).each { lists ->
                def message = [data:lists]
                kafkaProducerService.send(topic, UUID.randomUUID(), message)
                //rabbitMQService.sendMessageToConsumer("bmwsms-report-exchange", "sms_report_key", message)
            }
        }

        def marketMap = [SpCode:"${spMarketCode}",LoginName:"${marketLoginName}",Password:"${marketPassword}"]
        def marketRes = HttpClient.post(reportUrl,marketMap)
        log.info("marketRes:${marketRes}") //result=0&out=20200520083446291604,18910481650,0;
        def marketResult = HttpClient.stringToMap(marketRes)
        log.info("===SmsReportJob-marketResult:${marketResult as JSON}")
        if(!marketResult.out){
            log.info("===no-marketResult-report data")
        }else{
            def marketList = HttpClient.stringToMapForReport(marketResult.out)
            log.info("get-marketSmsReport result:${marketList as JSON}")
            marketList.collate(500).each { lists ->
                def message = [data:lists]
                kafkaProducerService.send(topic, UUID.randomUUID(), message)
               // rabbitMQService.sendMessageToConsumer("bmwsms-report-exchange", "sms_report_key", message)
            }
        }
    }
}
