package uow.voc.service.ssc;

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
import uow.voc.service.dmhub.DmHubApiService;
import uow.voc.util.HashUtils;
import uow.voc.util.IdUtils;
import uow.voc.util.StringUtils;
import uow.voc.util.TimeUtils;
import uow.voc.util.urt.UowRestTemplate;

import javax.annotation.PostConstruct;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * @Author jitao
 * @create 2022/3/14 14:37
 */

@Service
public class SscApiService {
    private static final int MARGIN = 120; // seconds
    private final Logger logger = LoggerFactory.getLogger(this.getClass());
    private final ObjectMapper objectMapper;
    private final UowRestTemplate uowRestTemplate;
    private final String apiKey;
    private final String apiSecret;
    private final String bcCode;
    private final String encryptKey;
    private final String urlGetToken;
    private final String urlSaveSurvey;
    private final String urlGetTypeList;
    private final String urlGetActivityTypeList;
    private final String urlGetProtectedList;

    private String accessToken;
    private Instant validUtil = null;

    @Autowired
    private DmHubApiService dmHubApiService;

    public SscApiService(ObjectMapper objectMapper,
                         UowRestTemplate uowRestTemplate,
                         SscApiProperties sscApiProperties) {
        this.objectMapper = objectMapper;
        this.uowRestTemplate = uowRestTemplate;

        this.apiKey = sscApiProperties.getApiKey();
        this.apiSecret = sscApiProperties.getApiSecret();
        this.bcCode = sscApiProperties.getBcCode();
        this.encryptKey = sscApiProperties.getEncryptKey();
        this.urlGetToken = sscApiProperties.getTokenHost() + "/system/login/apikey";
        this.urlSaveSurvey = sscApiProperties.getApiHost() + "/api/v1/survey/protected/save";
        this.urlGetTypeList = sscApiProperties.getApiHost() + "/api/v1/survey/protected/get-type-list";
        this.urlGetActivityTypeList = sscApiProperties.getApiHost() + "/api/v1/survey/protected/get-activity-type-list";
        this.urlGetProtectedList = sscApiProperties.getApiHost() + "/api/v1/survey/protected/list";

        logger.info("urlGetToken={}, urlSaveSurvey={}", urlGetToken, urlSaveSurvey);
    }

    @PostConstruct
    public synchronized void init() {
        refreshAccessToken();
    }

    @RateLimiter(name = "saveSurvey")
    public void saveSurvey(SurveyInfo surveyInfo, Map eventParam) {
        String surveyInfoJson;
        try {
            surveyInfoJson = objectMapper.writeValueAsString(surveyInfo);
        } catch (JsonProcessingException e) {
            logger.error("saveSurvey, exception={}", e.getMessage(), e);

            return;
        }
        String fromStr = eventParam.get("fromStr").toString();
        logger.info("flow surveyInfo: {} . fromStr:${}", surveyInfo, fromStr);

        String surveyInfoEncrypted;
        try {
            surveyInfoEncrypted = AesEncryptUtils.encrypt(surveyInfoJson, encryptKey);
        } catch (Exception e) {
            logger.error("AesEncryptUtils.encrypt, exception={}", e.getMessage(), e);

            return;
        }

        Optional<HttpHeaders> headersOpt = defaultHeaders();
        if (!headersOpt.isPresent()) {
            return;
        }

        Map<String, Object> body = Collections.singletonMap("surveyInfo", surveyInfoEncrypted);
        Optional<SaveSurveyResult> resultOpt = uowRestTemplate.postForObject(urlSaveSurvey, headersOpt.get(), body, Collections.emptyMap(), SaveSurveyResult.class);

        if (!resultOpt.isPresent()) {
            return;
        }

        SaveSurveyResult result = resultOpt.get();

        logger.info("flow SaveSurveyResult: {}  . fromStr: ${}", result, fromStr);

        if (result.getSuccess() && result.getCode() == 200) {
            addEvents(surveyInfo, result, eventParam);
        }
    }

    @RateLimiter(name = "getTypeList")
    public Optional<Map> getTypeList() {
        Optional<HttpHeaders> headers = defaultHeaders();
        if (!headers.isPresent()) {
            return Optional.empty();
        }
        Optional<Map> resultOpt = uowRestTemplate.getForObject(urlGetTypeList, headers.get(), Collections.emptyMap(), Map.class);
        return resultOpt;
    }

