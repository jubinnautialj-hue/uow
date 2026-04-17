package uow.email.adapter.dto;

public class ApiResult {
    private static final ApiResult SUCCESS = new ApiResult();

    private String code = "SUCCESS";
    private Error error;

    private ApiResult() {
    }

    public static ApiResult success() {
        return SUCCESS;
    }

    public static ApiResult error(String code, String message) {
        ApiResult result = new ApiResult();
        result.setError(new Error(code, message));

        return result;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public Error getError() {
        return error;
    }

    public void setError(Error error) {
        this.error = error;
    }

    static class Error {
        private final String code;
        private final String message;

        public Error(String code, String message) {
            this.code = code;
            this.message = message;
        }

        public String getCode() {
            return code;
        }

        public String getMessage() {
            return message;
        }
    }
}
