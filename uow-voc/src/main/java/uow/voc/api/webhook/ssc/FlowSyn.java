package uow.voc.api.webhook.ssc;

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
import uow.voc.dto.SscFlowSynRequest;
import uow.voc.util.IdUtils;
import uow.voc.util.StringUtils;
import uow.voc.util.TimeUtils;

import javax.validation.Valid;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * @Author jitao
 * @create 2022/3/11 15:39
 */
@RestController(FlowSyn.PATH)
public class FlowSyn {
    static final String PATH = "/flow/ssc/save-survey";
    private final Logger logger = LoggerFactory.getLogger(this.getClass());
    private final ObjectMapper objectMapper;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final String sscFlowSynTopic;

    public FlowSyn(ObjectMapper objectMapper,
                   KafkaTemplate<String, String> kafkaTemplate,
                   @Value("${kafka.sscFlowSyn.topic}") String sscFlowSynTopic) {
        this.objectMapper = objectMapper;
        this.kafkaTemplate = kafkaTemplate;
        this.sscFlowSynTopic = sscFlowSynTopic;
    }

    @PostMapping(PATH)
    public ApiResult post(@Valid @RequestBody SscFlowSynRequest request,
                          @RequestAttribute(name = RequestAttributes.REQUEST_ID, required = false) String requestId) {
        logger.info("POST {}, requestId={}, request={}", PATH, requestId, request);
        if (StringUtils.isNullOrEmpty(requestId)) {
            requestId = IdUtils.uuid();
        }

        request.setRequestId(requestId);
//        request.setStartDate(TimeUtils.cstNow());


        request.setStartDate(TimeUtils.cstNow());
        String data;
        try {
            data = objectMapper.writeValueAsString(request);
        } catch (JsonProcessingException e) {
            logger.warn("JsonProcessingException", e);

            return ApiResult.failed();
        }
        logger.info("flow send to topic data.{} ", data);
        ListenableFuture<SendResult<String, String>> future = kafkaTemplate.send(sscFlowSynTopic, IdUtils.currentTimeMillis(), data);

        future.addCallback(new ListenableFutureCallback<SendResult<String, String>>() {
            @Override
            public void onSuccess(SendResult<String, String> result) {
                logger.info("flow send to topic {} success. request={}", sscFlowSynTopic, request);
            }

            @Override
            public void onFailure(Throwable e) {
                logger.warn("flow send to topic {} failed. request={}", sscFlowSynTopic, request, e);
            }
        });

        return ApiResult.success();
    }
}
