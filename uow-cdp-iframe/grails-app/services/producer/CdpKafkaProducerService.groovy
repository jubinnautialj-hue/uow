package producer

import org.apache.kafka.clients.consumer.ConsumerConfig
import org.apache.kafka.clients.producer.KafkaProducer
import org.apache.kafka.clients.producer.ProducerConfig
import org.apache.kafka.clients.producer.ProducerRecord
import org.springframework.beans.factory.annotation.Value

class CdpKafkaProducerService {

    @Value('${cdpKafkaServer.bootstrap.servers}')
    String bootstrapServers

    @Value('${cdpKafka.uowDataPush.topic}')
    String cdpTopic
    private volatile KafkaProducer producer;

    public void init() {
        try {
            log.info("CdpKafkaProducerService:${bootstrapServers} topic:${cdpTopic}")
            Properties props = new Properties();
            props.setProperty(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
            props.setProperty(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, "org.apache.kafka.common.serialization.StringSerializer");
            props.setProperty(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, "org.apache.kafka.common.serialization.StringSerializer");
            producer = new KafkaProducer<>(props);
        } catch (Exception e) {
            log.error("CdpKafkaProducerService", e)
        }
    }

    public void send(def key, def data) {
        try {
            log.info("[CdpProducerService] data: ${data} topic: ${cdpTopic} key: ${key} ")
            producer.send(new ProducerRecord<>(cdpTopic, String.valueOf(key), data), { metadata, e ->
                log.info("[CdpProducerService] metadata: ${data} back:${e}")
            })
            log.info("[CdpProducerService] over")
        } catch (Exception e) {
            log.error("[CdpProducerService] error", e)
        }
    }
}
