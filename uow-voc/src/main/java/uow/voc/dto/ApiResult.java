package uow.voc.dto;

import uow.voc.constant.ResultCode;

public class ApiResult {
    private static final ApiResult SUCCESS;
    private static final ApiResult FAILED;

    static {
        SUCCESS = new ApiResult();
        SUCCESS.setCode("SUCCESS");

        FAILED = new ApiResult();
        FAILED.setCode("FAILED");
    }

    private String code = "SUCCESS";
    private Object data;
    private String message;

    private ApiResult() {
    }

    public static ApiResult success() {
        return SUCCESS;
    }

    public static ApiResult success(String code, Object object) {
        ApiResult result = new ApiResult();
        result.code = code;
        result.data = object;
        return result;
    }

    public static ApiResult failed() {
        return FAILED;
    }

    public static ApiResult error(String code, String message) {
        ApiResult result = new ApiResult();
        result.code = code;
        result.message = message;
        return result;
    }

    public static ApiResult error(ResultCode resultCode) {
        ApiResult result = new ApiResult();
        result.code = resultCode.code();
        result.message = resultCode.message();
        return result;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public Object getData() {
        return data;
    }

    public void setData(Object data) {
        this.data = data;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

}
