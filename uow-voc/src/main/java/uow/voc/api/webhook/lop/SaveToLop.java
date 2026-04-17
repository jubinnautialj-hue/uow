package uow.voc.api.webhook.lop;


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
import uow.voc.api.webhook.ssc.SaveSurvey;
import uow.voc.config.RequestAttributes;
import uow.voc.dto.ApiResult;
import uow.voc.dto.SaveSurveyRequest;
import uow.voc.dto.SaveToLopRequest;
import uow.voc.service.dmhub.DmHubApiService;
import uow.voc.util.IdUtils;
import uow.voc.util.StringUtils;
import uow.voc.util.TimeUtils;

import javax.validation.Valid;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RestController(SaveToLop.PATH)
public class SaveToLop {
    static final String PATH = "/webhook/lop/save-survey";
    private final Logger logger = LoggerFactory.getLogger(this.getClass());
    private final ObjectMapper objectMapper;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final String lopSaveSurveyTopic;



    @Autowired
    DmHubApiService dmHubApiService;

    public SaveToLop(ObjectMapper objectMapper,
                      KafkaTemplate<String, String> kafkaTemplate,
                      @Value("${kafka.lopSaveSurvey.topic}") String lopSaveSurveyTopic) {
        this.objectMapper = objectMapper;
        this.kafkaTemplate = kafkaTemplate;
        this.lopSaveSurveyTopic = lopSaveSurveyTopic;
    }

    @PostMapping(PATH)
    public ApiResult post(@Valid @RequestBody SaveToLopRequest request,
                          @RequestAttribute(name = RequestAttributes.REQUEST_ID, required = false) String requestId) {
        logger.info("POST {}, requestId={}, request={}", PATH, requestId, request);
        if (StringUtils.isNullOrEmpty(requestId)) {
            requestId = IdUtils.uuid();
        }
        //增加发送事件
        Map eventMap =new HashMap();
        eventMap.put("customerId",request.getCustomerId());
        eventMap.put("event","c_send_lop");
        eventMap.put("c_businessId",request.getBusinessId());
        eventMap.put("c_surveyId",request.getSurveyId());
        eventMap.put("c_dealerName",request.getDealerName());
        eventMap.put("c_dealerCode",request.getDealerCode());
        eventMap.put("c_brand",request.getBrand());
        eventMap.put("c_series",request.getSeries());
        eventMap.put("c_modelName",request.getModelName());
        eventMap.put("c_carLastVisit",TimeUtils.utcTolocalStr(request.getCarLastVisit()));
        eventMap.put("c_title",request.getTitle());
        eventMap.put("c_gender",request.getGender());
        eventMap.put("c_pushTimes",request.getPushTimes());
        eventMap.put("c_cmcCampaignId",request.getCmcCampaignId());
        eventMap.put("c_transferTime",TimeUtils.format(TimeUtils.gtmNow()));
        Optional<Map> resultOpt = dmHubApiService.batchPushEvents(eventMap);
        Map resultMap =resultOpt.get();
        try {
            logger.info("saveMsgToLop 增加发送事件结果：{}。", objectMapper.writeValueAsString(resultMap));
        } catch (JsonProcessingException e) {
            logger.error("saveMsgToLop 增加发送事件返回值转化异常",e);
        }

        request.setRequestId(requestId);

        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        String currentTime=dtf.format(TimeUtils.cstNow());

        request.setTransferTime(currentTime);
        String data;
        try {
            data = objectMapper.writeValueAsString(request);
        } catch (JsonProcessingException e) {
            logger.warn("JsonProcessingException", e);
            return ApiResult.failed();
        }
        logger.info("Send lop to topic data.{} ", data);
        ListenableFuture<SendResult<String, String>> future = kafkaTemplate.send(lopSaveSurveyTopic, IdUtils.currentTimeMillis(), data);

        future.addCallback(new ListenableFutureCallback<SendResult<String, String>>() {
            @Override
            public void onSuccess(SendResult<String, String> result) {
                logger.info("Send lop to topic {} success. request={}", lopSaveSurveyTopic, request);
            }

            @Override
            public void onFailure(Throwable e) {
                logger.warn("Send lop to topic {} failed. request={}", lopSaveSurveyTopic, request, e);
            }
        });
        return ApiResult.success();
    }
}
