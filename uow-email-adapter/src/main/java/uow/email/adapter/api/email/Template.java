package uow.email.adapter.api.email;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import uow.email.adapter.dto.ApiResult;
import uow.email.adapter.service.TemplateService;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Positive;
import javax.validation.constraints.Size;

@RestController(Template.PATH)
public class Template {
    static final String PATH = "/email/template";
    private final Logger logger = LoggerFactory.getLogger(this.getClass());
    private final TemplateService templateService;

    public Template(TemplateService templateService) {
        this.templateService = templateService;
    }

    @PostMapping(PATH)
    public ApiResult process(@Valid @RequestBody Request request) {
        logger.info("POST {}, request={}", PATH, request);

        try {
            templateService.save(request.getTenantId(),
                    request.getTemplateId(),
                    request.getSubject(),
                    request.getTemplateContent(),
                    request.getEmailType(),
                    request.getFromName(),
                    request.getAliasName(),
                    request.getReplyTo());
        } catch (Exception e) {
            logger.warn("Exception: {}", e.getMessage());

            return ApiResult.error("4", e.getMessage());
        }

        return ApiResult.success();
    }

    static class Request {

        @NotNull
        @Positive
        private Integer tenantId;

        @NotNull
        @Positive
        private Long templateId;

        @NotBlank
        private String templateContent;

        @Size(min = 1, max = 16)
        private String emailType;

        @Size(min = 1, max = 255)
        private String subject;

        @Size(max = 32)
        private String fromName;

        @Size(max = 64)
        private String aliasName;

        @Size(max = 512)
        private String replyTo;

        @Override
        public String toString() {
            return "Request{" +
                    "tenantId=" + tenantId +
                    ", templateId=" + templateId +
                    ", templateContent='" + templateContent + '\'' +
                    ", emailType='" + emailType + '\'' +
                    ", subject='" + subject + '\'' +
                    ", fromName='" + fromName + '\'' +
                    ", aliasName='" + aliasName + '\'' +
                    ", replyTo='" + replyTo + '\'' +
                    '}';
        }

        public Integer getTenantId() {
            return tenantId;
        }

        public void setTenantId(Integer tenantId) {
            this.tenantId = tenantId;
        }

        public Long getTemplateId() {
            return templateId;
        }

        public void setTemplateId(Long templateId) {
            this.templateId = templateId;
        }

        public String getSubject() {
            return subject;
        }

        public void setSubject(String subject) {
            this.subject = subject;
        }

        public String getTemplateContent() {
            return templateContent;
        }

        public void setTemplateContent(String templateContent) {
            this.templateContent = templateContent;
        }

        public String getEmailType() {
            return emailType;
        }

        public void setEmailType(String emailType) {
            this.emailType = emailType;
        }

        public String getFromName() {
            return fromName;
        }

        public void setFromName(String fromName) {
            this.fromName = fromName;
        }

        public String getAliasName() {
            return aliasName;
        }

        public void setAliasName(String aliasName) {
            this.aliasName = aliasName;
        }

        public String getReplyTo() {
            return replyTo;
        }

        public void setReplyTo(String replyTo) {
            this.replyTo = replyTo;
        }
    }
}
