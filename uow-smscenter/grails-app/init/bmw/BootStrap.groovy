package bmw

import org.joda.time.DateTimeZone
import com.convertlab.cd.http.HttpClient

class BootStrap {

    def redisService
    def rabbitDeclarer
    def batchConsumerService
    def reportConsumerService
    def init = { servletContext ->
        log.info("--bootstrap start")
        //项目中默认使用时区 0 时区
        DateTimeZone.setDefault(DateTimeZone.UTC)
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"))
        HttpClient.service = "bmw"

        redisService.init()
        batchConsumerService.start()
        reportConsumerService.start()
        /* rabbit migration */
    }
    def destroy = {
        batchConsumerService.shutdown()
        reportConsumerService.shutdown()
    }
}
