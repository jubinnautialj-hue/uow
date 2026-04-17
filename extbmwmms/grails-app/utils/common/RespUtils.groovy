package common

class RespUtils {

    static def errMsg(final int code, final String msg) {
        [error: [code: code.toString(), message: msg]]
    }



}
