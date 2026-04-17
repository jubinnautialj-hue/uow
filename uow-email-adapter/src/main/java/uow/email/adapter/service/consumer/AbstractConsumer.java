package uow.email.adapter.service.consumer;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import uow.email.adapter.config.RedisKeys;
import uow.email.adapter.util.HashUtils;

import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

/**
 * @Author jitao
 * @create 2021/12/23 15:46
 */
public abstract class AbstractConsumer {
    private final Logger logger = LoggerFactory.getLogger(this.getClass());
    private final StringRedisTemplate redisTemplate;

    protected AbstractConsumer(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    protected boolean checkIdempotenceById(String consumer, String id) {
        String key = String.format(RedisKeys.IDEMPOTENT, consumer, id);
        String value = Instant.now().toString();

        Boolean result = redisTemplate.opsForValue()
                .setIfAbsent(key, value, Duration.of(24, ChronoUnit.HOURS));

        boolean firstTime = result != null && result;

        if (!firstTime) {
            logger.warn("Duplicated kafka message, consumer={}, id={}", consumer, id);
        }

        return firstTime;
    }

    protected boolean checkIdempotenceByConsumerRecord(String consumer, ConsumerRecord<String, String> consumerRecord) {
        String md5 = HashUtils.md5(consumerRecord.value());

        return checkIdempotenceById(consumer, md5);
    }
}
