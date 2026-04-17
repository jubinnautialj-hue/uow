package sms

import common.HttpClient
import common.RespUtils
import common.TimeUtils
import constants.Constants
import constants.ErrorCode
import grails.converters.JSON
import grails.gorm.transactions.ReadOnly
import grails.gorm.transactions.Transactional
import groovy.json.JsonSlurper
import org.apache.commons.lang3.ArrayUtils
import org.grails.web.json.JSONObject
import org.joda.time.DateTime
import org.joda.time.format.DateTimeFormat
import org.springframework.beans.factory.annotation.Value
import org.springframework.http.HttpEntity
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpMethod
import org.springframework.http.ResponseEntity
import org.springframework.web.client.RestTemplate
import redis.clients.jedis.Jedis

import java.text.SimpleDateFormat
import java.util.regex.Matcher

import java.util.regex.Pattern

/**
 * 发送模板消息服务。
 */
class SmsService {

    @Value('${ums.sendSmsUrl}')
    String sendSmsUrl

    def commonService
    def rabbitMQService
    def clApiService
    def redisService

    final static int expire = 60 * 60 * 24 * 30 //second


    /**
     * 保存短信模板。
     * @param templateId 模板ID
     * @param templateContent 模板内容
     * @param smsType 短信类型
     * @return
     */
    @Transactional
    def upsert(data) {
        def smsTemplate = SmsTemplate.findOrCreateWhere(code: data.templateId as String)
        smsTemplate.type = data.smsType
        smsTemplate.signature = data.signature
        smsTemplate.tenantId = data.tenantId
        smsTemplate.text = data.templateContent
        smsTemplate.save(flush: true)

        def key = "sms:template:" + data.templateId
        redisService.withRedis { Jedis jedis ->
            def redisResp = jedis.del(key)
            log.info("smsTemplateByType: ${data.templateId} , redis del ($key) resp: $redisResp")
        }
    }

    /**
     * 发送验证码。
     * @param code 验证码
     * @param mobile 目标手机号码
     * @return 发送结果
     */
    def sendVerifyCode(code, mobile) {
        try {
            SmsTemplate smsTemplate = this.getSmsTemplateByType(Constants.SMSTYPE_VERIFYCODE)
            if (!smsTemplate) {
                log.error("method:sendVerifyCode verify code template not found!")
                return RespUtils.errMsg(ErrorCode.DATA_NOT_FOUND, "verify code template not found!")
            }
            SmsNotificationChannel notificationChannel = this.getNotificationChannel(smsTemplate)
            if (!notificationChannel) {
                log.error("method:sendSms  notificationChannel not found with code ${smsTemplate.code}!")
                return RespUtils.errMsg(ErrorCode.DATA_NOT_FOUND, "notificationChannel not found with code ${smsTemplate.code}!")
            }

            def scode = notificationChannel.spCode
            def sLoginName = notificationChannel.loginName
            def sPassword = notificationChannel.passWord

            def personalized = personalized(smsTemplate.text)
            def content = smsTemplate.text
            log.info("sendVerifyCode-personalized: ${personalized}")
            if (personalized) {
                log.info("sendVerifyCode-SmsTemplate: ${smsTemplate.text}")
                def fmTemplate = commonService.getFMTemplate(smsTemplate.text)
                log.info("sendVerifyCode-fmTemplate: ${fmTemplate}")
                def vars = ["code@10": code]
                log.info("sendVerifyCode-vars: ${vars}")
                JSONObject jsonObject = new JSONObject(vars)
                content = commonService.formatMessage(fmTemplate, jsonObject)
            }
            def serialNumber = getSerialNumber()
            def map = [SpCode: "${scode}", LoginName: "${sLoginName}", Password: "${sPassword}", MessageContent: "${content}", UserNumber: "${mobile}", SerialNumber: "${serialNumber}", f: "1"]
            log.info("sendVerifyCode-sms-map: ${map}")


            def res = "result=1&description=发送短信失败&taskid=&faillist=发送短信异常&task_id="
            try {
                res = common.HttpClient.post(sendSmsUrl, map)
            } catch (Exception e1) {
                log.error("send-sms-error, map: ${map as JSON}", e1)
            }
            log.info("sendVerifyCode-sms-mobile:${mobile},serial number:${serialNumber} result:${res}")
            def resMap = HttpClient.stringToMap(res)
            def date = DateTime.now().plusSeconds(10).toString("yyyy-MM-dd HH:mm:ss")
            def eventMap = [customerId: "", externalId: serialNumber, c_batch_id: "", date: date, c_serial_number: serialNumber, c_message_content: content, c_template_id: smsTemplate.code, c_send_time: date, c_send_result: "", c_result_code: resMap.result, c_result_msg: resMap.description, campaign: ""]
            try {
                eventMap = saveSmsRecordResultForSms(resMap, "", serialNumber, mobile, content, smsTemplate.type, smsTemplate.code, "", "")
            } catch (Exception e2) {
                log.error("send-sms-saveSmsRecordResultForSms-error, map: ${map as JSON}", e2)
            }
            eventMap.put("event", "c_sms_send")

            if (eventMap.get("customerId")) {
                def eventResult = clApiService.customerEvents(eventMap)
                log.info("smsReportEventMap:${eventMap as JSON} smsSendResult:${eventResult}")
            }
            return [code: "SUCCESS"]
        } catch (e) {
            log.error("send verify code error:", e)
            return RespUtils.errMsg(ErrorCode.GENERAL_ERROR, "exception occurred during sending verify code.")
        }
        return RespUtils.errMsg(ErrorCode.GENERAL_ERROR, "exception occurred during sending verify code.")
    }

