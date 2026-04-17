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
import uow.voc.dto.SaveToLopRequest;
import uow.voc.service.lop.LopApiService;
import uow.voc.service.lop.LopMsgInfo;
import uow.voc.service.ssc.SurveyInfo;
import uow.voc.util.TimeUtils;

import java.util.Optional;

/**
 * @Author jitao
 * @create 2022/3/14 14:38
 */

@Component
public class LopSaveSurveyConsumer extends AbstractConsumer {
    private final Logger logger = LoggerFactory.getLogger(this.getClass());
    private final ObjectMapper objectMapper;
    private final LopApiService lopApiService;

    protected LopSaveSurveyConsumer(StringRedisTemplate redisTemplate,
                                    ObjectMapper objectMapper,
                                    LopApiService lopApiService) {
        super(redisTemplate);

        this.objectMapper = objectMapper;
        this.lopApiService = lopApiService;
    }

    @KafkaListener(topics = "${kafka.lopSaveSurvey.topic}",
            groupId = "${kafka.lopSaveSurvey.groupId}",
            concurrency = "${kafka.lopSaveSurvey.concurrency}",
            properties = {"max.poll.records=${kafka.lopSaveSurvey.maxPollRecords}"})
    public void onMessage(ConsumerRecord<String, String> consumerRecord) {
        logger.info("{} lopSaveSurveyConsumer received record: partition={}, leaderEpoch={}, offset={}, {}={}, key={}, headers={}, valueSize={}",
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

        Optional<SaveToLopRequest> requestOpt = parse(consumerRecord.value());
        if (!requestOpt.isPresent()) {
            return;
        }

        SaveToLopRequest request = requestOpt.get();

        // for logging
        MDC.put(Constants.X_REQUEST_ID, request.getRequestId());
        logger.info("saveToLopRequest: {}", request);

        send(request);

        // for logging
        MDC.remove(Constants.X_REQUEST_ID);
    }

    private void send(SaveToLopRequest request) {
        LopMsgInfo lopMsgInfo = new LopMsgInfo();
        lopMsgInfo.setBusinessId(request.getBusinessId());
        lopMsgInfo.setSurveyId(request.getSurveyId());
        lopMsgInfo.setTitle(request.getTitle());
        lopMsgInfo.setName(request.getName());
        String gender = request.getGender();
        String genderStr = "";
        if("男".equals(gender)){
            genderStr="0";
        }else if("女".equals(gender)){
            genderStr="1";
        }else {
            genderStr="2";
        }
        lopMsgInfo.setGender(Integer.parseInt(genderStr));
        lopMsgInfo.setMobilePhone(request.getMobile());
        lopMsgInfo.setDealerId(request.getDealerCode());
        lopMsgInfo.setDealerName(request.getDealerName());
        lopMsgInfo.setCarLastVisit(TimeUtils.utcTolocalStr(request.getCarLastVisit()));
        lopMsgInfo.setSeries(request.getSeries());
        lopMsgInfo.setBrand(request.getBrand());
        lopMsgInfo.setModelName(request.getModelName());
        lopMsgInfo.setCmcCampiagnId(request.getCmcCampaignId());
        lopMsgInfo.setPushTimes(request.getPushTimes());
        lopMsgInfo.setTransferTime(TimeUtils.format(TimeUtils.cstNow()));
        lopApiService.saveMsgToLop(lopMsgInfo, request);
    }

    private Optional<SaveToLopRequest> parse(String message) {
        try {
            logger.info("lopSaveSurveyConsumer parse message:{}", message);
            return Optional.of(objectMapper.readValue(message, SaveToLopRequest.class));
        } catch (JsonProcessingException e) {
            logger.warn("lopSaveSurveyConsumer JsonProcessingException: ", e);

            return Optional.empty();
        }
    }
}
