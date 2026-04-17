package uow.voc.consumer;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import uow.voc.config.Constants;
import uow.voc.dto.KrWebhookRequest;
import uow.voc.service.kr.KrQueryService;
import uow.voc.util.TimeUtils;

import java.time.LocalDateTime;
import java.util.Optional;

/**
 * @Author jitao
 * @create 2022/3/14 14:38
 */

@Component
public class KrQueryConsumer extends AbstractConsumer {
    private final Logger logger = LoggerFactory.getLogger(this.getClass());
    private final ObjectMapper objectMapper;
    private final KrQueryService krQueryService;

    protected KrQueryConsumer(StringRedisTemplate redisTemplate,
                              ObjectMapper objectMapper,
                              KrQueryService krQueryService) {
        super(redisTemplate);

        this.objectMapper = objectMapper;
        this.krQueryService = krQueryService;
    }

    @KafkaListener(topics = "${kafka.krQuery.topic}",
            groupId = "${kafka.krQuery.groupId}",
            concurrency = "${kafka.krQuery.concurrency}",
            properties = {"max.poll.records=${kafka.krQuery.maxPollRecords}"})
    public void onMessage(ConsumerRecord<String, String> consumerRecord) {
        logger.info("{} received record: partition={}, leaderEpoch={}, offset={}, {}={}, key={}, headers={}, valueSize={}",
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

        Optional<KrWebhookRequest> requestOpt;
        try {
            String message = consumerRecord.value();
            logger.info("voc kr consumer message:{}", message);
            requestOpt = Optional.of(objectMapper.readValue(message, KrWebhookRequest.class));
        } catch (JsonProcessingException e) {
            logger.warn("JsonProcessingException: ", e);

            return;
        }

        if (!requestOpt.isPresent()) {
            return;
        }

        KrWebhookRequest request = requestOpt.get();
        LocalDateTime startTime = request.getAppSendTime();
        LocalDateTime endTime = TimeUtils.cstNow();
        long timeDiff = TimeUtils.timeSecondsBetween(startTime, endTime);
        logger.info("timeDiff: {}", timeDiff);
        if (timeDiff < 10) {
            try {
                Thread.sleep(10 * 1000);
            } catch (InterruptedException e) {
                logger.error("time sleep error", e);
            }
            logger.info("sleep ten seconds");
        }
        krQueryService.queryAndAddEvents(request);
        // for logging
        MDC.put(Constants.X_REQUEST_ID, request.getRequestId());
        logger.info("KrWebhookRequest: {}", request);

        // for logging
        MDC.remove(Constants.X_REQUEST_ID);
    }
}
