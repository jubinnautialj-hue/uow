package bmw

import com.convertlab.cd.kafka.KafkaConsumerManager
import grails.converters.JSON
import org.joda.time.DateTime
import org.joda.time.format.DateTimeFormat
import org.springframework.beans.factory.annotation.Value

class BatchConsumerService extends KafkaConsumerManager {

    @Value('${kafkaServer.bootstrap.servers}')
    String bootstrapServers

    @Value('${kafkaServer.batch.topic}')
    String topic

    @Value('${kafkaServer.batch.groupId}')
    String groupId

    @Value('${kafkaServer.batch.numConsumers}')
    Integer numConsumers

    def redisService
    def smsService
    @Override
    void processKafkaMessage(String key, Map message) {
        try {
            def datas = message.datas
            log.info("BatchConsumerDatas:${datas}")
            def batchId = datas.batchId
            def templateCode = datas.templateCode
            def templateText = datas.templateText
            def templateType = datas.templateType
            boolean personalized = datas.personalized
            def data = datas.data as List

            log.info("got ${data.size()} sms to send by batch. batchId:${batchId}, templateCode:${templateCode}, templateText:${templateText}, personalized:${personalized}.")
            if (data) {
                smsService.sendBatchSms(batchId, templateType, templateText, personalized, data,templateCode)
            }
        } catch (Exception e) {
            log.error("BatchConsumerServiceFail:" + e.getMessage())
        }
    }
}
