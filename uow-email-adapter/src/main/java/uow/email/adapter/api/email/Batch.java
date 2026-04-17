package uow.email.adapter.api.email;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import uow.email.adapter.config.RequestAttributes;
import uow.email.adapter.dto.ApiResult;
import uow.email.adapter.dto.BatchSendRequest;
import uow.email.adapter.service.SendService;
import uow.email.adapter.service.TemplateService;
import uow.email.adapter.util.StringUtils;

import javax.validation.Valid;
import java.util.UUID;

@RestController(Batch.PATH)
public class Batch {
    static final String PATH = "/email/batch";
    private final Logger logger = LoggerFactory.getLogger(this.getClass());
    private final SendService sendService;
    private final TemplateService templateService;

    public Batch(SendService sendService,
                 TemplateService templateService) {
        this.sendService = sendService;
        this.templateService = templateService;
    }

    @PostMapping(PATH)
    public ApiResult process(@Valid @RequestBody BatchSendRequest request,
                             @RequestAttribute(name = RequestAttributes.REQUEST_ID, required = false) String requestId) {
        logger.info("POST {}, requestId={}, request={}", PATH, requestId, request);
        if (StringUtils.isNullOrEmpty(requestId)) {
            requestId = UUID.randomUUID().toString().replace("-", "");
        }

        request.setRequestId(requestId);

        if (!templateService.exists(request.getTenantId(), request.getTemplateId())) {
            logger.warn("TemplateId not exists: tenantId={}, templateId={}", request.getTenantId(), request.getTemplateId());

            return ApiResult.error("404", "template not found");
        }

        sendService.batch(request);

        return ApiResult.success();
    }
}
