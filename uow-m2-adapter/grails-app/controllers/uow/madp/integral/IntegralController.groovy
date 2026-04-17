package uow.madp.integral

import grails.converters.JSON
import org.joda.time.DateTime
import org.springframework.beans.factory.annotation.Value

class IntegralController {
    @Value('${kafkaServer.integral.topic}')
    String topic
    def kafkaProducerService
    def commonService
    def integralSendPush() {
        try {
            def data = request.JSON
            log.info("==request /integral/integralSendPush: ${data as JSON}")
            def validation = commonService.validateData(data, ["copId", "cdmId"])
            if (validation.code != "SUCCESS") {
                log.error("validateDataFailed: ${validation as JSON}")
                render validation as JSON
                return
            }

           // log.info("topic:${topic} data: ${data as JSON}")
            kafkaProducerService.send(topic, UUID.randomUUID(), [datas: data])
        } catch (Exception e) {
            log.error("integralSendPushFail:" + e.getMessage())
        }
        def map=[success:"OK"]
        render map as JSON
    }
    def test02() {
        def data = request.JSON


        log.info("==request /test02/verifyCode: ${data as JSON}")
        def map=[success:"OK"]
        render map as JSON
    }
}
