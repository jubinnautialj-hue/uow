package uow.voc.service.dmhub;


import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Service;
import uow.voc.service.ssc.SscApiService;
import uow.voc.util.HashUtils;
import uow.voc.util.IdUtils;
import uow.voc.util.urt.UowRestTemplate;

import javax.annotation.PostConstruct;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Collections;
import java.util.Optional;

@Service
public class DmHubTokenService {

    private static final int MARGIN = 120; // seconds
    private final Logger logger = LoggerFactory.getLogger(this.getClass());
    private final String serverUrl;
    private final String appId;
    private final String appSecret;

    @Autowired
    private UowRestTemplate uowRestTemplate;


    private String accessToken;
    private Instant validUtil = null;

    public DmHubTokenService(@Value("${dmhub.openApi.url}") String url,
                             @Value("${dmhub.openApi.appId}") String appId,
                             @Value("${dmhub.openApi.appSecret}") String appSecret) {
        this.serverUrl=url;
        this.appId=appId;
        this.appSecret=appSecret;
    }



    public String getAccessToken() {
        Instant now = Instant.now();
        if (validUtil == null || now.isAfter(validUtil)) { // 如果当前时间已经超出有效期，同步刷新
            refreshAccessToken();
        }
        return accessToken;
    }
    @PostConstruct
    public synchronized void init() {
        refreshAccessToken();
    }

    private synchronized void refreshAccessToken() {
        if (validUtil != null && !Instant.now().isAfter(validUtil)) {
            return;
        }
        Optional<GetTokenResult> dataOpt = getToken();

        if (!dataOpt.isPresent()) {
            return;
        }

        GetTokenResult data = dataOpt.get();

        logger.info("DmHub GetTokenResult: {}", data);

        accessToken = data.getAccessToken();
        validUtil = Instant.now().plus(data.getExpiresIn() - MARGIN, ChronoUnit.SECONDS);
    }

    Optional<GetTokenResult> getToken() {

        HttpHeaders headers = new HttpHeaders();
        headers.add("Content-Type", "application/json");

        String extUrl = "/v2/oauth2/token?grant_type=client_credentials&app_id="+appId+"&secret="+appSecret;

        Optional<GetTokenResult> resultOpt = uowRestTemplate.getForObject(serverUrl+extUrl, headers, Collections.emptyMap(), GetTokenResult.class);

        if (!resultOpt.isPresent()) {
            logger.warn("refreshAccessToken error: result is null");
            return Optional.empty();
        }

        GetTokenResult result = resultOpt.get();
        logger.info("获取token：{}。", result);
        return Optional.of(result);
    }

    static class GetTokenResult {
        @JsonProperty("access_token")
        private String accessToken;
        @JsonProperty("expires_in")
        private Integer expiresIn;

        @Override
        public String toString() {
            return "GetTokenResult{" +
                    "accessToken='" + accessToken + '\'' +
                    ", expiresIn=" + expiresIn +
                    '}';
        }

        public String getAccessToken() {
            return accessToken;
        }

        public void setAccessToken(String accessToken) {
            this.accessToken = accessToken;
        }

        public Integer getExpiresIn() {
            return expiresIn;
        }

        public void setExpiresIn(Integer expiresIn) {
            this.expiresIn = expiresIn;
        }
    }
    /*public void refreshToken(){
        uowRestTemplate.getForObject()
        def res = HttpClient.getForObject("${serviceUrl}/security/accesstoken?grant_type=client_credentials&appid=${appId}&secret=${appSecret}")
        log.info("get token result ${res as JSON}")
    }*/

}
