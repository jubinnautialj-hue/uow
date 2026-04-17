package kafka.demo.producer;

import org.apache.kafka.clients.producer.ProducerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

@Component
public class Producer {
    private final Logger logger = LoggerFactory.getLogger(this.getClass());
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ScheduledExecutorService executor;

    @Autowired
    public Producer(KafkaTemplate<String, String> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;

        this.executor = Executors.newScheduledThreadPool(1);
    }

    @PostConstruct
    public void init() {
        executor.scheduleWithFixedDelay(() -> {
            String key = String.valueOf(System.currentTimeMillis());
            String value = String.valueOf(System.currentTimeMillis());
            ProducerRecord<String, String> record = new ProducerRecord<>("kafka-demo", key, value);
            kafkaTemplate.send(record);
            logger.info("Sent a message: {}.", value);
        }, 5000, 200, TimeUnit.MILLISECONDS);
    }
}
