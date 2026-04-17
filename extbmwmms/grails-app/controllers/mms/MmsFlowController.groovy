package mms

import grails.converters.JSON
import org.springframework.beans.factory.annotation.Value

class MmsFlowController {
    def kafkaProducerService
    def currentTenant

    @Value('${kafka.flowSend.topic}')
    String flowSendTopic

    def send(){
        def data = request.JSON
        def tenantId = currentTenant.get()
        if(!tenantId){
            tenantId = 26
        }
        log.info("data value:" + data.toString())
        def templateId = data.selectMms.value
        def messageBody = [
                type:"flow",
                templateId:templateId,
                campaignUuid: data.selectMms.campaignUuid,
                tenantId:tenantId,
                mobile:data.customerPhone,
                customerId:data.customerId,
                flowId:data.flowId
        ]


        def key = messageBody.flowId +'_' + messageBody.customerId + '_' + messageBody.templateId
        log.info("======>$key")
        kafkaProducerService.send(flowSendTopic, "${key}", messageBody)
        render ""
    }



}
