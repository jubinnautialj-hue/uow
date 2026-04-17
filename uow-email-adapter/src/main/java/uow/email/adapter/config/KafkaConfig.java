package uow.email.adapter.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

/**
 * @Author jitao
 * @create 2022/2/8 00:30
 */

@Configuration
public class KafkaConfig {

    @Bean
    public NewTopic topic(@Value("${kafka.batchSend.topic}") String batchSendTopic,
                          @Value("${kafka.batchSend.partitions:20}") int partitions,
                          @Value("${kafka.batchSend.replicas:1}") int replicas) {
        return TopicBuilder.name(batchSendTopic)
                .partitions(partitions)
                .replicas(replicas)
                .build();
    }
}