    @RateLimiter(name = "getActivityTypeList")
    public Optional<Map> getActivityTypeList() {
        Optional<HttpHeaders> headers = defaultHeaders();
        if (!headers.isPresent()) {
            return Optional.empty();
        }
        Optional<Map> resultOpt = uowRestTemplate.getForObject(urlGetActivityTypeList, headers.get(), Collections.emptyMap(), Map.class);
        return resultOpt;
    }

    @RateLimiter(name = "getProtectedList")
    public Optional<Map> getProtectedList(Map request) {
        Optional<HttpHeaders> headers = defaultHeaders();
        if (!headers.isPresent()) {
            return Optional.empty();
        }
        Optional<Map> resultOpt = uowRestTemplate.postForObject(urlGetProtectedList, headers.get(), request, Collections.emptyMap(), Map.class);
        return resultOpt;
    }

    private void addEvents(SurveyInfo surveyInfo, SaveSurveyResult result, Map param) {
        Map eventMap = new HashMap();
        eventMap.put("customerId", param.get("customerId").toString());
        eventMap.put("event", "c_sscSaveSurvey");
        eventMap.put("c_businessId", surveyInfo.getBusinessId());
        eventMap.put("c_surveyId", surveyInfo.getSurveyId());
        eventMap.put("c_dealerName", surveyInfo.getDealerName());
        eventMap.put("c_dealderCode", surveyInfo.getDealerCode());
        eventMap.put("c_cmcCampaignId", param.get("campaignId").toString());
        eventMap.put("c_success", result.getSuccess());
        eventMap.put("c_resultMessage", result.getMessage());
        eventMap.put("c_resultCode", result.getCode());

        String startDateStr = surveyInfo.getStartDate();
        String startDate = "";
        if (startDateStr != null) {
            startDate = TimeUtils.format(TimeUtils.timeToDateTime(startDateStr).minusHours(8));
        }
        eventMap.put("c_startDate", startDate);
        String endDateStr = surveyInfo.getEndDate();
        String endDate = "";
        if (endDateStr != null) {
            endDate = TimeUtils.format(TimeUtils.timeToDateTime(endDateStr).minusHours(8));
            eventMap.put("c_endDate", endDate);
        }
        eventMap.put("c_sscType", param.get("fromStr").toString());
        Optional<Map> resultOpt = dmHubApiService.batchPushEvents(eventMap);
        Map resultMap = resultOpt.get();
        try {
            logger.info("增加事件结果：{}。", objectMapper.writeValueAsString(resultMap));
        } catch (JsonProcessingException e) {
            logger.error("增加事件返回值转化异常", e);
        }
    }

    private Optional<HttpHeaders> defaultHeaders() {
        String accessToken = getAccessToken();
        if (StringUtils.isNullOrEmpty(accessToken)) {
            logger.warn("accessToken is null or empty");

            return Optional.empty();
        }

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", "Bearer " + accessToken);
        headers.set("bcCode", bcCode);

        return Optional.of(headers);
    }

    private String getAccessToken() {
        Instant now = Instant.now();
        if (validUtil == null || now.isAfter(validUtil)) { // 如果当前时间已经超出有效期，同步刷新
            refreshAccessToken();
        }

        return accessToken;
    }

    private synchronized void refreshAccessToken() {
        if (validUtil != null && !Instant.now().isAfter(validUtil)) {
            return;
        }

        Optional<GetTokenResultData> dataOpt = getToken();

        if (!dataOpt.isPresent()) {
            return;
        }

        GetTokenResultData data = dataOpt.get();

        logger.info("GetTokenResultData: {}", data);

        accessToken = data.getAccessToken();
        validUtil = Instant.now().plus(data.getExpiresIn() - MARGIN, ChronoUnit.SECONDS);
    }

