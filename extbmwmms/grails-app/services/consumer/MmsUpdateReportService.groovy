package consumer

import com.convertlab.cd.kafka.KafkaConsumerManager
import grails.converters.JSON
import org.springframework.beans.factory.annotation.Value

class MmsUpdateReportService extends KafkaConsumerManager {

    @Value('${kafkaServer.bootstrap.servers}')
    String bootstrapServers

    @Value('${kafka.updateReport.topic}')
    String topic

    @Value('${kafka.updateReport.groupId}')
    String groupId

    @Value('${kafka.updateReport.numConsumers}')
    Integer numConsumers

    def redisService
    def mmsMassSendService
    def mmsMonthDataService
    def dmhubService
    def kafkaProducerService

    @Value('${kafka.mmsStatistics.topic}')
    String massSendStatisticsTopic

    @Override
    void processKafkaMessage(String key, Map message) {
        log.info("MmsupdateReport Service received message: ${message as JSON}")
        def datas = message.datas
        if(datas instanceof Map){
            datas = [message.datas]
        }
        def failedBody=[:]
        datas.collect{data ->
            def messageBody = mmsMassSendService.updateBatchReport(data)
            if(messageBody != null && (messageBody.type == "batch" || messageBody.type == "flow")){
                if(messageBody.status == "success"){
                    dmhubService.addEvent("delivered",messageBody,messageBody.type)
                }else {
                    dmhubService.addEvent("failed",messageBody,messageBody.type)
                    def tenantId = messageBody.tenantId
                    if(!failedBody[tenantId]){
                        failedBody[tenantId] = 0
                    }
                    def count = failedBody[tenantId]
                    count ++
                    failedBody[tenantId] = count
                }
            }
            return messageBody
        }?.findAll{
            it?.type == "batch"
        }?.groupBy {
            it.batchId
        }?.each{batchId,list->
            def msg = [
                    tenantId: list[0].tenantId,
                    batchId: batchId,
                    count: list.size()
            ]
            kafkaProducerService.send(massSendStatisticsTopic, batchId, msg)
        }
        log.info("failedBody is ${failedBody as JSON}")
        failedBody.each {k,v ->
            def tenantId = k
            def failedCount = v
            mmsMonthDataService.updateFailedCount(tenantId,failedCount)
        }
    }
}
