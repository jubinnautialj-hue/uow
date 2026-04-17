package m2

import common.EncryptUtil
import constants.Constants
import grails.converters.JSON
import groovy.json.JsonSlurper
import org.apache.kafka.clients.consumer.ConsumerConfig
import org.apache.kafka.clients.consumer.KafkaConsumer
import org.joda.time.DateTime
import org.joda.time.format.DateTimeFormat
import org.springframework.beans.factory.annotation.Value
import redis.clients.jedis.Jedis

import java.text.SimpleDateFormat

/**
 * Anniversary
 */
class M2CouponNoticeConsumerService extends CdpKafkaConsumerManager {
    @Value('${m2KafkaServer.bootstrap.readServers}')
    String cdpBootstrapServers

    @Value('${m2KafkaServer.m2CouponNoticeConsumer.topic}')
    String topic

    @Value('${m2KafkaServer.m2CouponNoticeConsumer.groupId}')
    String groupId

    @Value('${cdp.decryptKey}')
    String decryptKey

    def clApiService
    def currentTenant

    @Override
    void init() {
        try {
            log.info("noticeConsumerInitBootstrapServers:${cdpBootstrapServers}  groupId:${groupId}  topic:${topic}")
            Properties props = new Properties();
            props.setProperty("bootstrap.servers", cdpBootstrapServers);
            props.setProperty("group.id", groupId);
            props.setProperty("enable.auto.commit", Constants.CONSUMER_ENABLE_AUTO_COMMIT);
            props.setProperty("auto.commit.interval.ms", Constants.CONSUMER_AUTO_COMMIT_INTERVAL_MS);
            props.setProperty("auto.offset.reset", "earliest");
            props.setProperty("session.timeout.ms", Constants.CONSUMER_SESSION_TIMEOUT_MS);
            props.setProperty(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, "org.apache.kafka.common.serialization.StringDeserializer");
            props.setProperty(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, "org.apache.kafka.common.serialization.StringDeserializer");
            log.info("noticeConsumerProps: ${props as JSON}")
            List<String> list = new ArrayList<String>();
            list.add(topic)
            KafkaConsumer<String, String> consumer = new KafkaConsumer<String, String>(props);
            consumer.subscribe(list)
            while (true) {
                def records = consumer.poll(Constants.CONSUMER_POLL_TIME_OUT);
                processKafkaMessage(records)

            }
        } catch (Exception e) {
            log.error("consumerException:" + e.getMessage())
        }
    }

    @Override
    void processKafkaMessage(Object records) throws Exception {
        records.eachWithIndex { record, i ->
            log.info("noticeValue  ${record} ")
            if (record.value()) {
                log.info("noticeEncryptRecord:  ${record.value()} ")
                def lineRecord = EncryptUtil.decrypt(record.value(), decryptKey)
                log.info("noticeRecord:${lineRecord} ")
            }
        }
    }

}
