package uow.voc.service.lop;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import uow.voc.dto.SaveToLopRequest;
import uow.voc.service.dmhub.DmHubApiService;
import uow.voc.service.ssc.AesEncryptUtils;
import uow.voc.service.ssc.SscApiProperties;
import uow.voc.service.ssc.SscApiService;
import uow.voc.service.ssc.SurveyInfo;
import uow.voc.util.HashUtils;
import uow.voc.util.IdUtils;
import uow.voc.util.StringUtils;
import uow.voc.util.TimeUtils;
import uow.voc.util.urt.UowRestTemplate;

import javax.annotation.PostConstruct;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;

/**
 * @Author jitao
 * @create 2022/3/14 14:37
 */

@Service
public class LopApiService {
    private final Logger logger = LoggerFactory.getLogger(this.getClass());
    private final ObjectMapper objectMapper;
    private final UowRestTemplate uowRestTemplate;
    private final String appid;
    private final String secretKey;
    private final String urlGetToken;
    private final String urlSaveSurvey;


    @Autowired
    private DmHubApiService dmHubApiService;

    public LopApiService(ObjectMapper objectMapper,
                         UowRestTemplate uowRestTemplate,
                         LopApiProperties lopApiProperties) {
        this.objectMapper = objectMapper;
        this.uowRestTemplate = uowRestTemplate;

        this.appid=lopApiProperties.getAppid();
        this.secretKey=lopApiProperties.getSecretKey();
        this.urlGetToken=lopApiProperties.getTokenUrl();
        this.urlSaveSurvey=lopApiProperties.getApiUrl();
        logger.info("urlLopGetToken={}, urlLopSaveSurvey={}", urlGetToken, urlSaveSurvey);
    }



    @RateLimiter(name = "saveMsgToLop")
    public void saveMsgToLop(LopMsgInfo lopMsgInfo, SaveToLopRequest request) {
        String customerId = request.getCustomerId();
        String surveyInfoJson;
        try {
            surveyInfoJson = objectMapper.writeValueAsString(Arrays.asList(lopMsgInfo));
        } catch (JsonProcessingException e) {
            logger.error("saveSurvey, exception={}", e.getMessage(), e);

            return;
        }

        logger.info("lopMsgInfo: {}", surveyInfoJson);

        String lopMsgInfoEncrypted;
        try {
            lopMsgInfoEncrypted = AesEncryptLopUtils.encrypt(surveyInfoJson,secretKey);
        } catch (Exception e) {
            logger.error("Lop AesEncryptUtils.encrypt, exception={}", e.getMessage(), e);
            return;
        }

        Optional<HttpHeaders> headersOpt = defaultHeaders(this.getAccessToken());
        if (!headersOpt.isPresent()) {
            return;
        }

        Map<String, Object> body = Collections.singletonMap("data",lopMsgInfoEncrypted);
        String bodyStr = "";
        try {
            bodyStr=objectMapper.writeValueAsString(body);
            logger.info("lopMsgInfoEncrypted: {}", lopMsgInfoEncrypted);
            logger.info("body: {}", bodyStr);
        } catch (JsonProcessingException e) {
            logger.error("saveSurvey body, exception={}", e.getMessage(), e);
            return;
        }
        Optional<SaveLopResult> resultOpt = uowRestTemplate.postForObject(urlSaveSurvey, headersOpt.get(), bodyStr, Collections.emptyMap(), SaveLopResult.class);

        if (!resultOpt.isPresent()) {
            return;
        }

        SaveLopResult result = resultOpt.get();

        logger.info("SaveLopResult: {}", result);
        if(result.getCode() == 200 || "200".equals(result.getCode())){
            Map eventMap =new HashMap();
            eventMap.put("customerId",customerId);
            eventMap.put("event","c_send_lop_result");
            eventMap.put("c_businessId",lopMsgInfo.getBusinessId());
            eventMap.put("c_surveyId",lopMsgInfo.getSurveyId());
            eventMap.put("c_dealerName",lopMsgInfo.getDealerName());
            eventMap.put("c_dealerCode",lopMsgInfo.getDealerId());
            eventMap.put("c_brand",lopMsgInfo.getBrand());
            eventMap.put("c_series",lopMsgInfo.getSeries());
            eventMap.put("c_modelName",lopMsgInfo.getModelName());
            eventMap.put("c_carLastVisit",lopMsgInfo.getCarLastVisit());
            eventMap.put("c_title",lopMsgInfo.getTitle());
            eventMap.put("c_gender",request.getGender());
            eventMap.put("c_pushTimes",lopMsgInfo.getPushTimes());
            eventMap.put("c_cmcCampaignId",lopMsgInfo.getCmcCampiagnId());
            eventMap.put("c_resultCode",result.getCode());
            eventMap.put("c_resultMessage",result.getMsg());
            eventMap.put("c_lopTransferTime",TimeUtils.format(TimeUtils.gtmNow()));
            addEvents(eventMap);
        }
    }

    private void addEvents(Map eventMap) {

        Optional<Map> resultOpt = dmHubApiService.batchPushEvents(eventMap);
        Map resultMap =resultOpt.get();
        try {
            logger.info("saveMsgToLop 增加事件结果：{}。", objectMapper.writeValueAsString(resultMap));
        } catch (JsonProcessingException e) {
            logger.error("saveMsgToLop 增加事件返回值转化异常",e);
        }
    }

    private Optional<HttpHeaders> defaultHeaders(String token) {
        if (StringUtils.isNullOrEmpty(token)) {
            logger.warn("accessToken is null or empty");
            return Optional.empty();
        }
        logger.info("lop token:{}",token);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("token", token);
        return Optional.of(headers);
    }

    private String getAccessToken() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        Map body = new HashMap();
        body.put("appid",appid);
        body.put("secretKey",secretKey);
        Optional<GetTokenResult> resultOpt = uowRestTemplate.postForObject(urlGetToken, headers, body, Collections.emptyMap(), GetTokenResult.class);
        if (!resultOpt.isPresent()) {
            logger.warn("get AccessToken error: result is null");
            return null;
        }
        GetTokenResult result = resultOpt.get();
        if (result.getData() == null || result.getCode() != 200) {
            logger.warn("get AccessToken not success, result={}", result);
            return null;
        }
        String token= result.getData();
        return  token;
    }


    static class Result {
        private Integer code;
        private String msg;

        @Override
        public String toString() {
            return "Result{" +
                    ", code=" + code +
                    ", msg='" + msg + '\'' +
                    '}';
        }
        public Integer getCode() {
            return code;
        }
        public void setCode(Integer code) {
            this.code = code;
        }
        public String getMsg() {
            return msg;
        }
        public void setMsg(String msg) {
            this.msg = msg;
        }
    }

    static class GetTokenResult extends Result {
        private String data;

        @Override
        public String toString() {
            return "GetTokenResult{" +
                    "data=" + data +
                    "} " + super.toString();
        }

        public String getData() {
            return data;
        }

        public void setData(String data) {
            this.data = data;
        }
    }

    static class SaveLopResult extends Result {
        @Override
        public String toString() {
            return "SaveLopResult{" + super.toString() +"}" ;
        }
    }
}
