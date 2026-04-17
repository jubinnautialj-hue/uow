package uow.voc.consumer;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import uow.voc.config.Constants;
import uow.voc.service.dmhub.DmHubApiService;
import uow.voc.util.TimeUtils;

import java.util.Map;
import java.util.Optional;

/**
 * @author zc
 */
@Component
public class EventCreateConsumer extends AbstractConsumer {

    @Autowired
    DmHubApiService dmHubApiService;

    private final Logger logger = LoggerFactory.getLogger(this.getClass());
    private final ObjectMapper objectMapper;

    protected EventCreateConsumer(StringRedisTemplate redisTemplate,
                                  ObjectMapper objectMapper) {
        super(redisTemplate);

        this.objectMapper = objectMapper;
    }

    @KafkaListener(topics = "${kafka.eventCreate.topic}",
            groupId = "${kafka.eventCreate.groupId}",
            concurrency = "${kafka.eventCreate.concurrency}",
            properties = {"max.poll.records=${kafka.eventCreate.maxPollRecords}"})
    public void onMessage(ConsumerRecord<String, String> consumerRecord) {
        logger.info("{} eventCreateConsumer received record: partition={}, leaderEpoch={}, offset={}, {}={}, key={}, headers={}, valueSize={}",
                consumerRecord.topic(),
                consumerRecord.partition(),
                consumerRecord.leaderEpoch(),
                consumerRecord.offset(),
                consumerRecord.timestampType(),
                consumerRecord.timestamp(),
                consumerRecord.key(),
                consumerRecord.headers(),
                consumerRecord.serializedValueSize());

        if (!checkIdempotenceByConsumerRecord(this.getClass().getName(), consumerRecord)) {
            return;
        }

        Optional<Map<String, Object>> requestOpt = parse(consumerRecord.value());
        if (!requestOpt.isPresent()) {
            return;
        }

        Map<String, Object> request = requestOpt.get();

        MDC.put(Constants.X_REQUEST_ID, (String) request.get("requetId"));

        create(request);
        MDC.remove(Constants.X_REQUEST_ID);
    }

    private void create(Map<String, Object> request) {
        request.keySet().stream()
                .filter(key -> "_now()".equals(request.get(key)))
                .forEach(key -> request.put(key, TimeUtils.format(TimeUtils.cstNow())));
        logger.info("event create batchPushEvents Request: {}", request);
        Optional<Map> optional = dmHubApiService.batchPushEvents(request);
        if (!optional.isPresent()) {
            logger.error("event create batchPushEvents error, request: {}", request);
            return;
        }
        logger.info("event create batchPushEvents resp：{}", optional.get());
    }

    private Optional<Map<String, Object>> parse(String message) {
        try {
            logger.info("eventCreateConsumer parse message:{}", message);
            return Optional.of(objectMapper.readValue(message, Map.class));
        } catch (JsonProcessingException e) {
            logger.warn("eventCreateConsumer JsonProcessingException: ", e);
            return Optional.empty();
        }
    }
}