    Optional<GetTokenResultData> getToken() {
        String timestamp = IdUtils.currentTimeMillis();
        String nonce = IdUtils.uuid();
        String signStr = apiKey + timestamp + nonce + apiSecret;
        String sign = HashUtils.sha256(signStr.toLowerCase());
        logger.info("timestamp: {} ,nonce: {},signStr: {},sign: {}", timestamp, nonce, signStr, sign);
        logger.info("urlGetToken: {}", urlGetToken);
        HttpHeaders headers = new HttpHeaders();
        headers.add("x-ssc-apikey", apiKey);
        headers.add("x-ssc-timestamp", timestamp);
        headers.add("x-ssc-nonce", nonce);
        headers.add("x-ssc-sign", sign);

        Optional<GetTokenResult> resultOpt = uowRestTemplate.postForObject(urlGetToken, headers, null, Collections.emptyMap(), GetTokenResult.class);

        if (!resultOpt.isPresent()) {
            logger.warn("refreshAccessToken error: result is null");

            return Optional.empty();
        }

        GetTokenResult result = resultOpt.get();

        if (result.getSuccess() == null || !result.getSuccess()) {
            logger.warn("refreshAccessToken not success, result={}", result);

            return Optional.empty();
        }

        GetTokenResultData data = result.getData();

        if (data == null) {
            logger.warn("refreshAccessToken error: data is null");

            return Optional.empty();
        }

        return Optional.of(data);
    }

    static class Result {
        private Boolean success;
        private Integer code;
        private String message;

        @Override
        public String toString() {
            return "Result{" +
                    "success=" + success +
                    ", code=" + code +
                    ", message='" + message + '\'' +
                    '}';
        }

        public Boolean getSuccess() {
            return success;
        }

        public void setSuccess(Boolean success) {
            this.success = success;
        }

        public Integer getCode() {
            return code;
        }

        public void setCode(Integer code) {
            this.code = code;
        }

        public String getMessage() {
            return message;
        }

        public void setMessage(String message) {
            this.message = message;
        }
    }

    static class GetTokenResult extends Result {
        private GetTokenResultData data;

        @Override
        public String toString() {
            return "GetTokenResult{" +
                    "data=" + data +
                    "} " + super.toString();
        }

        public GetTokenResultData getData() {
            return data;
        }

        public void setData(GetTokenResultData data) {
            this.data = data;
        }
    }

    static class GetTokenResultData {
        @JsonProperty("access_token")
        private String accessToken;
        @JsonProperty("token_type")
        private String tokenType;
        @JsonProperty("refresh_token")
        private String refreshToken;
        @JsonProperty("expires_in")
        private Integer expiresIn;
        private String scope;
        private String mobile;
        private String userId;

        @Override
        public String toString() {
            return "GetTokenResultData{" +
                    "accessToken='" + accessToken + '\'' +
                    ", tokenType='" + tokenType + '\'' +
                    ", refreshToken='" + refreshToken + '\'' +
                    ", expiresIn=" + expiresIn +
                    ", scope='" + scope + '\'' +
                    ", mobile='" + mobile + '\'' +
                    ", userId='" + userId + '\'' +
                    '}';
        }

        public String getAccessToken() {
            return accessToken;
        }

        public void setAccessToken(String accessToken) {
            this.accessToken = accessToken;
        }

        public String getTokenType() {
            return tokenType;
        }

        public void setTokenType(String tokenType) {
            this.tokenType = tokenType;
        }

        public String getRefreshToken() {
            return refreshToken;
        }

        public void setRefreshToken(String refreshToken) {
            this.refreshToken = refreshToken;
        }

        public Integer getExpiresIn() {
            return expiresIn;
        }

        public void setExpiresIn(Integer expiresIn) {
            this.expiresIn = expiresIn;
        }

        public String getScope() {
            return scope;
        }

        public void setScope(String scope) {
            this.scope = scope;
        }

        public String getMobile() {
            return mobile;
        }

        public void setMobile(String mobile) {
            this.mobile = mobile;
        }

        public String getUserId() {
            return userId;
        }

        public void setUserId(String userId) {
            this.userId = userId;
        }
    }

    static class SaveSurveyResult extends Result {
        private Map<String, Object> data;

        @Override
        public String toString() {
            return "SaveSurveyResult{" +
                    "data=" + data +
                    "} " + super.toString();
        }

        public Map<String, Object> getData() {
            return data;
        }

        public void setData(Map<String, Object> data) {
            this.data = data;
        }
    }
}
