package uow.job

import org.joda.time.DateTimeZone
import com.convertlab.cd.http.HttpClient

class BootStrap {

    def redisService
    def rabbitPublishService
    def rabbitDeclarer
    def cdpKafkaConsumerService

    def init = { servletContext ->
        log.info("--bootstrap start")
        //项目中默认使用时区 0 时区
        DateTimeZone.setDefault(DateTimeZone.UTC)
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"))
        HttpClient.service = "bmw-job"
        cdpKafkaConsumerService.start();

        redisService.init()
        /* rabbit migration */
    }
    def destroy = {
    }
}