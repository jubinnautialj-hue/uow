package common

import grails.converters.JSON
import grails.gorm.transactions.Transactional
import org.springframework.beans.factory.annotation.Value


class WebhookController {

    def currentTenant

    def kafkaProducerService

    @Value('${kafkaServer.asyncNlp.topic}')
    String topic

    @Transactional
    def webhook() {
        def data = request.JSON
        def tid = currentTenant.get()
        try {
            if (!(data instanceof Map)) {
                log.warn("data must be a Map!")
                return render([error_code: 400, errmsg: 'data must be a Map!'] as JSON)
            }
            log.info("[webhook] data: ${data as JSON}, tid: ${tid}")
            NotificationMassSend template = new NotificationMassSend(tenantId: tid, messageId: data.MESSAGEID,
                    formUuid: data.formUuid, formName: data.formName, targetName: data.targetName, path: data.path,
                    pageId: data.pageId, clCid: data.cl_cid, action: data.action, submitId: data.submitId,
                    customerId: data.customerId, submitDate: data.submitDate)
            if (data.openType) {
                template.setOpenType(data.openType)
            } else {
                template.setOpenType("")
            }
            if (data.cl_formType) {
                template.setClFormType(data.cl_formType)
            } else {
                template.setClFormType("")
            }
            template.save(flush: true)
        } catch (Exception e) {
            log.error("[webhook] error: ${e.message}", e)
            return render([error: e.message] as JSON)
        }

        try {
            //NLP数据回传------ DataUtils 获取时间
            data.tid = tid
            kafkaProducerService.send(topic, UUID.randomUUID(), data)
            //NLP数据回传------
        } catch (Exception e1) {
            log.error("[webhook] error: ${e.message}", e1)
            return render([error: e1.message] as JSON)
        }

        return render([success: "success"] as JSON)
    }


}
