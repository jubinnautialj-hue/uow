package consumer;

import com.convertlab.kafka.KafkaDispatcher;
import org.apache.commons.lang3.StringUtils;
import org.apache.kafka.clients.consumer.ConsumerRebalanceListener;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.clients.consumer.OffsetAndMetadata;
import org.apache.kafka.common.TopicPartition;
import org.apache.kafka.common.errors.WakeupException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.util.*;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.regex.Pattern;

import static org.apache.kafka.clients.consumer.ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG;

public class ModalKafkaConsumerTemplate implements Runnable{
    private static final Logger log = LoggerFactory.getLogger(ModalKafkaConsumerTemplate.class);

    private KafkaConsumer<String, String> consumer;
    private String topic;
    private long pollTimeoutMs;

    private KafkaDispatcher dispatcher;
    private Properties kafkaProperties;
    private boolean autoCommit = true;
    private Map<TopicPartition, Long> lastCommittedOffsets = new LinkedHashMap<>();

    ModalKafkaConsumerTemplate(
            KafkaDispatcher dispatcher,
            String topic,
            long pollTimeoutMs,
            Properties properties) {
        this.dispatcher = dispatcher;
        this.topic = topic;
        this.pollTimeoutMs = pollTimeoutMs;
        this.kafkaProperties = properties;
        if (properties.getProperty(ENABLE_AUTO_COMMIT_CONFIG) == "false") {
            autoCommit = false;
        }

        this.consumer = new KafkaConsumer<>(properties);
    }

    private static String formatPartitions(Collection<TopicPartition> partitions) {
        StringBuilder sb = new StringBuilder();
        Iterator<TopicPartition> iterator = partitions.iterator();
        while(iterator.hasNext()) {
            TopicPartition partition = iterator.next();
            sb.append(partition.topic() + ":");
            sb.append(partition.partition());
            sb.append(",");
        }
        return sb.toString();
    }

    private void subscribe() {
        if (topic.contains("\\d+")) {
            consumer.subscribe(Pattern.compile(topic), new ConsumerRebalanceListener() {
                @Override
                public void onPartitionsRevoked(Collection<TopicPartition> partitions) {
                    log.warn("onPartitionsRevoked: " + formatPartitions(partitions));
                }

                @Override
                public void onPartitionsAssigned(Collection<TopicPartition> partitions) {
                    log.warn("onPartitionsAssigned: " + formatPartitions(partitions));
                }
            });
        } else {
            consumer.subscribe(Arrays.asList(StringUtils.split(topic, "|")),
                    new ConsumerRebalanceListener() {
                        @Override
                        public void onPartitionsRevoked(Collection<TopicPartition> partitions) {
                            if (partitions != null) {
                                partitions.forEach(partition -> {
                                    ConcurrentLinkedQueue<Long> offsetQueue = dispatcher.getCommittedOffsets().get(partition);
                                    if (offsetQueue != null) {
                                        offsetQueue.clear();
                                    }
                                });
                            }
                            log.warn("onPartitionsRevoked: " + formatPartitions(partitions));
                        }

                        @Override
                        public void onPartitionsAssigned(Collection<TopicPartition> partitions) {
                            log.warn("onPartitionsAssigned: " + formatPartitions(partitions));
                        }
                    });
        }
    }

    private void reconnectKafka() {
        this.consumer.close();
        this.consumer = new KafkaConsumer<>(this.kafkaProperties);
        this.subscribe();
    }

    private void heartbeat() {
        consumer.pause(consumer.assignment());
        consumer.poll(Duration.ofMillis(10));
        consumer.resume(consumer.assignment());
    }

    @Override
    public void run() {
        try {
            this.subscribe();
            while (true) {

                try {
                    ConsumerRecords<String, String> records = consumer.poll(Duration.ofMillis(pollTimeoutMs));
                    if (!autoCommit) {
                        processCommits();
                    }

                    if (!records.isEmpty()) {
                        dispatcher.dispatch(records);
                        while (!dispatcher.isDone()) {
                            heartbeat();
                        }
                    }
                } catch (WakeupException e) {
                    log.info("exit consumer by WakeupException");
                    return;
                } catch (IllegalStateException illegalStateException) {
                    log.warn("illegal state exception", illegalStateException);
                    log.info("reconnect kafka broker since the kafka client 0.9.0.1 bug KAFKA-4669");
                    // TODO: remove this once the kafka client is upgraded to 0.11.0.1
                    this.reconnectKafka();
                } catch (Exception e) {
                    log.error("unexpected error occurred", e);
                }
            }
        } finally {
            consumer.close();
        }
    }

    private void processCommits() {
        Map<TopicPartition, OffsetAndMetadata> partitionOffsets = new LinkedHashMap<>();

        for (TopicPartition topicPartition : consumer.assignment()) {
            ConcurrentLinkedQueue<Long> offsetQueue = dispatcher.getCommittedOffsets().get(topicPartition);
            if (offsetQueue == null || offsetQueue.isEmpty()) {
                continue;
            }
            Long currentOffset = offsetQueue.poll();
            Long maxOffset = currentOffset;
            while (currentOffset != null) {
                if (currentOffset > maxOffset) {
                    maxOffset = currentOffset;
                }

                currentOffset = offsetQueue.poll();
            }
            if (maxOffset == null || maxOffset <= 0) {
                continue;
            }

            maxOffset = maxOffset + 1; // should add 1 to the offset of the last message processed.
            Long lastCommittedOffset = lastCommittedOffsets.getOrDefault(topicPartition, 0L);
            if (lastCommittedOffset >= maxOffset) {
                continue;
            }

            lastCommittedOffsets.put(topicPartition, maxOffset);
            partitionOffsets.put(topicPartition, new OffsetAndMetadata(maxOffset));
            log.debug("commit offset, topic: {}, partition: {}, offset: {}", topicPartition.topic(), topicPartition.partition(), maxOffset);
        }
        if (!partitionOffsets.isEmpty()) {
            try {
                consumer.commitSync(partitionOffsets);
            } catch (Exception e) {
                log.warn("failed commit offsets", e);
            }
        }
    }

    public void shutdown() {
        consumer.wakeup();
    }
}
