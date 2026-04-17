package consumer

import com.convertlab.kafka.KafkaConsumerManager
import com.convertlab.kafka.MessageRecord
import grails.converters.JSON
import grails.gorm.transactions.Transactional
import groovy.json.JsonSlurper
import org.apache.kafka.clients.consumer.ConsumerConfig
import org.springframework.beans.factory.annotation.Value
import redis.clients.jedis.Jedis

@Transactional
class FlowSendCustomerService extends ModalKafkaConsumerManager {

    @Value('${kafkaServer.bootstrap.servers}')
    String bootstrapServers

    @Value('${kafka.flowSendCustomer.topic}')
    String topic

    @Value('${kafka.flowSendCustomer.groupId}')
    String groupId

    @Value('${kafka.flowSendCustomer.numConsumers}')
    Integer numConsumers

    def extPopupFlowSendService
    def commonService
    def redisService

    FlowSendCustomerService() {
        //如果拉取数量不够100条,并且超过了5000ms,就会重新拉取
        super(true, 5000, '100', getConsumerProperties())
    }

    static def getConsumerProperties() {
        Properties props = new Properties();
        props.setProperty(ConsumerConfig.FETCH_MIN_BYTES_CONFIG, "2048000");
        props.setProperty(ConsumerConfig.FETCH_MAX_WAIT_MS_CONFIG, "5000");
        return props
    }

    @Override
    void processBatchMessages(List<MessageRecord> records) {

        def res = extPopupFlowSendService.send(records);
    }
}
