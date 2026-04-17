package banner

import com.convertlab.kafka.gen.KafkaTopicGeneratorBuilder
import com.convertlab.rest.HttpClient
import org.joda.time.DateTimeZone
import grails.converters.JSON
import org.springframework.beans.factory.annotation.Value

class BootStrap {

    @Value('${kafkaServer.bootstrap.servers:127.0.0.1:9092}')
    String kafkaServers

    @Value('${kafkaServer.defaultReplications:1}')
    int defaultReplications

    def redisService
    def kafkaProducerService
    def sendCustomerService
    def flowSendCustomerService


    def init = { servletContext ->
        log.info("==> bootstrap start==")
        DateTimeZone.setDefault(DateTimeZone.UTC)
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"))
        HttpClient.service = "uow-modal"

         redisService.init()
         kafkaProducerService.init()
         sendCustomerService.start()
         flowSendCustomerService.start()

        JSON.registerObjectMarshaller(Date) {
            return it?.format("yyyy-MM-dd'T'HH:mm:ss'Z'")
        }

        def builder = new KafkaTopicGeneratorBuilder(kafkaServers).setDefaultReplicas(defaultReplications)
        builder.build().doRun()
    }
    def destroy = {

         sendCustomerService.shutdown()
         flowSendCustomerService.shutdown()
         kafkaProducerService.close()
    }
}
