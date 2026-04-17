package bmw

import common.HttpClient
import common.RespUtils
import common.TimeUtils
import constants.Constants
import constants.ErrorCode
import grails.converters.JSON
import grails.gorm.transactions.ReadOnly
import grails.gorm.transactions.Transactional
import org.apache.commons.lang3.ArrayUtils
import org.grails.web.json.JSONObject
import org.joda.time.DateTime
import org.joda.time.format.DateTimeFormat
import org.springframework.beans.factory.annotation.Value

import java.text.SimpleDateFormat
import java.util.regex.Matcher

import java.util.regex.Pattern

/**
 * 发送模板消息服务。
 */
class SmsService {

    @Value('${ums.sendSmsUrl}')
    String sendSmsUrl
    @Value('${ums.spCode}')
    String spCode
    @Value('${ums.loginName}')
    String loginName
    @Value('${ums.password}')
    String password

    @Value('${ums.spMarketCode}')
    String spMarketCode
    @Value('${ums.marketLoginName}')
    String marketLoginName
    @Value('${ums.marketPassword}')
    String marketPassword

    @Value('${kafkaServer.batch.topic}')
    String topic

    def commonService
    def clApiService
    def kafkaProducerService
    /**
     * 保存短信模板。
     * @param templateId 模板ID
     * @param templateContent 模板内容
     * @param smsType 短信类型
     * @return
     */
    @Transactional
    def upsert(templateId, templateContent, smsType) {
        def smsTemplate = SmsTemplate.findOrCreateWhere(code: templateId as String)
        smsTemplate.type = smsType
        smsTemplate.text = templateContent
        smsTemplate.save(flush: true)
    }

