package consumer

import com.convertlab.cd.kafka.KafkaConsumerManager
import grails.converters.JSON
import groovy.json.JsonSlurper
import mms.BatchReport
import mms.MmsMassSend
import mms.MmsReportTask
import org.springframework.beans.factory.annotation.Value

class MmsUploadFileService extends KafkaConsumerManager {

    @Value('${kafkaServer.bootstrap.servers}')
    String bootstrapServers

    @Value('${kafka.uploadFile.topic}')
    String topic

    @Value('${kafka.uploadFile.groupId}')
    String groupId

    @Value('${kafka.uploadFile.numConsumers}')
    Integer numConsumers

    def redisService
    def reportService
    def tenantHelper


    @Override
    void processKafkaMessage(String key, Map message) {
        log.info("uploadFile Service received message: ${message as JSON}")
        def tenantId = message.tenantId as Integer
        tenantHelper.doWithTenantId(tenantId){
            MmsReportTask mmsReportTask = MmsReportTask.findById(message.id)
            try{
                def res = reportService.uploadProcessing(message)
                def uploadId = res.uploadId
                def count = res.count
                mmsReportTask.uploadId = uploadId as Long
                mmsReportTask.fileCount = count as Long
                mmsReportTask.sendStatus = "success"
                mmsReportTask.save(flush:true)
            }catch(Exception e){
                log.error "batch upload task ${message as JSON} can not be upload due to ${e.getMessage()}."
                mmsReportTask.sendStatus = "failed"
                mmsReportTask.save(flush:true)
            }
        }
    }
}
