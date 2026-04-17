package popup

import grails.converters.JSON
import org.springframework.beans.factory.annotation.Value

class ExtPopupFlowSendController {

    @Value('${kafka.flowSendCustomer.topic}')
    String flowSendTopic

    def kafkaProducerService
    def currentTenant

    /**
     * 自动流发送
     * @return
     */
    def flowSend() {
        def data = request.JSON
        log.info("flowSend request data: ${data as JSON}")

        data.tenantId = currentTenant.get()
        data.currentTime = new Date().format("yyyy-MM-dd HH:mm:ss")
        def res = [code: 'success']
        kafkaProducerService.send(flowSendTopic, UUID.randomUUID().toString(), data)

        render res as JSON
    }
}
