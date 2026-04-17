package uow.voc.service.ssc;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import uow.voc.util.TimeUtils;
import uow.voc.util.urt.UowRestTemplate;
import uow.voc.util.urt.UowRestTemplateProperties;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * @Author jitao
 * @create 2022/3/15 18:29
 */
class SscApiServiceTest {
    private static SscApiService sscApiService;

    @BeforeAll
    static void setUp() {
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);
        objectMapper.enable(JsonGenerator.Feature.WRITE_BIGDECIMAL_AS_PLAIN);
        objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        objectMapper.disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
        objectMapper.disable(SerializationFeature.FAIL_ON_EMPTY_BEANS);
        objectMapper.registerModule(new JavaTimeModule());

        UowRestTemplateProperties uowRestTemplateProperties = new UowRestTemplateProperties();

        UowRestTemplate uowRestTemplate = new UowRestTemplate(objectMapper, uowRestTemplateProperties);

        SscApiProperties sscApiProperties = new SscApiProperties();
        sscApiProperties.setTokenHost("https://service-center-api-dev.lingyue-digital.com");
        sscApiProperties.setApiHost("https://business-survey-api-dev.lingyue-digital.com/business");
        sscApiProperties.setApiKey("");
        sscApiProperties.setApiSecret("");
        sscApiProperties.setBcCode("");
        sscApiProperties.setEncryptKey("");

        sscApiService = new SscApiService(objectMapper, uowRestTemplate, sscApiProperties);
    }

    @Test
    void saveSurvey() {
        SurveyInfo surveyInfo = new SurveyInfo();
        surveyInfo.setBusinessId("businessId");
        surveyInfo.setSurveyId("1503990715623931904");
        surveyInfo.setLastName("lastName");
        surveyInfo.setTitle("title");
        surveyInfo.setDealerName("dealerName");
        surveyInfo.setDealerCode("dealerCode");
        surveyInfo.setCdmId("cdmId");
        surveyInfo.setCopId("copId");
        surveyInfo.setTelephone("13800138100");
        surveyInfo.setStartDate(TimeUtils.format(TimeUtils.cstNow()));
        surveyInfo.setCmcCampaignId("CMCCAMPAIGNID");
        surveyInfo.setPushTimes(10);
        surveyInfo.setGroupId("g123");
        surveyInfo.setSegment("s123");
        Map aa=new HashMap();
        aa.put("customerId","111111");
        aa.put("fromStr","test");
        sscApiService.saveSurvey(surveyInfo,aa);
    }

    @Test
    @Disabled
    void getToken() {
        Optional<SscApiService.GetTokenResultData> dataOpt = sscApiService.getToken();

        System.out.println(dataOpt);
    }
}