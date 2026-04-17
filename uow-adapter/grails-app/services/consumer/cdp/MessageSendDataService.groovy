package consumer.cdp

import common.LogFileUtil
import common.TimeUtils
import constants.Constants
import constants.ErrorCode
import groovy.json.JsonSlurper
import org.apache.kafka.clients.consumer.ConsumerConfig
import org.apache.kafka.clients.consumer.KafkaConsumer
import org.springframework.beans.factory.annotation.Value

class MessageSendDataService extends CdpKafkaConsumerManager {

    @Value('${cdpKafkaServer.bootstrap.servers}')
    String bootstrapServers

    @Value('${kafka.message_send.topic}')
    String MessageSendTopic

    @Value('${kafka.message_send.groupId}')
    String MessageSendGroupId

    @Value('${logFilePath}')
    String logFilePath

    @Value('${kafkaServer.message_send.topic}')
    String topic

    @Value('${kafkaServer.user_car.topic}')
    String userCarTopic

    def clApiService

    def kafkaProducerService

    @Override
    void init() {
        try {
            log.info("MessageSendFileDataService init bootstrapServers:${bootstrapServers}  groupId:${MessageSendGroupId}  topic:${MessageSendTopic}")
            Properties props = new Properties()
            props.setProperty("bootstrap.servers", bootstrapServers)
            props.setProperty("group.id", MessageSendGroupId)
            props.setProperty("enable.auto.commit", Constants.CONSUMER_ENABLE_AUTO_COMMIT)
            props.setProperty("auto.commit.interval.ms", Constants.CONSUMER_AUTO_COMMIT_INTERVAL_MS)
            props.setProperty("session.timeout.ms", Constants.CONSUMER_SESSION_TIMEOUT_MS)
            props.setProperty("auto.offset.reset", "earliest")
            props.setProperty(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, "org.apache.kafka.common.serialization.StringDeserializer")
            props.setProperty(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, "org.apache.kafka.common.serialization.StringDeserializer")
            List<String> list = new ArrayList<String>()
            list.add(MessageSendTopic)
            KafkaConsumer<String, String> consumer = new KafkaConsumer<String, String>(props)
            consumer.subscribe(list)
            while (true) {
                Thread.sleep(700)
                def records = consumer.poll(Constants.CONSUMER_POLL_TIME_OUT)
                processKafkaMessage(records)
            }
        } catch (Exception e) {
            log.error("MessageSendFileDataService-Exception:${e.message}", e)
        }
    }

    @Override
    void processKafkaMessage(Object records) {
        String currentFullDate = getCurrentFullDate()
        long startTime = System.currentTimeMillis()
        records.eachWithIndex { record, i ->
            if (record.value()) {
                try {
                    def decRecord = record.value()
                    log.info("${currentFullDate}| [MessageSendLog]ReceiveRecord:${decRecord}")
                    def message = new JsonSlurper().parseText(decRecord) as Map
                    def eventIds = ["c_rss_send_successfully", "c_afs_h5_book_successfully", "c_afs_h5_get_successfully", "c_usedcar_h5_book_successfully",
                                    "c_usedcar_h5_get_successfully", "c_afs_wx_book_successfully", "c_afs_wx_get_successfully", "c_usedcar_wx_book_successfully",
                                    "c_usedcar_wx_get_successfully", "c_recall_book_successfully", "c_recall_cancel_successfully"]
                    def userCarEvents = ["c_usercar_sms_landingpage", "c_usercar_wx_landingpage"]
                    if (eventIds.contains(message.eventid)) {
                        message.context.eventid = message.eventid
                        kafkaProducerService.send(topic, UUID.randomUUID(), [datas: message.context])
                    } else if (userCarEvents.contains(message.eventid)) {
                        kafkaProducerService.send(userCarTopic, UUID.randomUUID(), [datas: message])
                    } else {
                        log.error("${currentFullDate}| [MessageSendLog]eventid:${record.value()}")
                    }
                } catch (Exception e) {
                    log.error("${currentFullDate}| [MessageSendLog]ExceptionRecord:${record.value()}  Describe:${e.message}", e)
                    LogFileUtil.generateLog(logFilePath, "MessageSend", ErrorCode.CUSTOMER_FIELD_ERROR, record.value())
                }
            }
        }
        def recordSize = records.size()
        long endTime = System.currentTimeMillis()
        log.info("${currentFullDate}| MessageSendRecordsSize:${recordSize} kafka-data-time:${(endTime - startTime) / 1000} s")
    }

    def getCurrentFullDate() {
        def currentDate = new Date()
        String dataStr = TimeUtils.transUTCToBeijing(currentDate, "yyyy-MM-dd HH:mm:ss")
        return dataStr
    }
}
