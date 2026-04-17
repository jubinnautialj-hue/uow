package consumer.cdp

import common.Constants
import groovy.util.logging.Slf4j
import org.apache.kafka.clients.consumer.ConsumerConfig
import org.apache.kafka.clients.consumer.KafkaConsumer

@Slf4j
abstract class CdpKafkaConsumerManager {

    protected abstract String getBootstrapServers()

    protected abstract String getTopic()

    protected abstract String getGroupId()

    void init() {
        try {
            log.info("CdpKafkaConsumerManager init bootstrapServers:${getBootstrapServers()} groupId:${getGroupId()} topic:${getTopic()}")
            Properties props = new Properties()
            props.setProperty("bootstrap.servers", getBootstrapServers())
            props.setProperty("group.id", getGroupId())
            props.setProperty("enable.auto.commit", Constants.CONSUMER_ENABLE_AUTO_COMMIT)
            props.setProperty("auto.commit.interval.ms", Constants.CONSUMER_AUTO_COMMIT_INTERVAL_MS)
            props.setProperty("session.timeout.ms", Constants.CONSUMER_SESSION_TIMEOUT_MS)
            props.setProperty("auto.offset.reset", "earliest")
            props.setProperty(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, "org.apache.kafka.common.serialization.StringDeserializer")
            props.setProperty(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, "org.apache.kafka.common.serialization.StringDeserializer")
            List<String> list = new ArrayList<String>()
            list.add(getTopic())
            KafkaConsumer<String, String> consumer = new KafkaConsumer<String, String>(props)
            consumer.subscribe(list)
            while (true) {
                def records = consumer.poll(Constants.CONSUMER_POLL_TIME_OUT)
                processKafkaMessage(records)
            }
        } catch (Exception e) {
            log.error("CdpKafkaConsumerManager-Exception", e)
        }
    }

    abstract void processKafkaMessage(def records)
}