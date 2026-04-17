package app

import grails.converters.JSON
import org.springframework.beans.factory.annotation.Value

/**
 * Created by cc on 2020/5/29.
 */
class MassSendReportTriggerJob {

    static triggers = {
        cron name: "AppNotificationReportTriggerJob", cronExpression: "0 0 * * * ?"
    }

    @Value('${kafka.massSendReport.topic}')
    String massSendReportTopic

    def kafkaProducerService

    def execute() {
        def message = [trigger: 'job', now: new Date().format("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'")]
        log.info("trigger mass send report with message: ${message as JSON}")
        kafkaProducerService.send(massSendReportTopic, null, message)
    }
}
