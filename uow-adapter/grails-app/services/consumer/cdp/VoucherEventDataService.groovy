package consumer.cdp

import common.LogFileUtil
import constants.Constants
import constants.ErrorCode
import groovy.json.JsonSlurper
import org.apache.kafka.clients.consumer.ConsumerConfig
import org.apache.kafka.clients.consumer.KafkaConsumer
import org.joda.time.DateTime
import org.springframework.beans.factory.annotation.Value

class VoucherEventDataService extends CdpKafkaConsumerManager {
    @Value('${cdpKafkaServer.bootstrap.servers}')
    String bootstrapServers

    @Value('${kafka.voucher_event.topic}')
    String topic

    @Value('${kafka.voucher_event.groupId}')
    String groupId

    @Value('${logFilePath}')
    String logFilePath

    @Value('${kafkaServer.voucher_event.topic}')
    String VoucherEventTopic

    def clApiService

    def kafkaProducerService

    @Override
    void init() {
        try {
            log.info("VoucherEventDataService init bootstrapServers:${bootstrapServers}  groupId:${groupId}  topic:${topic}")
            Properties props = new Properties()
            props.setProperty("bootstrap.servers", bootstrapServers)
            props.setProperty("group.id", groupId)
            props.setProperty("enable.auto.commit", Constants.CONSUMER_ENABLE_AUTO_COMMIT)
            props.setProperty("auto.commit.interval.ms", Constants.CONSUMER_AUTO_COMMIT_INTERVAL_MS)
            props.setProperty("session.timeout.ms", Constants.CONSUMER_SESSION_TIMEOUT_MS)
            props.setProperty("auto.offset.reset", "earliest")
            props.setProperty(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, "org.apache.kafka.common.serialization.StringDeserializer")
            props.setProperty(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, "org.apache.kafka.common.serialization.StringDeserializer")
            List<String> list = new ArrayList<String>()
            list.add(topic)
            KafkaConsumer<String, String> consumer = new KafkaConsumer<String, String>(props)
            consumer.subscribe(list)
            while (true) {
                Thread.sleep(700)
                def records = consumer.poll(Constants.CONSUMER_POLL_TIME_OUT)
                processKafkaMessage(records)
            }
        } catch (Exception e) {
            log.error("VoucherEventDataService-Exception:${e.message}", e)
        }
    }

    @Override
    void processKafkaMessage(Object records) {
        String currentFullDate = DateTime.now().toString("yyyy-MM-dd HH:mm:ss")
        long startTime = System.currentTimeMillis()
        records.eachWithIndex { record, i ->
            if (record.value()) {
                try {
                    def decRecord = record.value()
                    log.info("${currentFullDate}| [VoucherEventLog]ReceiveRecord:${decRecord}")
                    def message = new JsonSlurper().parseText(decRecord) as Map
                    def eventIds = ["VoucherExpired", "VoucherIssue", "VoucherRedeem", "VoucherDisuse"]
                    if (eventIds.contains(message.eventid)) {
                        kafkaProducerService.send(VoucherEventTopic, UUID.randomUUID(), [datas: message])
                    }
                } catch (Exception e) {
                    log.error("${currentFullDate}| [VoucherEventLog]ExceptionRecord:${record.value()}  Describe:${e.message}", e)
                    LogFileUtil.generateLog(logFilePath, "VoucherEvent", ErrorCode.CUSTOMER_FIELD_ERROR, record.value())
                }
            }
        }
        def recordSize = records.size()
        long endTime = System.currentTimeMillis()
        log.info("${currentFullDate}| VoucherEventRecordsSize:${recordSize} kafka-data-time:${(endTime - startTime) / 1000} s")
    }

}
