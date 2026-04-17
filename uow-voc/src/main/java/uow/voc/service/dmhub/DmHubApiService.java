package uow.voc.service.dmhub;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Service;
import uow.voc.service.ssc.SscApiService;
import uow.voc.service.ssc.SurveyInfo;
import uow.voc.util.TimeUtils;
import uow.voc.util.urt.UowRestTemplate;

import java.time.LocalDateTime;
import java.util.*;

/**
 * @Author jitao
 * @create 2022/3/14 16:11
 */

@Service
public class DmHubApiService {
    private final Logger logger = LoggerFactory.getLogger(this.getClass());
    private final String serverUrl;
    private final String appId;
    private final String appSecret;

    @Autowired
    private DmHubTokenService dmHubTokenService;

    @Autowired
    private UowRestTemplate uowRestTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    public DmHubApiService(@Value("${dmhub.openApi.url}") String url,
                           @Value("${dmhub.openApi.appId}") String appId,
                           @Value("${dmhub.openApi.appSecret}") String appSecret) {
            this.serverUrl=url;
            this.appId=appId;
            this.appSecret=appSecret;
    }

    public Optional<Map<String, Object>> createEventWithCustomerId(long customerId,
                                                                   String event,
                                                                   LocalDateTime date,
                                                                   String campaign,
                                                                   String source,
                                                                   Map<String, Object> attrs) {
        // todo

        return Optional.empty();
    }


    public Optional<Map> batchPushEvents(Map body) {
        String token = dmHubTokenService.getAccessToken();
        if (token == null  || "".equals(token)) {
            logger.info("token is missing!");
            return null;
        }
        HttpHeaders headers = new HttpHeaders();
        headers.add("Content-Type", "application/json");
        String url = serverUrl+"/v2/customerEvents?access_token="+token;
        return uowRestTemplate.postForObject(url, headers, body, Collections.emptyMap(), Map.class);
    }






}
