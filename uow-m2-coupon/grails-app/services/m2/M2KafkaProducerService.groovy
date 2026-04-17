package m2

import com.convertlab.serializer.MessageSerializer
import grails.converters.JSON
import org.apache.kafka.clients.consumer.ConsumerConfig
import org.apache.kafka.clients.producer.KafkaProducer
import org.apache.kafka.clients.producer.ProducerConfig
import org.apache.kafka.clients.producer.ProducerRecord
import org.apache.kafka.common.config.SslConfigs
import org.springframework.beans.factory.annotation.Value

class M2KafkaProducerService {

    @Value('${m2KafkaServer.bootstrap.writeServers}')
    String cdpBootstrapServers

    @Value('${m2KafkaServer.m2CouponProducer.topic}')
    String cdpTopic
    private volatile KafkaProducer producer;
    private MessageSerializer<Map> serializer = (MessageSerializer<Map>) Class.forName(MessageSerializer.serializerClass).newInstance(); ;

    public void init() {
        try {
            // System.setProperty("java.security.auth.login.config", jaasConf)
            log.info("cdpProviderBootstrapServers:${cdpBootstrapServers} topic:${cdpTopic}")
            Properties props = new Properties();
            props.setProperty(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, cdpBootstrapServers);
            props.setProperty(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, "org.apache.kafka.common.serialization.StringSerializer");
            props.setProperty(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, "org.apache.kafka.common.serialization.StringSerializer");
            /*     props.setProperty("sasl.jaas.config","org.apache.kafka.common.security.plain.PlainLoginModule required serviceName=\"kafka\" username=\""+saslUserName+"\" password=\""+saslPwd+"\";");
                 props.setProperty(SslConfigs.SSL_TRUSTSTORE_LOCATION_CONFIG, jks);
                 props.setProperty(SslConfigs.SSL_TRUSTSTORE_PASSWORD_CONFIG, "KafkaOnsClient");
                 props.setProperty("security.protocol", "SASL_SSL");
                 props.setProperty("sasl.mechanism", "PLAIN");
                 props.setProperty(ProducerConfig.MAX_BLOCK_MS_CONFIG, "30000");
                 props.setProperty("ssl.endpoint.identification.algorithm", "");*/
            log.info("ProducerProps: ${props as JSON}")
            producer = new KafkaProducer<>(props);

        } catch (Exception e) {
            log.error("ProducerInitException:" + e.getMessage())
        }
    }

    public void send(def key, def data) {
        try {
            log.info("m2Consumer: ${data} topic: ${cdpTopic} key: ${key} ")
            producer.send(new ProducerRecord<>(cdpTopic, String.valueOf(key), data), { metadata, e ->
                log.info("metadata: ${metadata} back:${e}")
            })
            log.info("KafkaProducerOver")
        } catch (Exception e) {
            log.error("KafkaProducerException:" + e.getMessage())
        }
    }
}