    /**
     * 发送单条短信。
     * @param vars 用于替换短信中变量的值。
     * @param templateCode 模板ID。
     * @param batchId
     * @return
     */
    def sendSms(vars, templateCode, batchId, campaignId) {
        String templateCodeStr = ""
        if (templateCode) {
            templateCodeStr = String.valueOf(templateCode)
        }
        def smsTemplate = this.getSmsTemplate(templateCodeStr)
        if (!smsTemplate) {
            log.error("method:sendSms  template not found with code ${templateCode}!")
            return RespUtils.errMsg(ErrorCode.DATA_NOT_FOUND, "template not found with code ${templateCode}!")
        }

        SmsNotificationChannel notificationChannel = this.getNotificationChannel(smsTemplate)
        if (!notificationChannel) {
            log.error("method:sendSms  notificationChannel not found with code ${templateCode}!")
            return RespUtils.errMsg(ErrorCode.DATA_NOT_FOUND, "notificationChannel not found with code ${templateCode}!")
        }
        def scode = notificationChannel.spCode
        def sLoginName = notificationChannel.loginName
        def sPassword = notificationChannel.passWord

        def mobile = vars._audienceId
        def customerId = ""
        if (vars.id) {
            log.info("logvid:${vars.id}")
            customerId = String.valueOf(vars.id)
        }
        log.info("logcvid:${customerId}")
        if (!mobile) {
            log.error("method:sendSms   mobile not supplied!")
            return RespUtils.errMsg(ErrorCode.MISSING_FIELD, "mobile not supplied!")
        }
        try {
            //"尊敬的客户王生您的验证码为987645"
            def personalized = personalized(smsTemplate.text)
            log.info("sendSms-personalized: ${personalized}")
            def content = smsTemplate.text
            if (personalized) {
                log.info("sendSms-SmsTemplate: ${smsTemplate.text}")
                def fmTemplate = commonService.getFMTemplate(smsTemplate.text)
                log.info("sendSms-fmTemplate: ${fmTemplate}")
                log.info("sendSms-vars: ${vars}")
                content = commonService.formatMessage(fmTemplate, vars)
            }
            def serialNumber = getSerialNumber()

            def map = [SpCode: "${scode}", LoginName: "${sLoginName}", Password: "${sPassword}", MessageContent: "${content}", UserNumber: "${mobile}", SerialNumber: "${serialNumber}", f: "1", customerId: "${customerId}"]
            log.info("sendSms-sms-map: ${map}")


            def res = "result=1&description=发送短信失败&taskid=&faillist=发送短信异常&task_id="
            try {
                res = common.HttpClient.post(sendSmsUrl, map)
            } catch (Exception e1) {
                log.error("send-sms-error, map: ${map as JSON}", e1)
            }
            log.info("send sms mobile:${mobile},serial number:${serialNumber} result:${res}")
            def resMap = HttpClient.stringToMap(res)

            def date = DateTime.now().plusSeconds(10).toString("yyyy-MM-dd HH:mm:ss")
            def eventMap = [customerId: customerId, externalId: serialNumber + customerId, c_batch_id: batchId, date: date, c_serial_number: serialNumber, c_message_content: content, c_template_id: templateCodeStr, c_send_time: date, c_send_result: "", c_result_code: resMap.result, c_result_msg: resMap.description, campaign: campaignId ? campaignId : ""]
            try {
                eventMap = saveSmsRecordResultForSms(resMap, batchId, serialNumber, mobile, content, smsTemplate.type, smsTemplate.code, customerId, campaignId)
            } catch (Exception e2) {
                log.error("send-sms-saveSmsRecordResultForSms-error, map: ${map as JSON}", e2)
            }
            eventMap.put("event", "c_sms_send")
            if (eventMap.get("customerId")) {
                def eventResult = clApiService.customerEvents(eventMap)
                log.info("smsReportEventMap:${eventMap as JSON} smsSendResult:${eventResult}")
            }

            return [code: "SUCCESS"]
        } catch (e) {
            log.error("send sms error:", e)
            return RespUtils.errMsg(ErrorCode.GENERAL_ERROR, "exception occurred during sending message.")
        }
        return RespUtils.errMsg(ErrorCode.GENERAL_ERROR, "exception occurred during sending message.")
    }

