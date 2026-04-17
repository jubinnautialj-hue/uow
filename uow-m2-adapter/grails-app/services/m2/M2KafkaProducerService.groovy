package m2

import constants.Constants
import grails.converters.JSON
import com.convertlab.cd.serializer.MessageSerializer
import org.apache.kafka.clients.CommonClientConfigs
import org.apache.kafka.clients.consumer.ConsumerConfig
import org.apache.kafka.clients.producer.KafkaProducer
import org.apache.kafka.clients.producer.ProducerConfig
import org.apache.kafka.clients.producer.ProducerRecord
import org.apache.kafka.common.config.SslConfigs
import org.springframework.beans.factory.annotation.Value

class M2KafkaProducerService {

    @Value('${m2KafkaServer.bootstrap.writeServers}')
    String bootstrapServers

    @Value('${m2KafkaServer.bootstrap.truststoreJks}')
    String jks

    @Value('${m2KafkaServer.membership_credit_push.topic}')
    String topic
    private volatile KafkaProducer producer;
    private MessageSerializer<Map> serializer = (MessageSerializer<Map>) Class.forName(MessageSerializer.serializerClass).newInstance(); ;

    public void init() {
        try {
            log.info("integralJks: ${jks}")
            log.info("ProducerBootstrapServers:${bootstrapServers}")
           // System.setProperty("java.security.auth.login.config", jaasConf)
            Properties props = new Properties();
            props.setProperty(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
            props.setProperty(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, "org.apache.kafka.common.serialization.StringSerializer");
            props.setProperty(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, "org.apache.kafka.common.serialization.StringSerializer");
/*            props.setProperty("sasl.jaas.config","org.apache.kafka.common.security.plain.PlainLoginModule required serviceName=\"kafka\" username=\""+saslUserName+"\" password=\""+saslPwd+"\";");
            props.setProperty(SslConfigs.SSL_TRUSTSTORE_LOCATION_CONFIG, jks);
            props.setProperty(SslConfigs.SSL_TRUSTSTORE_PASSWORD_CONFIG, "KafkaOnsClient");
            props.setProperty("security.protocol", "SASL_SSL");
            props.setProperty("sasl.mechanism", "PLAIN");
            props.setProperty("ssl.endpoint.identification.algorithm", "");
            props.setProperty(ProducerConfig.MAX_BLOCK_MS_CONFIG, "30000");*/

            log.info("integralTestProps: ${props as JSON}")
            producer = new KafkaProducer<>(props);

        } catch (Exception e) {
            log.error("ProducerInitException:" + e.getMessage())
        }
    }

    public void send(def key, def data) {
        try {
            producer.send(new ProducerRecord<>(topic, String.valueOf(key), serializer.format(data)), { metadata,e ->
                log.info("metadata: ${metadata} back:${e}")
            })
        } catch (Exception e) {
            log.error("KafkaProducerException:" + e.getMessage())
        }
    }
}
