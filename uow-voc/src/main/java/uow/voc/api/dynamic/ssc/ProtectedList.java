package uow.voc.api.dynamic.ssc;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import uow.voc.config.RequestAttributes;
import uow.voc.constant.ResultCode;
import uow.voc.dto.ApiResult;
import uow.voc.dto.ProtectedListRequest;
import uow.voc.service.ssc.SscApiService;

import javax.validation.Valid;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * @author zc
 */
@RestController(ProtectedList.PATH)
@Validated
public class ProtectedList {
    static final String PATH = "/dynamic/ssc/protected-list";
    private final Logger logger = LoggerFactory.getLogger(this.getClass());
    private final SscApiService sscApiService;

    private static final String TYPE = "type";
    private static final String ACTIVITY_TYPE = "activityType";
    private static final String BRAND = "brand";
    private static final String NAME = "name";
    private static final String CURRENT_PAGE = "currentPage";
    private static final String PAGE_SIZE = "pageSize";


    public ProtectedList(SscApiService sscApiService) {
        this.sscApiService = sscApiService;
    }

    @PostMapping(PATH)
    public ApiResult get(
            @Valid @RequestBody ProtectedListRequest protectedListRequest,
            @RequestAttribute(name = RequestAttributes.REQUEST_ID, required = false) String requestId
    ) {
        logger.info("GET {}, requestId={}, protectedListRequest={}", PATH, requestId, protectedListRequest);
        Map<String, Object> request = new HashMap();
        request.put(TYPE, protectedListRequest.getType());
        request.put(ACTIVITY_TYPE, protectedListRequest.getActivityType());
        request.put(BRAND, protectedListRequest.getBrand());
        request.put(NAME, protectedListRequest.getName());
        request.put(CURRENT_PAGE, protectedListRequest.getPage());
        request.put(PAGE_SIZE, protectedListRequest.getRows());

        Optional<Map> result = sscApiService.getProtectedList(request);
        if (!result.isPresent()) {
            logger.info("requestId={}, protectedListRequest={}, request={}", requestId, protectedListRequest, request);
            return ApiResult.error(ResultCode.ERROR);
        }
        return ApiResult.success(String.valueOf(result.get().get("code")), result.get());
    }
}