    /**
     * 缓存批量短信。
     * @param data
     * @return
     */
    @ReadOnly
    def bufferBatchSms(data) {
        def templateCode = data.templateId
        def batchId = data.batchId
        def template = SmsTemplate.findByCode(templateCode as String)
        if (!template) {
            log.error("method:bufferBatchSms   template not found with code ${templateCode}!")
            return RespUtils.errMsg(ErrorCode.DATA_NOT_FOUND, "template not found with code ${templateCode}!")
        }
        // 验证码不可以群发。
        if (template.type.equals(Constants.SMSTYPE_VERIFYCODE)) {
            log.error("method:bufferBatchSms  verifyCode not support batch send, templateCode:${template.code}, batchId:${batchId}")
            return RespUtils.errMsg(ErrorCode.DATA_NOT_FOUND, "verifyCode not support batch send!")
        }
        def templateText = template.text
        def personalized = personalized(templateText)

        def tenantId = data.tenantId;
        //campaignUuid存储
        def campaignUuidKey = "uow-sms:campaignUuid:${batchId}";
        def campaignId = data.campaignUuid;
        if (campaignId) {
            redisService.withRedis { Jedis jedis ->
                jedis.setex(campaignUuidKey, expire, campaignId)
            }
        }
        // 保证一组消息中包含的号码不超过1000上限。
        log.info("bufferBatchSms-data: ${data}")
        def values = data.data
        values.collate(1000).each { list ->
            def message = [batchId     : batchId,
                           templateCode: templateCode,
                           templateText: templateText,
                           templateType: template.type,
                           personalized: personalized,
                           data        : list]
            log.info("bufferBatchSms-message: ${message}")
            rabbitMQService.sendMessageToConsumer("bmwsms-batch-exchange", "sms_batch_key", message)
            log.info("bufferBatchSms-message-ok")
        }
        return [code: "SUCCESS"]
    }

