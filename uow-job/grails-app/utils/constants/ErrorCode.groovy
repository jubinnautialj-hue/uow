package constants

class ErrorCode {

    static final def SUCCESS = "success"

    static final def GENERAL_INTERNAL_ERROR = 500000

    static final def GENERAL_ERROR = 400000
    static final def VALIDATION_ERROR = 400001
    static final def DATA_NOT_FOUND = 400002
    static final def DUPLICATED_KEY = 400003
    static final def CANNOT_UPDATE = 400004
    static final def MISSING_FIELD = 400005
    static final def WRONG_TYPE = 400006
    static final def OPTIMISTIC_LOCK = 400007
    static final def UNAUTHORIZED = 400008
    static final def ACCESS_DENIED = 400009

    static final def FILE_TOO_LARGE = 400100
    static final def FIELD_TOO_LONG = 400101
    static final def INVALID_DEADLINE = 400102
    static final def FLOWER_NOT_ENOUGH = 400103
    static final def AUTHORITY_NOT_ENOUGH = 400104


    static final def DECRYPT_ERROR = 400105 //解密异常
    static final def MERGE_ERROR = 400106 //合并
    static final def CUSTOMER_FIELD_ERROR = 400107 //客户字段异常
    static final def EVENT_ERROR = 400108 //事件任务异常
    static final def NO_CUSTOMER_ID_ERROR = 400109 //没有cusotmerId异常
    static final def CUSTOMER_UNIONID_ERROR = 400110 //unionid 格式不正确
    static final def LENGTH_ERROR = 400111
    static final def CUSTOMER_MOBILE_ERROR = 400112 //手机号格式不正确
    static final def NO_CDMID_ERROR = 400113 //没有cdmid异常

}
