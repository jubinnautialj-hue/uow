package uow.voc.service.lop;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import uow.voc.service.ssc.SscApiProperties;
import uow.voc.service.ssc.SscApiService;
import uow.voc.service.ssc.SurveyInfo;
import uow.voc.util.TimeUtils;
import uow.voc.util.urt.UowRestTemplate;
import uow.voc.util.urt.UowRestTemplateProperties;

import java.util.Optional;

/**
 * @Author jitao
 * @create 2022/3/15 18:29
 */
class LopApiServiceTest {

    private static LopApiService lopApiService;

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

        LopApiProperties lopApiProperties = new LopApiProperties();
        lopApiProperties.setApiUrl("http://10.85.40.70:8082/lopInterfacesApi/questionImport/pushData");
        lopApiProperties.setTokenUrl("http://10.85.40.70:8082/lopInterfacesApi/questionImport/getToken");
        lopApiProperties.setAppid("");
        lopApiProperties.setSecretKey("");
        lopApiService = new LopApiService(objectMapper, uowRestTemplate, lopApiProperties);
    }

    @Test
    void saveSurvey() {
        LopMsgInfo lopMsgInfo = new LopMsgInfo();
        lopMsgInfo.setBusinessId("BusinessId");
        lopMsgInfo.setSurveyId("SurveyId");
        lopMsgInfo.setTitle("title");
        lopMsgInfo.setName("name");
        lopMsgInfo.setGender(1);
        lopMsgInfo.setMobilePhone("mobile***");
        lopMsgInfo.setDealerId("DealerId");
        lopMsgInfo.setDealerName("DealerName");
        lopMsgInfo.setCarLastVisit(TimeUtils.format(TimeUtils.cstNow()));
        lopMsgInfo.setSeries("Series");
        lopMsgInfo.setBrand("Brand");
        lopMsgInfo.setModelName("ModelName");
        lopMsgInfo.setCmcCampiagnId("CmcCampiagnId");
        lopMsgInfo.setPushTimes(10);
        lopMsgInfo.setTransferTime(TimeUtils.format(TimeUtils.cstNow()));
        lopApiService.saveMsgToLop(lopMsgInfo,null);
    }

}