    /**
     * 批量发送模板短信。
     * @param batch
     */
    def sendBatchSms(batchId, templateType, templateText, boolean personalized, List batch, templateCode) {
        try {
            String templateCodeStr = ""
            if (templateCode) {
                templateCodeStr = String.valueOf(templateCode)
            }
            def smsTemplate = this.getSmsTemplate(templateCodeStr)
            if (!smsTemplate) {
                log.error("method:sendSms  template not found with code ${templateCode}!")
                return RespUtils.errMsg(ErrorCode.DATA_NOT_FOUND, "template not found with code ${templateCode}!")
            }

            SmsNotificationChannel notificationChannel = this.getNotificationChannel(smsTemplate)
            if (!notificationChannel) {
                log.error("method:sendSms  notificationChannel not found with code ${templateCode}!")
                return RespUtils.errMsg(ErrorCode.DATA_NOT_FOUND, "notificationChannel not found with code ${templateCode}!")
            }
            def scode = notificationChannel.spCode
            def sLoginName = notificationChannel.loginName
            def sPassword = notificationChannel.passWord

            def fmTemplate
            if (personalized) {
                fmTemplate = commonService.getFMTemplate(templateText)
            }
            log.info("sendBatchSms-fmTemplate: ${fmTemplate}")

            def campaignUuidKey = "uow-sms:campaignUuid:${batchId}";
            def campaignId;
            redisService.withRedis { Jedis jedis ->
                campaignId = jedis.get(campaignUuidKey)
            }
            log.info("sendBatchSms campaignId: ${campaignId}")
            def eventList = []
            batch.each {
                def mobile = it._audienceId
                def customerId = ""
                if (it.id) {
                    log.info("logitid:${it.id}")
                    customerId = String.valueOf(it.id)
                }
                log.info("logitcid:${customerId}")
                def content = ""
                if (personalized) {
                    content = commonService.formatMessage(fmTemplate, it)
                } else {
                    content = templateText
                }
                def serialNumber = getSerialNumber()
                def map = [SpCode: "${scode}", LoginName: "${sLoginName}", Password: "${sPassword}", MessageContent: "${content}", UserNumber: "${mobile}", SerialNumber: "${serialNumber}", f: "1", customerId: "${customerId}"]
                log.info("sendBatchPerSms-sms-map: SpCode: ${scode}, LoginName: ${sLoginName}, MessageContent: ${content}, UserNumber: ${mobile}, SerialNumber: ${serialNumber}, f: 1, customerId: ${customerId}")
                def res = "result=1&description=发送短信失败&taskid=&faillist=发送短信异常&task_id="
                try {
                    res = common.HttpClient.post(sendSmsUrl, map)
                } catch (Exception e1) {
                    log.error("send-sms-error, map: ${map as JSON}", e1)
                }
                log.info("batchSendPerSms-mobile:${mobile},serial number:${serialNumber} result:${res}")
                def resMap = HttpClient.stringToMap(res)
                def date = DateTime.now().plusSeconds(10).toString("yyyy-MM-dd HH:mm:ss")
                def eventMap = [customerId: customerId, externalId: serialNumber + customerId, c_batch_id: batchId, date: date, c_serial_number: serialNumber, c_message_content: content, c_template_id: templateCodeStr, c_send_time: date, c_send_result: "", c_result_code: resMap.result, c_result_msg: resMap.description, campaign: campaignId ? campaignId : ""]
                try {
                    eventMap = saveSmsRecordResultForSms(resMap, batchId, serialNumber, mobile, content, templateType, templateCodeStr, customerId, campaignId)
                } catch (Exception e2) {
                    log.error("send-sms-saveSmsRecordResultForSms-error, map: ${map as JSON}", e2)
                }
                eventList.add(eventMap)
            }
            eventList.collate(100).each { it ->
                def event = [events: it, commonProps: [event: "c_sms_send"]]
                def eventResult = clApiService.BulkCustomerEvents(event)
                log.info("smsReportEventMap:${event as JSON} smsSendResult:${eventResult}")
            }
        } catch (Exception e) {
            log.error("send-batch-sms-error:", e)
        }
    }

