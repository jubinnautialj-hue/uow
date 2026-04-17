package cmc

import com.convertlab.rest.HttpClient
import org.joda.time.DateTimeZone

class BootStrap {

    def redisService
//    def topicDeclarerService
    def cmcMessageService
    def init = { servletContext ->
        log.info("=== bootstrap ===")
        HttpClient.service = 'uow-cmc'
        DateTimeZone.setDefault(DateTimeZone.UTC)
        TimeZone.setDefault(TimeZone.getTimeZone('UTC'))
        cmcMessageService.start();
        log.info("=== init finished ===")
//        topicDeclarerService.run()
    }
    def destroy = {
        cmcMessageService.shutdown();
    }
}
