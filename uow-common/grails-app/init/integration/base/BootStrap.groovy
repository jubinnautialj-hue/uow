package integration.base

import com.convertlab.rest.HttpClient
import org.joda.time.DateTimeZone

class BootStrap {

    def dataKeyAdapterService
    def redisService
    def topicDeclarerService
    def asyncNlpService

    def init = { servletContext ->
        log.info("=== bootstrap ===")
        HttpClient.service = 'uow-common'
        DateTimeZone.setDefault(DateTimeZone.UTC)
        TimeZone.setDefault(TimeZone.getTimeZone('UTC'))
        dataKeyAdapterService.init()
        log.info("=== init finished ===")
        topicDeclarerService.run()
//        redisService.init()
        asyncNlpService.start()
    }
    def destroy = {
        asyncNlpService.shutdown()
    }
}