    /**
     * 回执处理
     * 1.收到回执后，更新reportDate，sendResult，errorMsg并推送dm
     * @param list
     * @return
     */
    @Transactional
    def smsReport(List list) {
        try {
            def now = new Date()
            Set reports = []
            def rmap = [:]
            list.each { Map message ->
                def serialNumber = message.serialNumber
                def mobile = message.mobile
                def sendStatus = message.sendStatus
                def sr = SmsRecord.findBySerialNumberAndMobile(serialNumber, mobile)

                def newRecord = new SmsRecord()
                newRecord.properties = sr
                newRecord.reportDate = now
                def isReceive = false
                if (sendStatus == "0") {
                    newRecord.sendResult = Constants.MESSAGE_STATUS_SUCCESS
                    newRecord.errorMsg = "消息发送成功"
                    isReceive = true
                } else {
                    newRecord.sendResult = Constants.MESSAGE_STATUS_FAILED
                    newRecord.errorMsg = "消息发送失败"
                }
                newRecord.save(flush: true)

                def resultMsg = ""
                if (sendStatus) {
                    resultMsg = Constants.smsStatusMapping.get(sendStatus)
                }
                def messageContent = ""
                def templateId = ""
                def customerId = ""
                def batchId = ""
                def sendResult = ""
                if (newRecord.sendResult == Constants.MESSAGE_STATUS_SENDING) {
                    sendResult = "发送中"
                } else if (newRecord.sendResult == Constants.MESSAGE_STATUS_FAILED) {
                    sendResult = "发送失败"
                } else if (newRecord.sendResult == Constants.MESSAGE_STATUS_SUCCESS) {
                    sendResult = "发送成功"
                }
                if (sr != null) {
                    messageContent = sr.messageContent
                    templateId = sr.templateId
                    customerId = sr.customerId
                    batchId = sr.batchId
                } else {
                    log.info("reportSerialNumber:${serialNumber} reportMobile:${mobile} getReportSmsRecordFail")
                }


                String reportDateStr = TimeUtils.dateToString(now, "yyyy-MM-dd HH:mm:ss")
                def reportDateUtcStr = DateTime.parse(reportDateStr, DateTimeFormat.forPattern("yyyy-MM-dd HH:mm:ss")).plusSeconds(20).toString()
                def externalId = serialNumber + customerId

                def campaignUuidKey = "uow-sms:campaignUuid:${batchId}";
                def campaignId;
                redisService.withRedis { Jedis jedis ->
                    campaignId = jedis.get(campaignUuidKey)
                }

                def recieptMap = [customerId: customerId, externalId: externalId, c_batch_id: batchId, date: reportDateUtcStr, c_serial_number: serialNumber, c_message_content: messageContent, c_template_id: templateId, c_report_time: reportDateUtcStr, c_report_result: sendResult, c_result_code: sendStatus, c_result_msg: resultMsg, campaign: campaignId ? campaignId : ""]
                log.info("recieptMap:${recieptMap}")
                def key = serialNumber + mobile
                rmap[key] = recieptMap
                if (rmap.values().size() > 0 && rmap.values().size() % 100 == 0) {
                    //调用批量添加事件api
                    def batchEventMap = [events: rmap.values(), commonProps: [event: "c_sms_reciept"]]
                    def batchEventResult = clApiService.batchpushCustomerEvent(batchEventMap)
                    log.info("recieptApiMap:${batchEventMap} recieptEvent-result:${batchEventResult as JSON}")
                    rmap.clear()
                }

                if (newRecord.msgType != Constants.SMSTYPE_VERIFYCODE) {
                    String sendDateStr = new DateTime(newRecord.sendDate).plusHours(8).toString("yyyy-MM-dd HH:mm:ss")
                    reportDateStr = new DateTime(now).plusHours(8).toString("yyyy-MM-dd HH:mm:ss")
                    def report = [customerId: customerId ? customerId.toLong() : customerId, audienceId: mobile, batchId: newRecord.batchId, reportDate: reportDateStr, isReceive: isReceive, sendDate: sendDateStr, errMessage: newRecord.errorMsg, content: newRecord.messageContent, chargeNum: 1, campaign: campaignId ? campaignId : ""]
                    log.info("sms-reports-map:${report}")
                    reports << report
                }
            }
            if (rmap.values().size() > 0) {
                //调用批量添加事件api
                def batchEventMap = [events: rmap.values(), commonProps: [event: "c_sms_reciept"]]
                def batchEventResult = clApiService.batchpushCustomerEvent(batchEventMap)
                log.info("recieptApiMap:${batchEventMap} recieptEvent-result:${batchEventResult as JSON}")
            }
            if (reports) {
                def data = [type: "sms", reports: reports]
                log.info("sms-reports-data:${data}")
                clApiService.smsReport(data)
            }
        } catch (Exception e) {
            log.error("sms report error:", e)
        }
    }

