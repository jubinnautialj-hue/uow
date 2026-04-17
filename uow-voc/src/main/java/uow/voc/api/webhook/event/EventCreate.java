package uow.voc.api.webhook.event;


import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.util.concurrent.ListenableFuture;
import org.springframework.util.concurrent.ListenableFutureCallback;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import uow.voc.config.RequestAttributes;
import uow.voc.dto.ApiResult;
import uow.voc.util.IdUtils;
import uow.voc.util.StringUtils;
import uow.voc.util.TimeUtils;

import java.util.Map;

/**
 * @author zc
 */
@RestController(EventCreate.PATH)
public class EventCreate {

    static final String PATH = "/webhook/event/create";
    private final Logger logger = LoggerFactory.getLogger(this.getClass());
    private final ObjectMapper objectMapper;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final String eventCreateTopic;

    public EventCreate(ObjectMapper objectMapper,
                       KafkaTemplate<String, String> kafkaTemplate,
                       @Value("${kafka.eventCreate.topic}") String eventCreateTopic) {
        this.objectMapper = objectMapper;
        this.kafkaTemplate = kafkaTemplate;
        this.eventCreateTopic = eventCreateTopic;
    }

    @PostMapping(PATH)
    public ApiResult post(@RequestBody Map<String, Object> request,
                          @RequestAttribute(name = RequestAttributes.REQUEST_ID, required = false) String requestId) {
        logger.info("POST {}, requestId={}, request={}", PATH, requestId, request);
        if (StringUtils.isNullOrEmpty(requestId)) {
            requestId = IdUtils.uuid();
        }

        if (StringUtils.isNullOrEmpty((String) request.get("event"))) {
            logger.warn("缺少必填参数event");
            return ApiResult.failed();
        }

        if (StringUtils.isNullOrEmpty((String) request.get("customerId"))
                && (StringUtils.isNullOrEmpty((String) request.get("identityType")) || StringUtils.isNullOrEmpty((String) request.get("identityValue")))) {
            logger.warn("缺少必填参数customerId或identity");
            return ApiResult.failed();
        }

        request.put("requestId", requestId);
        request.put("transferTime", TimeUtils.format(TimeUtils.cstNow()));
        String data;
        try {
            data = objectMapper.writeValueAsString(request);
        } catch (JsonProcessingException e) {
            logger.warn("JsonProcessingException", e);
            return ApiResult.failed();
        }

        logger.info("Send event to topic data {} ", data);
        ListenableFuture<SendResult<String, String>> future = kafkaTemplate.send(eventCreateTopic, IdUtils.currentTimeMillis(), data);

        future.addCallback(new ListenableFutureCallback<SendResult<String, String>>() {
            @Override
            public void onSuccess(SendResult<String, String> result) {
                logger.info("Send event to topic {} success. request={}", eventCreateTopic, request);
            }

            @Override
            public void onFailure(Throwable e) {
                logger.warn("Send event to topic {} failed. request={}", eventCreateTopic, request, e);
            }
        });
        return ApiResult.success();
    }
}
