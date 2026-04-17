package miniprogram

import com.convertlab.rest.HttpClient
import org.joda.time.DateTimeZone

class BootStrap {

    def massSendBatchConsumerService
    def flowSendBatchConsumerService
    def flowSendRealtimeConsumerService
    def massSendReportConsumerService

    def init = { servletContext ->
        log.info("=== bootstrap ===")
        HttpClient.service = 'uow-mini-program'
        DateTimeZone.setDefault(DateTimeZone.UTC)
        TimeZone.setDefault(TimeZone.getTimeZone('UTC'))

        massSendBatchConsumerService.start()
        flowSendBatchConsumerService.start()
        flowSendRealtimeConsumerService.start()
        massSendReportConsumerService.start()
    }

    def destroy = {
        massSendBatchConsumerService.shutdown()
        flowSendBatchConsumerService.shutdown()
        flowSendRealtimeConsumerService.shutdown()
        massSendReportConsumerService.shutdown()
    }
}
