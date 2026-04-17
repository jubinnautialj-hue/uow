package common

class RespUtils {

    static def errMsg(final int code, final String msg) {
        [code: [errcode: code, errmsg: msg]]
    }



}
