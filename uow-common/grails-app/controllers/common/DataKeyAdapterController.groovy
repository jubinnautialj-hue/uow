package common

import com.convertlab.errors.CommonErrors
import grails.converters.JSON

class DataKeyAdapterController {

    def dataKeyAdapterService

    /**
     * 带版本号加密
     */
    def encodeClCidWithVer() {
        def parameter = params.id
        if (!parameter) {
            return render(CommonErrors.MISSING_FIELD.errorObject("missing params id") as JSON)
        }
        log.info("[encodeClCidWithVer] begain: ${parameter}")
        def encodedIdStr
        try {
            encodedIdStr = dataKeyAdapterService.simpleEncryptWithVer(parameter)
        } catch (Exception e) {
            log.error("[encode] error: ${e.message}", e)
            throw new Exception([error: e.message] as JSON)
        }
        log.info("[encodeClCidWithVer] after: ${encodedIdStr}")
        render([encodedIdWithVerStr: encodedIdStr] as JSON)
    }
    /**
     * 不带版本号加密
     */
    def encodeClCid() {
        def parameter = params.id
        if (!parameter) {
            return render(CommonErrors.MISSING_FIELD.errorObject("missing params id") as JSON)
        }
        log.info("[encode] begain: ${parameter}")
        def encodedIdStr
        try {
            encodedIdStr = dataKeyAdapterService.simpleEncryptNoVer(parameter)
        } catch (Exception e) {
            log.error("[encode] error: ${e.message}", e)
            throw new Exception([error: e.message] as JSON)
        }
        log.info("[encode] begain: ${parameter}, after: ${encodedIdStr}")
        render([encodedIdStr: encodedIdStr] as JSON)
    }
    /**
     * 单个解密
     */
    def decodeClCid() {
        def parameter = params.str
        log.info("[decode] begain: ${parameter}")
        if (!parameter) {
            return render(CommonErrors.MISSING_FIELD.errorObject("missing params str") as JSON)
        }
        parameter = parameter.replaceAll(" ", "+")
        def res
        try {
            res = dataKeyAdapterService.simpleDecrypt(parameter)
        } catch (Exception e) {
            log.error("[decode] error: ${e.message}", e)

            throw new Exception("${e.message}".toString())
        }

        log.info("[decode] begain: ${parameter}, after: ${res}")

        render([id: res] as JSON)
    }
    /**
     * 不带版本号批量加密
     */
    def batchEncodeClCid() {
        def data = request.JSON

        def lackParams = CheckUtils.checkRequiredParams(["ids"], data)
        if (lackParams) {
            return render(CommonErrors.MISSING_FIELD.errorObject("missing params ${lackParams}") as JSON)
        }
        log.info("[batchEncode] begain: ${data as JSON}")
        if (!(data.ids instanceof List)) {
            return render(CommonErrors.WRONG_TYPE.errorObject("ids must be list") as JSON)
        }
        def res = [:]
        try {
            res = dataKeyAdapterService.batchEncryptNoVer(data.ids)
        } catch (Exception e) {
            log.error("[batchEncode] error: ${e.message}", e)
            throw new Exception([error: e.message] as JSON)
        }
        log.info("[batchEncode] begain: ${data}, after: ${res}")
        render(res as JSON)
    }

}
