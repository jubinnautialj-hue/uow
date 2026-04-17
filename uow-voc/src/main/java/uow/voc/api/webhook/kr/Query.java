package uow.voc.api.webhook.kr;


import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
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
import uow.voc.dto.KrWebhookRequest;
import uow.voc.service.dmhub.DmHubApiService;
import uow.voc.util.IdUtils;
import uow.voc.util.StringUtils;
import uow.voc.util.TimeUtils;

import javax.validation.Valid;

@RestController(Query.PATH)
public class Query {
    static final String PATH = "/webhook/kr/survey";
    private final Logger logger = LoggerFactory.getLogger(this.getClass());
    private final ObjectMapper objectMapper;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final String uowVocKrQueryTopic;

    @Autowired
    DmHubApiService dmHubApiService;

    public Query(ObjectMapper objectMapper,
                 KafkaTemplate<String, String> kafkaTemplate,
                 @Value("${kafka.krQuery.topic}") String uowVocKrQueryTopic) {
        this.objectMapper = objectMapper;
        this.kafkaTemplate = kafkaTemplate;
        this.uowVocKrQueryTopic = uowVocKrQueryTopic;
    }

    @PostMapping(PATH)
    public ApiResult post(@Valid @RequestBody KrWebhookRequest request,
                          @RequestAttribute(name = RequestAttributes.REQUEST_ID, required = false) String requestId) {
        logger.info("POST {}, requestId={}, request={}", PATH, requestId, request);
        if (StringUtils.isNullOrEmpty(requestId)) {
            requestId = IdUtils.uuid();
        }

        request.setRequestId(requestId);

        request.setAppSendTime(TimeUtils.cstNow());
        String data;
        try {
            data = objectMapper.writeValueAsString(request);
        } catch (JsonProcessingException e) {
            logger.warn("JsonProcessingException", e);
            return ApiResult.failed();
        }
        logger.info("kr query to topic data.{} ", data);

        ListenableFuture<SendResult<String, String>> future = kafkaTemplate.send(uowVocKrQueryTopic, IdUtils.currentTimeMillis(), data);

        future.addCallback(new ListenableFutureCallback<SendResult<String, String>>() {
            @Override
            public void onSuccess(SendResult<String, String> result) {
                logger.info("kr query to topic {} success. request={}", uowVocKrQueryTopic, request);
            }

            @Override
            public void onFailure(Throwable e) {
                logger.warn("kr query to topic {} failed. request={}", uowVocKrQueryTopic, request, e);
            }
        });
        return ApiResult.success();
    }
}