    /**
     *  本地数据记录并且错误记录直接返给dm
     * 1.短信发送接口会返回faillist，但是result==0（成功）,后续回执不会返回这些号码，所以faillist的直接记录失败并推送dm
     * 2.没有batchid 为短信验证码，有回执，但不会推送dm.
     * @param resMap
     * @param batchId
     * @param serialNumber
     * @param mobile
     * @param content
     * @param type
     * @param templateId
     * @return
     */
    @Transactional
    private saveSmsRecordResultForSms(LinkedHashMap<String, String> resMap, batchId, String serialNumber, String mobile, String content, String type, String templateId, String customerId, String campaignId) {
        log.info("saveSmsRecordResult batchId:${batchId} serialNumber:${serialNumber} mobile:${mobile} content:${content} type:${type} templateId:${templateId} customerId:${customerId} campaignId:${campaignId}")
        def sendResult = ""
        def now = new Date()
        def nowStr = new DateTime(now).plusHours(8).toString("yyyy-MM-dd HH:mm:ss")
        // 0:发送成功
        if (resMap.result == "0") {
            def fails
            if (resMap.faillist) {
                sendResult = "发送失败"
                def failList = resMap.faillist
                fails = failList.split(",")
                fails.each {
                    def sr = new SmsRecord()
                    sr.batchId = batchId
                    sr.serialNumber = serialNumber
                    sr.mobile = it
                    sr.messageContent = content
                    sr.msgType = type
                    sr.sendDate = now
                    sr.reportDate = now
                    sr.errorMsg = "消息发送失败"
                    sr.sendResult = Constants.MESSAGE_STATUS_FAILED
                    sr.templateId = templateId
                    sr.customerId = customerId
                    sr.save(flush: true)
                    log.info("SmsRecordResultSaveSuccess")
                    if (type != Constants.SMSTYPE_VERIFYCODE) {
                        def data = [type: "sms", reports: [[customerId: customerId, audienceId: it, batchId: batchId, reportDate: nowStr, isReceive: false, sendDate: nowStr, errMessage: sr.errorMsg, content: content, chargeNum: 1, campaign: campaignId ? campaignId : ""]]]
                        log.info("saveSmsRecordResult-reports-data: ${data}")
                        clApiService.smsReport(data)
                    }
                }
            }
            if (mobile.contains(",")) {
                def mobiles = mobile.split(",")
                sendResult = "发送中"
                mobiles.each {
                    if (fails) {
                        if (ArrayUtils.contains(fails, it)) {
                            return true
                        }
                    }
                    def sr = new SmsRecord()
                    sr.batchId = batchId
                    sr.serialNumber = serialNumber
                    sr.mobile = it
                    sr.messageContent = content
                    sr.msgType = type
                    sr.sendDate = now
                    sr.sendResult = Constants.MESSAGE_STATUS_SENDING
                    sr.templateId = templateId
                    sr.customerId = customerId
                    sr.save(flush: true)
                    log.info("SmsRecordResultSaveSuccess")
                }
            } else if (!resMap.faillist) {
                sendResult = "发送中"
                def sr = new SmsRecord()
                sr.batchId = batchId
                sr.serialNumber = serialNumber
                sr.mobile = mobile
                sr.messageContent = content
                sr.msgType = type
                sr.sendDate = now
                sr.sendResult = Constants.MESSAGE_STATUS_SENDING
                sr.templateId = templateId
                sr.customerId = customerId
                sr.save(flush: true)
                log.info("SmsRecordResultSaveSuccess")
            }
        } else {
            sendResult = "发送失败"
            // 发送失败,直接返回给dm，
            if (mobile.contains(",")) {
                def mobiles = mobile.split(",")
                mobiles.each {
                    def sr = new SmsRecord()
                    sr.batchId = batchId
                    sr.serialNumber = serialNumber
                    sr.mobile = it
                    sr.messageContent = content
                    sr.msgType = type
                    sr.sendDate = now
                    sr.reportDate = now
                    sr.errorMsg = resMap.description
                    sr.sendResult = Constants.MESSAGE_STATUS_FAILED
                    sr.templateId = templateId
                    sr.customerId = customerId
                    sr.save(flush: true)
                    log.info("SmsRecordResultSaveSuccess")
                    //短信验证码不发送回执
                    if (type != Constants.SMSTYPE_VERIFYCODE) {
                        def data = [type: "sms", reports: [[customerId: customerId, audienceId: it, batchId: batchId, reportDate: nowStr, isReceive: false, sendDate: nowStr, errMessage: resMap.description, content: content, chargeNum: 1, campaign: campaignId ? campaignId : ""]]]
                        log.info("saveSmsRecordResult-error-reports-data: ${data}")
                        clApiService.smsReport(data)
                    }
                }
            } else {
                def sr = new SmsRecord()
                sr.batchId = batchId
                sr.serialNumber = serialNumber
                sr.mobile = mobile
                sr.messageContent = content
                sr.msgType = type
                sr.sendDate = now
                sr.reportDate = now
                sr.errorMsg = resMap.description
                sr.sendResult = Constants.MESSAGE_STATUS_FAILED
                sr.templateId = templateId
                sr.customerId = customerId
                sr.save(flush: true)
                log.info("SmsRecordResultSaveSuccess")
                //短信验证码不发送回执
                if (type != Constants.SMSTYPE_VERIFYCODE) {
                    def data = [type: "sms", reports: [[customerId: customerId, audienceId: mobile, batchId: batchId, reportDate: nowStr, isReceive: false, sendDate: nowStr, errMessage: resMap.description, content: content, chargeNum: 1, campaign: campaignId ? campaignId : ""]]]
                    log.info("saveSmsRecordResult-error-reports-data: ${data}")
                    clApiService.smsReport(data)
                }

            }
        }
        String sendDateStr = TimeUtils.dateToString(now, "yyyy-MM-dd HH:mm:ss")
        String sendDateUtcStr = DateTime.parse(sendDateStr, DateTimeFormat.forPattern("yyyy-MM-dd HH:mm:ss")).plusSeconds(10).toString()
        def externalId = serialNumber + customerId
        def eventMap = [customerId: customerId, externalId: externalId, c_batch_id: batchId, date: sendDateUtcStr, c_serial_number: serialNumber, c_message_content: content, c_template_id: templateId, c_send_time: sendDateUtcStr, c_send_result: sendResult, c_result_code: resMap.result, c_result_msg: resMap.description, campaign: campaignId ? campaignId : ""]
        return eventMap
    }

