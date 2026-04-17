package kafka.demo.producer;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class Config {

    @Bean
    public NewTopic newTopic() {
        return TopicBuilder.name("kafka-demo")
                .partitions(4)
                .replicas(3)
                .build();
    }
}
