package bmw

import common.HttpClient

import common.RespUtils
import constants.ErrorCode
import grails.converters.JSON

class SmsController {

    def commonService
    def smsService

    /**
     * 创建模板
     * @return
     */
    def upsertTemplate() {
        def data = request.JSON
        log.info("==request /sms/template: ${data as JSON}")

        def validation = commonService.validateData(data, ["templateContent", "smsType", "templateId"])
        if (validation.code != "SUCCESS") {
            log.error("validate data failed: ${validation as JSON}")
            render validation as JSON
            return
        }

        if (data.smsType != "notification" && data.smsType != "marketing") {
            log.error("templateType not support!")
            render RespUtils.errMsg(ErrorCode.VALIDATION_ERROR, "templateType not support!") as JSON
            return
        }

        smsService.upsert(data.templateId, data.templateContent, data.smsType)
        render([code: "SUCCESS"] as JSON)
    }

    /**
     * 发送短信验证码
     * @return
     */
    def sendVerifyCode() {
        def data = request.JSON
        log.info("==request sms verifyCode: ${data as JSON}")
        def validation = commonService.validateData(data, ["code", "mobile"])
        if (validation.code != "SUCCESS") {
            log.error("validate data failed: ${validation as JSON}")
            render validation as JSON
            return
        }

        render smsService.sendVerifyCode(data.code, data.mobile) as JSON
    }

    /**
     * 单条发短信
     * @return
     */
    def sendSms() {
        def data = request.JSON
        log.info("==request sms send: ${data as JSON}")
        def validation = commonService.validateData(data, ["data", "templateId", "batchId", "audienceIdType"])
        if (validation.code != "SUCCESS") {
            log.error("validate data failed: ${validation as JSON}")
            render validation as JSON
            return
        }

        def vars = data.data
        if (!(vars instanceof Map)) {
            log.error("data must be a map!")
            render RespUtils.errMsg(ErrorCode.WRONG_TYPE, "data must be a map!") as JSON
            return
        }

        render smsService.sendSms(vars, data.templateId, data.batchId) as JSON
    }

    /**
     * 批量发短信
     * @return
     */
    def sendBatchSms() {
        def data = request.JSON
        log.info("==request sms batch: ${data as JSON}")

        def validation = commonService.validateData(data, ["data", "templateId", "batchId"])
        if (validation.code != "SUCCESS") {
            log.error("validate data failed: ${validation as JSON}")
            render validation as JSON
            return
        }

        def vars = data.data

        if (!(vars instanceof List)) {
            log.error("data must be a list!")
            render RespUtils.errMsg(ErrorCode.WRONG_TYPE, "data must be a list!") as JSON
            return
        }


        render smsService.bufferBatchSms(data) as JSON
    }
}