    /**
     * 判断短信模板内容中是否包含变量。
     * @param text
     * @return
     */
    private def personalized(text) {
        Pattern pattern = Pattern.compile("\\{(.+?)[@|!](.+?)\\}")
        Matcher matcher = pattern.matcher(text as String)
        return matcher.find()
    }

    def getSerialNumber() {
        //格式化当前时间
        SimpleDateFormat sfDate = new SimpleDateFormat("yyyyMMddHHmmssSSS");
        String strDate = sfDate.format(new Date());
        //为了防止高并发重复,再获取3个随机数
        String random = getRandom620(3);
        //最后得到20位订单编号。
        return strDate + random
    }

    /**
     * 获取6-10 的随机位数数字
     * @param length 想要生成的长度
     * @return result
     */
    public static String getRandom620(Integer length) {
        String result = "";
        Random rand = new Random();
        int n = 20;
        if (null != length && length > 0) {
            n = length;
        }
        int randInt = 0;
        for (int i = 0; i < n; i++) {
            randInt = rand.nextInt(10);

            result += randInt;
        }
        return result;
    }

    @Transactional
    def getSmsTemplateByType(type) {
        def resp
        def redisResp
        def key = "sms:template:type:" + type
        redisService.withRedis { Jedis jedis ->
            redisResp = jedis.get(key)
            log.info("smsTemplateByType: ${type} , redis get ($key) resp: $redisResp")
        }
        if (redisResp) {
            resp = new JsonSlurper().parseText(redisResp) as SmsTemplate
        } else {
            def smsTemplate = SmsTemplate.findByType(type)
            log.info("smsTemplateByType: ${type}, impala resp: ${smsTemplate}")

            redisService.withRedis { Jedis jedis ->
                def result = jedis.setex(key, 300, (smsTemplate as JSON).toString())
                log.info("smsTemplateByType: ${type}, redis psetex ($key) resp: $result")
            }
            resp = smsTemplate
        }
        return resp

    }

