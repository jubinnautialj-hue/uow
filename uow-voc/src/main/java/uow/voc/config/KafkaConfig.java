package uow.voc.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.config.KafkaListenerContainerFactory;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.listener.ConcurrentMessageListenerContainer;

import java.util.HashMap;
import java.util.Map;

/**
 * @Author jitao
 * @create 2022/2/8 00:30
 */

@Configuration
public class KafkaConfig {

    @Bean
    public NewTopic topicSsc(@Value("${kafka.sscSaveSurvey.topic}") String topic,
                             @Value("${kafka.sscSaveSurvey.partitions:10}") int partitions,
                             @Value("${kafka.sscSaveSurvey.replicas:1}") int replicas) {
        return TopicBuilder.name(topic)
                .partitions(partitions)
                .replicas(replicas)
                .build();
    }

    @Bean
    public NewTopic topicLop(@Value("${kafka.lopSaveSurvey.topic}") String topic,
                             @Value("${kafka.lopSaveSurvey.partitions:10}") int partitions,
                             @Value("${kafka.lopSaveSurvey.replicas:1}") int replicas) {
        return TopicBuilder.name(topic)
                .partitions(partitions)
                .replicas(replicas)
                .build();
    }

    @Bean
    public NewTopic topicEvent(@Value("${kafka.eventCreate.topic}") String topic,
                             @Value("${kafka.eventCreate.partitions:10}") int partitions,
                             @Value("${kafka.eventCreate.replicas:1}") int replicas) {
        return TopicBuilder.name(topic)
                .partitions(partitions)
                .replicas(replicas)
                .build();
    }

    @Bean
    public NewTopic topicKrQuery(@Value("${kafka.krQuery.topic}") String topic,
                                 @Value("${kafka.krQuery.partitions:10}") int partitions,
                                 @Value("${kafka.krQuery.replicas:1}") int replicas) {
        return TopicBuilder.name(topic)
                .partitions(partitions)
                .replicas(replicas)
                .build();
    }

    @Bean
    public NewTopic topicSscFlow(@Value("${kafka.sscFlowSyn.topic}") String topic,
                             @Value("${kafka.sscFlowSyn.partitions:10}") int partitions,
                             @Value("${kafka.sscFlowSyn.replicas:1}") int replicas) {
        return TopicBuilder.name(topic)
                .partitions(partitions)
                .replicas(replicas)
                .build();
    }

    @Bean
    public KafkaListenerContainerFactory<ConcurrentMessageListenerContainer<String, String>> cdpKafkaListenerContainerFactory(@Value("${cdp.kafka-bootstrap-servers}") String bootstrapServers) {
        Map<String, Object> props = new HashMap<>();
        props.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        //参考uow-modal
        props.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        props.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);

        ConsumerFactory<String, String> cdpConsumerFactory = new DefaultKafkaConsumerFactory<>(props);

        ConcurrentKafkaListenerContainerFactory<String, String> factory = new ConcurrentKafkaListenerContainerFactory<>();
        factory.setConsumerFactory(cdpConsumerFactory);

        return factory;
    }
}
