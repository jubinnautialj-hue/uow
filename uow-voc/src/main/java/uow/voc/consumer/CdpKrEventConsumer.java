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
import uow.voc.dto.CdpKrEvent;
import uow.voc.service.kr.CdpKrEventService;
import uow.voc.util.IdUtils;

import java.util.Optional;

/**
 * cdp kafka接收KR事件消息 ，topic：cdpprod-uow-event-KR-notification-v2
 *
 * @Author jitao
 * @create 2022/3/14 14:38
 * 技术文档： https://atc.bmw-brilliance.cn/confluence/pages/viewpage.action?pageId=425540612
 */

@Component
public class CdpKrEventConsumer extends AbstractConsumer {
    private final Logger logger = LoggerFactory.getLogger(this.getClass());
    private final ObjectMapper objectMapper;
    private final CdpKrEventService cdpKrEventService;

    protected CdpKrEventConsumer(StringRedisTemplate redisTemplate,
                                 ObjectMapper objectMapper,
                                 CdpKrEventService cdpKrEventService) {
        super(redisTemplate);

        this.objectMapper = objectMapper;
        this.cdpKrEventService = cdpKrEventService;
    }

    @KafkaListener(topics = "${cdp.krEvent.topic}",
            groupId = "${cdp.krEvent.groupId}",
            concurrency = "${cdp.krEvent.concurrency}",
            properties = {"max.poll.records=${cdp.krEvent.maxPollRecords}"},
            containerFactory = "cdpKafkaListenerContainerFactory"
    )
    public void onMessage(ConsumerRecord<String, String> consumerRecord) {
        logger.info("{} cdp消息 kr消息-krEventConsumer CdpKrEvent received record: partition={}, leaderEpoch={}, offset={}, {}={}, key={}, headers={}, valueSize={}",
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

        //解析消息内容
        Optional<CdpKrEvent> requestOpt = parse(consumerRecord.value());
        if (!requestOpt.isPresent()) {
            return;
        }

        CdpKrEvent cdpKrEvent = requestOpt.get();

        MDC.put(Constants.X_REQUEST_ID, IdUtils.uuid());

        logger.info("krEventConsumer CdpKrEvent: {}", cdpKrEvent);

        // todo 检查pday格式合法性
        // 检查其他字段的合法性


        if (CdpKrEvent.MESSAGE_TYPE_CONTROL.equals(cdpKrEvent.getMessageType())) {
            cdpKrEventService.processControlMessage(cdpKrEvent);
        } else if (CdpKrEvent.MESSAGE_TYPE_DATA.equals(cdpKrEvent.getMessageType())) {
            cdpKrEventService.processDataMessage(cdpKrEvent);
        } else {
            logger.error("Unknown messageType，合法data+control: messageType={}", cdpKrEvent.getMessageType());

            return;
        }
        //
        // for logging
        //logger.info("krEventConsumer CdpKrEvent end: {}", cdpKrEvent);
        MDC.remove(Constants.X_REQUEST_ID);
        //logger.info("CdpKrEvent end: {}", cdpKrEvent);
    }

    private Optional<CdpKrEvent> parse(String message) {
        try {
            logger.info("krEventConsumer parse message:{}", message);
            return Optional.of(objectMapper.readValue(message, CdpKrEvent.class));
        } catch (JsonProcessingException e) {
            logger.warn("krEventConsumer JsonProcessingException: ", e);

            return Optional.empty();
        }
    }
}
