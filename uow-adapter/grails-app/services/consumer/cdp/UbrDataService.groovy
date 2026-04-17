package consumer.cdp

import common.LogFileUtil
import constants.Constants
import constants.ErrorCode
import groovy.json.JsonSlurper
import org.apache.kafka.clients.consumer.ConsumerConfig
import org.apache.kafka.clients.consumer.KafkaConsumer
import org.springframework.beans.factory.annotation.Value

class UbrDataService extends CdpKafkaConsumerManager {

    @Value('${cdpKafkaServer.bootstrap.servers}')
    String bootstrapServers

    @Value('${kafka.ubr.topic}')
    String topic

    @Value('${kafka.ubr.groupId}')
    String groupId

    @Value('${logFilePath}')
    String logFilePath

    @Value('${kafkaServer.ubr.topic}')
    String ubrTopic

    def kafkaProducerService

    @Override
    void init() {
        try {
            log.info("UbrDataService init bootstrapServers:${bootstrapServers}  groupId:${groupId}  topic:${topic}")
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
            log.error("UbrDataService-Exception:${e.message}", e)
        }
    }

    @Override
    void processKafkaMessage(Object records) {
        long startTime = System.currentTimeMillis()
        records.eachWithIndex { record, i ->
            if (record.value()) {
                try {
                    String decRecord = record.value()
                    log.info("[UbrLog]ReceiveRecord:${decRecord}")
                    def message = new JsonSlurper().parseText(decRecord) as Map
                    def eventIds = ["ubr_luckydraw_book_successfully", "ubr_vip_book_successfully", "ubr_vip_reservation_cancel", "ubr_vip_expire", "ubr_vip_overtime", "ubr_airport_book_successfully", "ubr_airport_reservation_cancel", "ubr_airport_endorsement", "ubr_airport_earnestmoney", "ubr_airport_btd_successfully", "ubr_warning"]
                    if (eventIds.contains(message.eventid)) {
                        message.context.eventid = message.eventid
                        message.context.event_ts = message.event_ts
                        kafkaProducerService.send(ubrTopic, UUID.randomUUID(), [datas: message.context])
                    }
                } catch (Exception e) {
                    log.error("[UbrLog]ExceptionRecord:${record.value()}  Describe:${e.message}", e)
                    LogFileUtil.generateLog(logFilePath, "Ubr", ErrorCode.CUSTOMER_FIELD_ERROR, record.value())
                }
            }
        }
        def recordSize = records.size()
        long endTime = System.currentTimeMillis()
        log.info("UbrLogRecordsSize:${recordSize} kafka-data-time:${(endTime - startTime) / 1000} s")
    }
}
