package kafka.demo.consumer;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

@Component
public class Consumer {
    private final Logger logger = LoggerFactory.getLogger(this.getClass());
    private final AtomicInteger count = new AtomicInteger(0);

    @KafkaListener(topics = "kafka-demo",
            concurrency = "1",
            batch = "true",
            properties = {"max.poll.records=50", "fetch.max.wait.ms=10000", "fetch.min.bytes=1024000"})
    public void listen(List<ConsumerRecord<String, String>> records) {
        logger.info("[{}] records={}", count.incrementAndGet(), records.size());

//        for (ConsumerRecord<String, String> record : records) {
//            logger.info("p={}, o={}, {}", record.partition(), record.offset(), record.value());
//        }
    }
}
