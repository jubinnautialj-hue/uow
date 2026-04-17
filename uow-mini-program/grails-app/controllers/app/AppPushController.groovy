package app

import com.convertlab.errors.CommonErrors
import common.Constants
import grails.converters.JSON
import org.springframework.beans.factory.annotation.Value
import grails.gorm.transactions.Transactional

/**
 * Created by cc on 2020/5/27.
 */
class AppPushController {

    @Value('${kafka.massSendBatch.topic}')
    String massSendBatchTopic
    @Value('${kafka.flowSendBatch.topic}')
    String flowSendBatchTopic
    @Value('${kafka.flowSendRealtime.topic}')
    String flowSendRealtimeTopic
    @Value('${kafka.massSendReport.topic}')
    String massSendReportTopic

    def currentTenant
    def nativeSqlService
    def kafkaProducerService

    def channelService
    def templateService
    def massSendService

    @Transactional
    def saveChannel() {
        def data = request.JSON
        log.info("save channel with data: ${data as JSON}")
        def channel = channelService.getByChannelId(currentTenant.get(), data.channelId)
        if (channel) {
            channel.setProperties(data)
        } else {
            channel = new AppNotificationChannel(data)
        }
        channel.save(flush: true)
        channelService.invalidateCache(currentTenant, channel.channelId)
        render Constants.resp as JSON
    }

    def deleteChannel() {
        def data = request.JSON
        log.info("delete channels with data: ${data as JSON}")
        def channelIds = data.channelIds?.findResults { "$it".isLong() ? "$it".toLong() : null }
        if (channelIds) {
            def sql = "delete from app_notification_channel where tenant_id = ${currentTenant.get()} and channel_id in :channelIds"
            int rows = nativeSqlService.executeUpdate(sql, [channelIds: channelIds])
            log.info("${rows} channels deleted")
            channelService.invalidateAllCache(currentTenant.get(), channelIds)
            templateService.deleteAllByChannelIds(currentTenant.get(), channelIds)
            massSendService.deleteAllByChannelIds(currentTenant.get(), channelIds)
        }
        render Constants.resp as JSON
    }



    @Transactional
    def saveTemplate() {
        def data = request.JSON
        log.info("save template with data: ${data as JSON}")
        def channel = channelService.getByChannelId(currentTenant.get(), data.channelId)
        if (!channel) {
            return render(CommonErrors.DATA_NOT_FOUND.errorObject("channel not found") as JSON)
        }
        def template = templateService.getByTemplateId(currentTenant.get(), data.templateId)
        if (template) {
            template.setProperties(data)
        } else {
            template = new AppNotificationTemplate(data)
        }
        template.save(flush: true)
        templateService.invalidateCache(currentTenant.get(), data.templateId)
        render Constants.resp as JSON
    }

    def deleteTemplate() {
        def data = request.JSON
        log.info("delete templates with data: ${data as JSON}")
        def templateIds = data.tempalteIds?.findResults { "$it".isLong() ? "$it".toLong() : null }
        if (templateIds) {
            def sql = "delete from app_notification_template where tenant_id = ${currentTenant.get()} and template_id in :templateIds"
            def rows = nativeSqlService.executeUpdate(sql, [templateIds: templateIds])
            log.info("${rows} templates deleted")
            templateService.invalidateAllCache(currentTenant.get(), templateIds)
            massSendService.deleteAllByTemplateIds(currentTenant.get(), templateIds)
        }
        render Constants.resp as JSON
    }
    @Transactional
    def saveMassSend() {
        def data = request.JSON
        log.info("save mass send with data: ${data as JSON}")
        def template = templateService.getByTemplateId(currentTenant.get(), data.templateId)
        if (!template) {
            return render(CommonErrors.DATA_NOT_FOUND.errorObject("template not found") as JSON)
        }
        def massSend = massSendService.getByMassSendId(currentTenant.get(), data.massSendId)
        if (massSend) {
            return render(CommonErrors.DUPLICATED_KEY.errorObject("mass send already exists") as JSON)
        } else {
            massSend = new AppNotificationMassSend(data)
        }
        massSend.save(flush: true)
        render Constants.resp as JSON
    }

    def massSendBatch() {
        def data = request.JSON
        def key = "${currentTenant.get()}@${data.massSendId}@${data.blockIndex}".toString()
        kafkaProducerService.send(massSendBatchTopic, key, data)
        render Constants.resp as JSON
    }

    def flowSendBatch() {
        def data = request.JSON
        def topic = !data.isRealtime ? flowSendBatchTopic : flowSendRealtimeTopic
        kafkaProducerService.send(topic, UUID.randomUUID().toString(), data)
        render Constants.resp as JSON
    }

    def triggerMassSendReport() {
        def message = [trigger: 'api', now: new Date().format("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'")]
        kafkaProducerService.send(massSendReportTopic, UUID.randomUUID().toString(), message)
        render Constants.resp as JSON
    }
}