    /**
     * 发送验证码。
     * @param code 验证码
     * @param mobile 目标手机号码
     * @return 发送结果
     */
    def sendVerifyCode(code, mobile) {
        try {
            def smsTemplate = SmsTemplate.findByType(Constants.SMSTYPE_VERIFYCODE)
            if (!smsTemplate) {
                log.error("method:sendVerifyCode verify code template not found!")
                return RespUtils.errMsg(ErrorCode.DATA_NOT_FOUND, "verify code template not found!")
            }
            def personalized = personalized(smsTemplate.text)
            def content = smsTemplate.text
            log.info("sendVerifyCode-personalized: ${personalized}")
            if(personalized){
                log.info("sendVerifyCode-SmsTemplate: ${smsTemplate.text}")
                def fmTemplate = commonService.getFMTemplate(smsTemplate.text)
                log.info("sendVerifyCode-fmTemplate: ${fmTemplate}")
                def vars = ["code@10":code]
                log.info("sendVerifyCode-vars: ${vars}")
                JSONObject jsonObject = new JSONObject(vars)
                content = commonService.formatMessage(fmTemplate,jsonObject)
            }
            def serialNumber = getSerialNumber()
            def map = [SpCode:"${spCode}",LoginName:"${loginName}",Password:"${password}",MessageContent:"${content}",UserNumber:"${mobile}",SerialNumber:"${serialNumber}",f:"1"]
            log.info("sendVerifyCode-sms-map: ${map}")
            def res = common.HttpClient.post(sendSmsUrl,map)
            log.info("sendVerifyCode-sms-mobile:${mobile},serial number:${serialNumber} result:${res}")
            def resMap=HttpClient.stringToMap(res)
            saveSmsRecordResultForSms(resMap, "", serialNumber, mobile, content,smsTemplate.type,smsTemplate.code,"")
            return [code: "SUCCESS"]
        } catch (e) {
            log.error("send verify code error:",e)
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
    @Transactional
    def sendSms(vars, templateCode, batchId) {
        def smsTemplate = SmsTemplate.findByCode(templateCode)
        if (!smsTemplate) {
            log.error("method:sendSms  template not found with code ${templateCode}!")
            return RespUtils.errMsg(ErrorCode.DATA_NOT_FOUND, "template not found with code ${templateCode}!")
        }

        def mobile = vars._audienceId
        def customerId=""
        if(vars.id){
            log.info("logvid:${vars.id}")
            customerId=String.valueOf(vars.id)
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
            if(personalized){
                log.info("sendSms-SmsTemplate: ${smsTemplate.text}")
                def fmTemplate = commonService.getFMTemplate(smsTemplate.text)
                log.info("sendSms-fmTemplate: ${fmTemplate}")
                log.info("sendSms-vars: ${vars}")
                content = commonService.formatMessage(fmTemplate, vars)
            }
            def serialNumber = getSerialNumber()
            def scode=spCode
            def sLoginName=loginName
            def sPassword=password
            if(smsTemplate.type == Constants.SMSTYPE_MARKETING){//营销短信
                scode=spMarketCode
                sLoginName=marketLoginName
                sPassword=marketPassword
            }
            def map = [SpCode:"${scode}",LoginName:"${sLoginName}",Password:"${sPassword}",MessageContent:"${content}",UserNumber:"${mobile}",SerialNumber:"${serialNumber}",f:"1",customerId:"${customerId}"]
            log.info("sendSms-sms-map: ${map}")
            def res = common.HttpClient.post(sendSmsUrl,map)
            log.info("send sms mobile:${mobile},serial number:${serialNumber} result:${res}")
            def resMap=HttpClient.stringToMap(res)
            saveSmsRecordResultForSms(resMap, batchId, serialNumber, mobile, content,smsTemplate.type,smsTemplate.code,customerId)
            return [code: "SUCCESS"]
        } catch (e) {
            log.error("send sms error:",e)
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
            kafkaProducerService.send(topic, UUID.randomUUID(), [datas: message])
            log.info("bufferBatchSms-message-ok")
        }
        return [code: "SUCCESS"]
    }

    /**
     * 批量发送模板短信。
     * @param batch
     */
    def sendBatchSms(batchId, templateType, templateText, boolean personalized, List batch,templateCode) {
        try{
            String templateCodeStr=""
            if(templateCode){
                templateCodeStr=String.valueOf(templateCode)
            }
            def scode=spCode
            def sLoginName=loginName
            def sPassword=password
            if(templateType == Constants.SMSTYPE_MARKETING){//营销短信
                scode=spMarketCode
                sLoginName=marketLoginName
                sPassword=marketPassword
            }
            log.info("sendBatchSms-personalized: ${personalized} ")
            // 模板内容中包含变量字符。
            if (personalized) {
                log.info("sendBatchSms-SmsTemplate: ${templateText}")
                def fmTemplate = commonService.getFMTemplate(templateText)
                log.info("sendBatchSms-fmTemplate: ${fmTemplate}")
                batch.each {
                    def mobile = it._audienceId
                    def customerId=""
                    if(it.id){
                        log.info("logitid:${it.id}")
                        customerId=String.valueOf(it.id)
                    }
                    log.info("logitcid:${customerId}")
                    def content = commonService.formatMessage(fmTemplate, it)
                    def serialNumber = getSerialNumber()
                    def map = [SpCode:"${scode}",LoginName:"${sLoginName}",Password:"${sPassword}",MessageContent:"${content}",UserNumber:"${mobile}",SerialNumber:"${serialNumber}",f:"1",customerId:"${customerId}"]
                    log.info("sendBatchPerSms-sms-map: ${map}")
                    def res = common.HttpClient.post(sendSmsUrl,map)
                    log.info("batchSendPerSms-mobile:${mobile},serial number:${serialNumber} result:${res}")
                    def resMap=HttpClient.stringToMap(res)
                    saveSmsRecordResultForSms(resMap, batchId, serialNumber, mobile, content,templateType,templateCodeStr,customerId)
                }
            } else {
                def mobile = batch._audienceId.join(",")
                String customerId=""
                if(batch.id){
                    log.info("logbid:${batch.id}")
                    def cid = batch.id.join(",")
                    log.info("logsplitid:${cid}")
                    customerId=String.valueOf(cid)
                }
                log.info("logcid:${customerId}")
                log.info("send messages by batch: ${templateText} | ${mobile}")
                def content = templateText
                def serialNumber = getSerialNumber()
                def map = [SpCode:"${scode}",LoginName:"${sLoginName}",Password:"${sPassword}",MessageContent:"${content}",UserNumber:"${mobile}",SerialNumber:"${serialNumber}",f:"1",customerId:"${customerId}"]
                log.info("sendBatchSms-sms-map: ${map}")
                def res = common.HttpClient.post(sendSmsUrl,map)
                log.info("batchSendSmsMobile:${mobile},serial number:${serialNumber} result:${res}")
                def resMap=HttpClient.stringToMap(res)
                saveSmsRecordResultForSms(resMap, batchId, serialNumber, mobile, content,templateType,templateCodeStr,customerId)
            }
        }catch (Exception e){
            log.error("send-batch-sms-error:",e)
        }
    }

    /**
     * 回执处理
     * 1.收到回执后，更新reportDate，sendResult，errorMsg并推送dm
     * @param list
     * @return
     */
    @Transactional
    def smsReport(List list){
        try{
            def now = new Date()
            def reports = []
            def rmap=[:]
            list.each { Map message->
                def serialNumber = message.serialNumber
                def mobile = message.mobile
                def sendStatus = message.sendStatus
                def sr  = SmsRecord.findBySerialNumberAndMobile(serialNumber,mobile)
                def newRecord = new SmsRecord()
                newRecord.properties = sr
                newRecord.reportDate = now
                def isReceive = false
                if(sendStatus=="0"){
                    newRecord.sendResult = Constants.MESSAGE_STATUS_SUCCESS
                    newRecord.errorMsg = "消息发送成功"
                    isReceive = true
                }else{
                    newRecord.sendResult = Constants.MESSAGE_STATUS_FAILED
                    newRecord.errorMsg = "消息发送失败"
                }
                newRecord.save(flush:true)
                if(newRecord.msgType!=Constants.SMSTYPE_VERIFYCODE){
                    def report = [audienceId:mobile,batchId:newRecord.batchId,reportDate:newRecord.reportDate,isReceive:isReceive,sendDate:newRecord.sendDate,errMessage:newRecord.errorMsg,content:newRecord.messageContent]
                    log.info("sms-reports-map:${report}")
                    reports << report
                }
                def resultMsg=""
                if(sendStatus){
                    resultMsg=Constants.smsStatusMapping.get(sendStatus)
                }
                def messageContent=""
                def templateId=""
                def customerId=""
                def batchId=""
                def sendResult=""
                if(newRecord.sendResult ==Constants.MESSAGE_STATUS_SENDING){
                    sendResult="发送中"
                }else if(newRecord.sendResult ==Constants.MESSAGE_STATUS_FAILED){
                    sendResult="发送失败"
                }else if(newRecord.sendResult ==Constants.MESSAGE_STATUS_SUCCESS){
                    sendResult="发送成功"
                }
                if (sr !=null){
                     messageContent=sr.messageContent
                     templateId=sr.templateId
                     customerId=sr.customerId
                     batchId=sr.batchId
                }else{
                    log.info("reportSerialNumber:${serialNumber} reportMobile:${mobile} getReportSmsRecordFail")
                }
                String  reportDateStr=TimeUtils.dateToString(now,"yyyy-MM-dd HH:mm:ss")
                def reportDateUtcStr=DateTime.parse(reportDateStr,DateTimeFormat.forPattern("yyyy-MM-dd HH:mm:ss")).plusSeconds(20).toString()
                def externalId=serialNumber+customerId
                def  recieptMap=[customerId:customerId,externalId:externalId,c_batch_id: batchId,date:reportDateUtcStr,c_serial_number:serialNumber,c_message_content:messageContent,c_template_id:templateId,c_report_time:reportDateUtcStr,c_report_result:sendResult,c_result_code:sendStatus,c_result_msg:resultMsg,campagin:""]
                log.info("recieptMap:${recieptMap}")
                def key=serialNumber+mobile
                rmap[key]=recieptMap
                if(rmap.values().size() >0 && rmap.values().size()%100 ==0){
                    //调用批量添加事件api
                    def batchEventMap=[events:rmap.values(),commonProps:[event:"c_sms_reciept"]]
                    def batchEventResult = clApiService.batchpushCustomerEvent(batchEventMap)
                    log.info("recieptApiMap:${batchEventMap} recieptEvent-result:${batchEventResult as JSON}")
                    rmap.clear()
                }
            }
            if(rmap.values().size() >0){
                //调用批量添加事件api
                def batchEventMap=[events:rmap.values(),commonProps:[event:"c_sms_reciept"]]
                def batchEventResult = clApiService.batchpushCustomerEvent(batchEventMap)
                log.info("recieptApiMap:${batchEventMap} recieptEvent-result:${batchEventResult as JSON}")
            }
            if(reports){
                def data = [type:"sms",reports:reports]
                log.info("sms-reports-data:${data}")
                clApiService.smsReport(data)
            }
        }catch (Exception e){
            log.error("sms report error:",e)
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
    private saveSmsRecordResultForSms(LinkedHashMap<String, String> resMap, batchId, String serialNumber, String mobile, String content,String type,String templateId,String customerId) {
        log.info("saveSmsRecordResult batchId:${batchId} serialNumber:${serialNumber} mobile:${mobile} content:${content} type:${type} templateId:${templateId} customerId:${customerId}")
        def sendResult=""
        def now = new Date()
        // 0:发送成功
        if (resMap.result == "0") {
            def fails
            if (resMap.faillist) {
                sendResult="发送失败"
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
                        def data = [type: "sms", reports: [[audienceId: it, batchId: batchId, reportDate: now, isReceive: false, sendDate: now, errMessage: sr.errorMsg, content: content]]]
                        log.info("saveSmsRecordResult-reports-data: ${data}")
                        clApiService.smsReport(data)
                    }
                }
            }
            if (mobile.contains(",")) {
                def mobiles = mobile.split(",")
                sendResult="发送中"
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
                sendResult="发送中"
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
            sendResult="发送失败"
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
                        def data = [type: "sms", reports: [[audienceId: it, batchId: batchId, reportDate: now, isReceive: false, sendDate: now, errMessage: resMap.description, content: content]]]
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
                    def data = [type: "sms", reports: [[audienceId: mobile, batchId: batchId, reportDate: now, isReceive: false, sendDate: now, errMessage: resMap.description, content: content]]]
                    log.info("saveSmsRecordResult-error-reports-data: ${data}")
                    clApiService.smsReport(data)
                }

            }
        }
        String  sendDateStr=TimeUtils.dateToString(now,"yyyy-MM-dd HH:mm:ss")
        String sendDateUtcStr=DateTime.parse(sendDateStr,DateTimeFormat.forPattern("yyyy-MM-dd HH:mm:ss")).plusSeconds(10).toString()
        def externalId=serialNumber+customerId
        def  eventMap=[event:"c_sms_send",customerId:customerId,externalId:externalId,c_batch_id: batchId,date:sendDateUtcStr,c_serial_number:serialNumber,c_message_content:content,c_template_id:templateId,c_send_time:sendDateUtcStr,c_send_result:sendResult,c_result_code:resMap.result,c_result_msg:resMap.description,campagin:""]
        def eventResult = clApiService.pushCustomerEvent(eventMap)
        log.info("serialNumber:${serialNumber} mobile:${mobile} smsReportEventMap:${eventMap} smsSendResult:${eventResult}")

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

    def getSerialNumber(){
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
     * @param length    想要生成的长度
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
}
