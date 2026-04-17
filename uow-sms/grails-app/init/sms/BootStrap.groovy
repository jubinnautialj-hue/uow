package sms

import org.joda.time.DateTimeZone
import com.convertlab.cd.http.HttpClient

class BootStrap {

    def redisService
    def connectionFactoryService
    def rabbitPublishService
    def rabbitDeclarer

    def init = { servletContext ->
        log.info("--bootstrap start")
        //项目中默认使用时区 0 时区
        DateTimeZone.setDefault(DateTimeZone.UTC)
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"))
        HttpClient.service = "sms"

        redisService.init()
        rabbitPublishService.start()
        connectionFactoryService.getConnection()
        /* rabbit migration */
        rabbitDeclarer.run()
    }
    def destroy = {
        rabbitPublishService.close()
        connectionFactoryService.close()
    }
}
