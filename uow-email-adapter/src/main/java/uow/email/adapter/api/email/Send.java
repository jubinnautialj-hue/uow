package uow.email.adapter.api.email;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import uow.email.adapter.dto.ApiResult;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Positive;
import java.util.Map;

@RestController(Send.PATH)
public class Send {
    static final String PATH = "/email/send";
    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @PostMapping(PATH)
    public ApiResult process(@Valid @RequestBody Request request) {
        logger.info("POST {}, request={}", PATH, request);

        return ApiResult.error("1", "not implemented");
    }

    static class Request {

        @NotNull
        @Positive
        private Integer tenantId;

        private String campaignUuid;

        @NotNull
        @Positive
        private Long templateId;

        @NotBlank
        private String batchId;

        @NotBlank
        private String audienceIdType;

        private String subject;

        @NotNull
        private Map<String, Object> data;

        @Override
        public String toString() {
            return "Request{" +
                    "tenantId=" + tenantId +
                    ", campaignUuid='" + campaignUuid + '\'' +
                    ", templateId=" + templateId +
                    ", batchId='" + batchId + '\'' +
                    ", audienceIdType='" + audienceIdType + '\'' +
                    ", subject='" + subject + '\'' +
                    ", data=" + data +
                    '}';
        }

        public Integer getTenantId() {
            return tenantId;
        }

        public void setTenantId(Integer tenantId) {
            this.tenantId = tenantId;
        }

        public String getCampaignUuid() {
            return campaignUuid;
        }

        public void setCampaignUuid(String campaignUuid) {
            this.campaignUuid = campaignUuid;
        }

        public Long getTemplateId() {
            return templateId;
        }

        public void setTemplateId(Long templateId) {
            this.templateId = templateId;
        }

        public String getBatchId() {
            return batchId;
        }

        public void setBatchId(String batchId) {
            this.batchId = batchId;
        }

        public String getAudienceIdType() {
            return audienceIdType;
        }

        public void setAudienceIdType(String audienceIdType) {
            this.audienceIdType = audienceIdType;
        }

        public String getSubject() {
            return subject;
        }

        public void setSubject(String subject) {
            this.subject = subject;
        }

        public Map<String, Object> getData() {
            return data;
        }

        public void setData(Map<String, Object> data) {
            this.data = data;
        }
    }
}
