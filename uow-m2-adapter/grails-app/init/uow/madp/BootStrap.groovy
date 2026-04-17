package uow.madp

import org.joda.time.DateTimeZone
import com.convertlab.cd.http.HttpClient

class BootStrap {

    def redisService
    def connectionFactoryService
    def rabbitPublishService
    def rabbitDeclarer
    def m2KafkaProducerService
    def m2IntegralConsumerService
    def integralDataService
    def init = { servletContext ->
        log.info("--bootstrap start")
        //项目中默认使用时区 0 时区
        DateTimeZone.setDefault(DateTimeZone.UTC)
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"))
        HttpClient.service = "uow-m2adapter"

        redisService.init()
        rabbitPublishService.start()
        connectionFactoryService.getConnection()
        /* rabbit migration */
        rabbitDeclarer.run()
        m2KafkaProducerService.init()
        new Thread(new Runnable() {
            @Override
            public void run() {
                m2IntegralConsumerService.init()
            }
        }).start();
        log.info("--integralTest3")
        integralDataService.start()
        log.info("--m2KafkaStarted")
    }
    def destroy = {
        rabbitPublishService.close()
        connectionFactoryService.close()
        integralDataService.shutdown()
    }
}