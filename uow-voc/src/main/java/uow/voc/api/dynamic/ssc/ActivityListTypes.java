package uow.voc.api.dynamic.ssc;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RestController;
import uow.voc.config.RequestAttributes;
import uow.voc.constant.ResultCode;
import uow.voc.dto.ApiResult;
import uow.voc.service.ssc.SscApiService;

import java.util.Map;
import java.util.Optional;

/**
 * @author zc
 */
@RestController(ActivityListTypes.PATH)
public class ActivityListTypes {
    static final String PATH = "/dynamic/ssc/activity-list-types";
    private final Logger logger = LoggerFactory.getLogger(this.getClass());
    private final SscApiService sscApiService;

    public ActivityListTypes(SscApiService sscApiService) {
        this.sscApiService = sscApiService;
    }

    @GetMapping(PATH)
    public ApiResult get(
            @RequestAttribute(name = RequestAttributes.REQUEST_ID, required = false) String requestId
    ) {
        logger.info("GET {}, requestId={}", PATH, requestId);
        Optional<Map> result = sscApiService.getActivityTypeList();
        if (!result.isPresent()) {
            logger.error("requestId={}", requestId);
            return ApiResult.error(ResultCode.ERROR);
        }
        return ApiResult.success(String.valueOf(result.get().get("code")), result.get().get("data"));
    }
}
