package uow.voc.api;


import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import uow.voc.config.Constants;
import uow.voc.consumer.CdpKrEventConsumer;
import uow.voc.dto.ApiResult;
import uow.voc.dto.CdpKrEvent;
import uow.voc.service.dmhub.DmHubApiService;
import uow.voc.service.kr.CdpKrEventService;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RestController
public class VocKrController {
    static final String PATH = "/webhook/mock1";
    private final Logger logger = LoggerFactory.getLogger(this.getClass());
    private final ObjectMapper objectMapper;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final CdpKrEventConsumer cdpKrEventConsumer;
    private final CdpKrEventService cdpKrEventService;


    private final String uowVocKrQueryTopic;

    @Autowired
    DmHubApiService dmHubApiService;

    public VocKrController(ObjectMapper objectMapper,
                           KafkaTemplate<String, String> kafkaTemplate,
                           CdpKrEventConsumer cdpKrEventConsumer,
                           CdpKrEventService cdpKrEventService, @Value("${kafka.krQuery.topic}") String uowVocKrQueryTopic) {
        this.objectMapper = objectMapper;
        this.kafkaTemplate = kafkaTemplate;
        this.cdpKrEventConsumer = cdpKrEventConsumer;
        this.cdpKrEventService = cdpKrEventService;
        this.uowVocKrQueryTopic = uowVocKrQueryTopic;
    }

    @GetMapping("/mockKZ")
    public ApiResult mockKZ() {
        //logger.info("POST {}, requestId={}, request={}", PATH, requestId, request);
        Map<String, Object> request = new HashMap();
        request.put("requestId", "11111");
        request.put("messagetype", "control");
        request.put("context", "{'count':100}");//dealerId
        request.put("status", "finsihed");//dealerId
        request.put("pday", "2022-06-09");//dealerId


        String message= "{\n" +
                "  \"messagetype\": \"control\",\n" +
                "  \"eventtype\": \"kr\",\n" +
                "  \"pday\": 20220609,\n" +
                "  \"context\": {\n" +
                "    \"count\": 1\n" +
                "  },\n" +
                "  \"status\": \"finished\"\n" +
                "}";
        Optional<CdpKrEvent> requestOpt = parse(message);
        if (!requestOpt.isPresent()) {
            //return;
        }

        CdpKrEvent cdpKrEvent = requestOpt.get();

        //处理逻辑-保存到黑名单表
        cdpKrEventService.processControlMessage(cdpKrEvent);

        logger.info("saveToLopRequest: {}", request);
        return null;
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

    /**
     * http://localhost:18023/mockdata
     * @return
     */
    @GetMapping("/mockdata")
    public ApiResult mock1() {
        //logger.info("POST {}, requestId={}, request={}", PATH, requestId, request);
        Map<String, Object> request = new HashMap();
        request.put("requestId", "11111");
        request.put("messagetype", "data");
        request.put("id", "11111");

        request.put("oneid", "11111");//cdmId
        request.put("oneidtype", "11111");

        request.put("placeid", "11111");//dealerId
        request.put("context", "ccontext");//dealerId
        request.put("version", "11111");//dealerId
        request.put("pday", "2022-06-09");
        //构造  kafka消息信息
        MDC.put(Constants.X_REQUEST_ID, (String) request.get("requestId"));

        logger.info("saveToLopRequest: {}", request);

        String message= "{\n" +
                "  \"messagetype\": \"data\",\n" +
                "  \"eventtype\": \"kr\",\n" +
                "  \"pday\": 20220609,\n" +
                "  \"context\": {\n" +
                "    \"is_k_r_block\": 1\n" +
                "  },\n" +
                "  \"id\": \"uuid\",\n" +
                "  \"oneid\": \"1111\",\n" +
                "  \"oneidtype\": \"cdmid\",\n" +
                "  \"userid\": \"\",\n" +
                "  \"useridtype\": \"\",\n" +
                "  \"objectid\": \"\",\n" +
                "  \"objecttype\": \"vin_17\",\n" +
                "  \"placeid\": \"2222\",\n" +
                "  \"placetype\": \"dealerid\",\n" +
                "  \"extent\": {},\n" +
                "  \"label\": [],\n" +
                "  \"event_ts\": \"\",\n" +
                "  \"publish_ts\": 1654753308,\n" +
                "  \"collect_ts\": 165475330,\n" +
                "  \"publisher\": \"\",\n" +
                "  \"version\": \"\",\n" +
                "  \"source\": \"\"\n" +
                "}";
        Optional<CdpKrEvent> requestOpt = parse(message);
        if (!requestOpt.isPresent()) {
            //return;
        }

        CdpKrEvent cdpKrEvent = requestOpt.get();
        //处理逻辑-保存到黑名单表
        cdpKrEventService.processDataMessage(cdpKrEvent);

        return ApiResult.success();
    }
}
