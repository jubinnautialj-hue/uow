package xccpush

import com.convertlab.rest.HttpClient
import org.joda.time.DateTimeZone

class BootStrap {

    def massSendBatchConsumerService
    def vehicleGroupUpdatedConsumerService
    def redisService
    def init = { servletContext ->
        log.info("=== bootstrap ===")
        HttpClient.service = 'uow-xcc-push'
        DateTimeZone.setDefault(DateTimeZone.UTC)
        TimeZone.setDefault(TimeZone.getTimeZone('UTC'))
        log.info("massSendBatchStart")
        massSendBatchConsumerService.start()
        vehicleGroupUpdatedConsumerService.start()
        log.info("massSendBatchEnd")
    }

    def destroy = {
        massSendBatchConsumerService.shutdown()
        vehicleGroupUpdatedConsumerService.shutdown()
    }
}
