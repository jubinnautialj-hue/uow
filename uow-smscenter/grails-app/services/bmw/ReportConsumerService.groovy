package bmw

import com.convertlab.cd.kafka.KafkaConsumerManager
import org.springframework.beans.factory.annotation.Value

class ReportConsumerService extends KafkaConsumerManager {

    @Value('${kafkaServer.bootstrap.servers}')
    String bootstrapServers

    @Value('${kafkaServer.report.topic}')
    String topic

    @Value('${kafkaServer.report.groupId}')
    String groupId

    @Value('${kafkaServer.report.numConsumers}')
    Integer numConsumers

    def redisService
    def smsService
    @Override
    void processKafkaMessage(String key, Map message) {
        try {
            log.info("ReportConsumerDatas:${message}")
            def list = message.data
            if (list) {
                smsService.smsReport(list)
            }
        } catch (Exception e) {
            log.error("ReportConsumerServiceFail:" + e.getMessage())
        }
    }
}
