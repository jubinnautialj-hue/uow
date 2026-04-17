package uow.voc.constant;

/**
 * @author zc
 */

public enum ResultCode {
    ERROR("400000", "error");

    ResultCode(String code, String message) {
        this.code = code;
        this.message = message;
    }

    private String code;
    private String message;

    public String code() {
        return this.code;
    }

    public String message() {
        return this.message;
    }
}
