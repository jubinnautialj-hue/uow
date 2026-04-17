package mybmwpush

import com.convertlab.rest.HttpClient
import org.joda.time.DateTimeZone

class BootStrap {

    def massSendConsumerService
    def massSendBatchConsumerService
    def flowSendBatchConsumerService
    def flowSendRealtimeConsumerService
    def massSendReportConsumerService

    def init = { servletContext ->
        log.info("=== bootstrap ===")
        HttpClient.service = 'uow-mybmw-push'
        DateTimeZone.setDefault(DateTimeZone.UTC)
        TimeZone.setDefault(TimeZone.getTimeZone('UTC'))

        massSendConsumerService.start()
        massSendBatchConsumerService.start()
        flowSendBatchConsumerService.start()
        flowSendRealtimeConsumerService.start()
        massSendReportConsumerService.start()
    }

    def destroy = {
        massSendConsumerService.shutdown()
        massSendBatchConsumerService.shutdown()
        flowSendBatchConsumerService.shutdown()
        flowSendRealtimeConsumerService.shutdown()
        massSendReportConsumerService.shutdown()
    }
}
