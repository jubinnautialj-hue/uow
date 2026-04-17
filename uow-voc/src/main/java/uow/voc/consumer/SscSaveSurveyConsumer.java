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
import uow.voc.constant.SscSendType;
import uow.voc.dto.SaveSurveyRequest;
import uow.voc.service.ssc.SscApiService;
import uow.voc.service.ssc.SurveyInfo;
import uow.voc.util.TimeUtils;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * @Author jitao
 * @create 2022/3/14 14:38
 */

@Component
public class SscSaveSurveyConsumer extends AbstractConsumer {
    private final Logger logger = LoggerFactory.getLogger(this.getClass());
    private final ObjectMapper objectMapper;
    private final SscApiService sscApiService;

    protected SscSaveSurveyConsumer(StringRedisTemplate redisTemplate,
                                    ObjectMapper objectMapper,
                                    SscApiService sscApiService) {
        super(redisTemplate);

        this.objectMapper = objectMapper;
        this.sscApiService = sscApiService;
    }

    @KafkaListener(topics = "${kafka.sscSaveSurvey.topic}",
            groupId = "${kafka.sscSaveSurvey.groupId}",
            concurrency = "${kafka.sscSaveSurvey.concurrency}",
            properties = {"max.poll.records=${kafka.sscSaveSurvey.maxPollRecords}"})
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

        Optional<SaveSurveyRequest> requestOpt = parse(consumerRecord.value());
        if (!requestOpt.isPresent()) {
            return;
        }

        SaveSurveyRequest request = requestOpt.get();

        // for logging
        MDC.put(Constants.X_REQUEST_ID, request.getRequestId());
        logger.info("SaveSurveyRequest: {}", request);

        send(request);

        // for logging
        MDC.remove(Constants.X_REQUEST_ID);
    }

    private void send(SaveSurveyRequest request) {
        SurveyInfo surveyInfo = new SurveyInfo();
        surveyInfo.setBusinessId(request.getBusinessId());
        surveyInfo.setSurveyId(request.getSurveyId());
        surveyInfo.setLastName(request.getLastName());
        surveyInfo.setTitle(request.getTitle());
        surveyInfo.setDealerName(request.getDealerName());
        surveyInfo.setDealerCode(request.getDealerCode());
        surveyInfo.setCdmId(request.getCdmId());
        surveyInfo.setCopId(request.getCopId());
        surveyInfo.setTelephone(request.getMobile());
        surveyInfo.setStartDate(TimeUtils.format(request.getStartDate()));
        String campaignId = request.getCmcCampaignId();
        surveyInfo.setCmcCampaignId(campaignId);
        surveyInfo.setPushTimes(request.getPushTimes());
        surveyInfo.setGroupId(request.getGroupId());
        surveyInfo.setSegment(request.getSegment());Map eventParam = new HashMap();
        eventParam.put("customerId",request.getCustomerId());
        eventParam.put("fromStr", SscSendType.WEBHOOK.getName());
        eventParam.put("campaignId",campaignId==null?"":campaignId);

        sscApiService.saveSurvey(surveyInfo, eventParam);
    }

    private Optional<SaveSurveyRequest> parse(String message) {
        try {
            logger.info("parse message:{}", message);
            return Optional.of(objectMapper.readValue(message, SaveSurveyRequest.class));
        } catch (JsonProcessingException e) {
            logger.warn("JsonProcessingException: ", e);

            return Optional.empty();
        }
    }
}
