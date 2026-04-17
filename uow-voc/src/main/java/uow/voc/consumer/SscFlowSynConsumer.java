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
import uow.voc.dto.SscCustomerInfo;
import uow.voc.dto.SscFlowSynRequest;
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
public class SscFlowSynConsumer extends AbstractConsumer {
    private final Logger logger = LoggerFactory.getLogger(this.getClass());
    private final ObjectMapper objectMapper;
    private final SscApiService sscApiService;

    protected SscFlowSynConsumer(StringRedisTemplate redisTemplate,
                                 ObjectMapper objectMapper,
                                 SscApiService sscApiService) {
        super(redisTemplate);

        this.objectMapper = objectMapper;
        this.sscApiService = sscApiService;
    }

    @KafkaListener(topics = "${kafka.sscFlowSyn.topic}",
            groupId = "${kafka.sscFlowSyn.groupId}",
            concurrency = "${kafka.sscFlowSyn.concurrency}",
            properties = {"max.poll.records=${kafka.sscFlowSyn.maxPollRecords}"})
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

        Optional<SscFlowSynRequest> requestOpt = parse(consumerRecord.value());
        if (!requestOpt.isPresent()) {
            return;
        }

        SscFlowSynRequest request = requestOpt.get();

        // for logging
        MDC.put(Constants.X_REQUEST_ID, request.getRequestId());
        logger.info("sscFlowSynRequest: {}", request);

        send(request);

        // for logging
        MDC.remove(Constants.X_REQUEST_ID);
    }

    private void send(SscFlowSynRequest request) {

        SscCustomerInfo customerInfo = request.getInsertParam();

        SurveyInfo surveyInfo = new SurveyInfo();
        surveyInfo.setBusinessId(customerInfo.getBusinessId());
        surveyInfo.setSurveyId(customerInfo.getSurveyId());
        surveyInfo.setLastName(customerInfo.getLastName());
        surveyInfo.setTitle(customerInfo.getTitle());
        surveyInfo.setDealerName(customerInfo.getDealerName());
        surveyInfo.setDealerCode(customerInfo.getDealerCode());
        surveyInfo.setCdmId(customerInfo.getCdmId());
        surveyInfo.setCopId(customerInfo.getCopId());
        surveyInfo.setTelephone(customerInfo.getTelephone());

        String validTime = request.getValidTime();
        long addHours = 0;

        surveyInfo.setStartDate(TimeUtils.format(request.getStartDate()));
        if(validTime != null && !"".equals(validTime)){
            if(validTime.contains("w")){
                addHours = Long.parseLong(validTime.substring(0, validTime.length() - 1)) * 7 * 24;
            }else if (validTime.contains("d")){
                addHours = Long.parseLong(validTime.substring(0, validTime.length() - 1)) * 24;
            }else if (validTime.contains("h")) {
                addHours = Long.parseLong(validTime.substring(0, validTime.length() - 1));
            }
            surveyInfo.setEndDate(TimeUtils.format(request.getStartDate().plusHours(addHours)));
        }else {
            surveyInfo.setEndDate(null);
        }
        String campaignId = request.getCampaignOfAction();
        if(campaignId  == null || "".equals(campaignId)){
            campaignId=request.getCampaignOfFlow();
        }
        surveyInfo.setCmcCampaignId(campaignId);
        String pushTimes = customerInfo.getPushTimes();
        surveyInfo.setPushTimes(pushTimes == null?null:Integer.parseInt(pushTimes));
        surveyInfo.setGroupId(customerInfo.getGroupId());
        surveyInfo.setSegment(customerInfo.getSegment());

        Map eventParam =new HashMap();
        eventParam.put("customerId",request.getCustomerId());
        eventParam.put("campaignId",campaignId);
        eventParam.put("fromStr", SscSendType.FLOW.getName());
        sscApiService.saveSurvey(surveyInfo, eventParam);
    }

    private Optional<SscFlowSynRequest> parse(String message) {
        try {
            logger.info("ssc flow parse message:{}", message);
            return Optional.of(objectMapper.readValue(message, SscFlowSynRequest.class));
        } catch (JsonProcessingException e) {
            logger.warn("JsonProcessingException: ", e);

            return Optional.empty();
        }
    }
}