    @Transactional
    def getSmsTemplate(String templateCode) {
        def resp
        def redisResp
        def key = "sms:template:" + templateCode
        redisService.withRedis { Jedis jedis ->
            redisResp = jedis.get(key)
            log.info("templateCode: ${templateCode} , redis get ($key) resp: $redisResp")
        }
        if (redisResp) {
            resp = new JsonSlurper().parseText(redisResp) as SmsTemplate
        } else {
            def smsTemplate = SmsTemplate.findByCode(templateCode)
            log.info("templateCode: ${templateCode}, impala resp: ${smsTemplate}")

            redisService.withRedis { Jedis jedis ->
                def result = jedis.setex(key, 300, (smsTemplate as JSON).toString())
                log.info("templateCode: ${templateCode}, redis psetex ($key) resp: $result")
            }
            resp = smsTemplate
        }
        return resp
    }

    @Transactional
    def getNotificationChannel(SmsTemplate smsTemplate) {
        def resp
        def redisResp
        def key = "sms:channel:" + smsTemplate.code + smsTemplate.tenantId
        redisService.withRedis { Jedis jedis ->
            redisResp = jedis.get(key)
            log.info("channelCode: ${smsTemplate.code} , redis get ($key) resp: $redisResp")
        }
        if (redisResp) {
            resp = new JsonSlurper().parseText(redisResp) as SmsNotificationChannel
        } else {
            def notificationChannel = SmsNotificationChannel.findBySignatureAndTenantIdAndSmsType(smsTemplate.signature, smsTemplate.tenantId, smsTemplate.type)
            log.info("channelCode: ${smsTemplate.code}, impala resp: ${notificationChannel}")


            def smsNotificationChannel =new SmsNotificationChannel();
            smsNotificationChannel.tenantId=notificationChannel.tenantId
            smsNotificationChannel.signature=notificationChannel.signature
            smsNotificationChannel.smsType=notificationChannel.smsType
            smsNotificationChannel.spCode=notificationChannel.spCode
            smsNotificationChannel.loginName=notificationChannel.loginName
            smsNotificationChannel.dateCreated=notificationChannel.dateCreated
            smsNotificationChannel.lastUpdated=notificationChannel.lastUpdated


            def pwd = notificationChannel.passWord
            def tenantId = notificationChannel.tenantId as String
            def url = "http://uow-common:18023/decodeClCid?str='${pwd}'"
            def header=["accept":"application/json","x_tenant_id":tenantId];
            def resDec = reqHttp(url,null, header);
//            log.info("decode result: ${resDec}")
            def resData = new JsonSlurper().parseText(resDec) as HashMap;
            smsNotificationChannel.passWord=resData.id
            redisService.withRedis { Jedis jedis ->
                def result = jedis.setex(key, 300, (smsNotificationChannel as JSON).toString())
                log.info("channelCode: ${smsTemplate.code}, redis psetex ($key) resp: $result")
            }
            resp = smsNotificationChannel
        }
        return resp
    }

    def reqHttp(String url,String reqStr,Map header){
        RestTemplate restTemplate = new RestTemplate();
        HttpHeaders headers = new HttpHeaders();
        if(header == null){
            return null;
        }
        header.each {
            headers.add(it.key,it.value);
        }

        HttpEntity<String> requestEntity = new HttpEntity<>(reqStr, headers);
        ResponseEntity<String> resEntity = restTemplate.exchange(url.toString(), HttpMethod.GET, requestEntity, String.class);
        return resEntity.getBody();
    }
}
