package ums86

import freemarker.cache.StringTemplateLoader
import freemarker.template.Configuration
import freemarker.template.Template
import grails.async.Promises
import grails.converters.JSON
import grails.gorm.transactions.Transactional
import mms.BatchReport
import mms.MmsErrorCustomer
import org.apache.commons.lang3.StringUtils
import org.springframework.beans.factory.annotation.Value

import java.util.regex.Pattern
import java.util.stream.Collectors

class DataEncapService {

    def mmsMassSendService
    def dmhubService
    def accessTokenCacheService
    def ums86SendMmsService

    @Value('${lingyue.token}')
    def token

    def dataEncap(customerId, phone, mmsMassSend, mmsTemplate, serialNumber, tenantId, batchPushData, status) {
        def messageBody = [
                type        : "massSend",
                templateId  : mmsMassSend.templateId as Long,
                mmsName     : mmsTemplate.name,
                messageId   : serialNumber,
                batchId     : mmsMassSend.batchId,
                phone       : phone,
                status      : status,
                customerId  : customerId,
                tenantId    : tenantId,
                campaignUuid: mmsTemplate.campaignUuid
        ]
        def req = [
                source     : "mms",
                channelType: "彩信",
//                externalId:DateUtil.timeStampAddRandom()
        ]
        if (messageBody.batchId) {
            req.attr1 = messageBody.batchId //群发的发送批次
        }
        if (messageBody.mmsName) {
            req.contentName = messageBody.mmsName
        }
        if (messageBody.mmsName) {
            req.targetName = messageBody.mmsName
        }
        if (messageBody.templateId) {
            req.targetId = messageBody.templateId
        }
        if (messageBody.customerId) {
            req.customerId = messageBody.customerId
        }
        if (messageBody.campaignUuid) {
            req.campaign = messageBody.campaignUuid
        }

        if (messageBody.sendDate) {
            req.date = messageBody.sendDate.format("yyyy-MM-dd'T'HH:mm:ss'Z'").toString()
        }
        if (batchPushData) {
            batchPushData.events << req
        }
        mmsMassSendService.sendPerson(messageBody)
    }
    /*  获取群发url参数信息
    */

    def freeMarkerURL(templateContent, customers, tenantId) {
        def keyMap = [:]
        def valuesMap = [:]
        def keyList = []
        int num = 0
        def resultList = []
        log.info("=== 模版信息templateContent：${templateContent}===")
        String strAllParam = null;
        String[] arrSplit = null;
        templateContent = templateContent.trim();
        arrSplit = templateContent.split("[?]");
        if (arrSplit.length <= 1) {
            try {
                customers.eachWithIndex { entry, i ->
                    def resultMap = [:]
                    resultMap.put("customerId", entry)
                    resultMap.put("url", templateContent.toString())
                    resultList << resultMap
                }
                log.info("===无参数链接resultList：${resultList as JSON}===")
                return resultList
            } catch (Exception e) {
                log.info("===无参数Exception" + e.message)
                e.printStackTrace()
            }
        }

        (templateContent =~ /\$\{([^\}]*)\}/).each { match ->
            String variable = match[1].toString()
            def param = variable.indexOf("!")
            String key = variable.substring(0, param)
            String defaultValue = variable.substring(param + 2, variable.length() - 1)
            if (key.startsWith("attr")) {
                templateContent = StringUtils.replace(templateContent, key, key.split("\\.")[1])
            }
            keyMap.put(num, key)
            valuesMap.put(num, defaultValue)
            num += 1
        }
        Configuration cfg = new Configuration()
        StringTemplateLoader stringLoader = new StringTemplateLoader()
        stringLoader.putTemplate("myTemplate", templateContent);
        cfg.setTemplateLoader(stringLoader)
        Template template = cfg.getTemplate("myTemplate", "utf-8");
        keyList = keyMap.values()
        def token = accessTokenCacheService.get(tenantId)
        def res = dmhubService.getCustomerAttr(token, customers, keyList.join(','))
        StringWriter writer
        try {
            customers.eachWithIndex { entry, i ->
                def resultMap = [:]
                Map root = new HashMap()
                keyList.eachWithIndex { it, j ->
                    if (it && it.startsWith("attr")) {
                        def attrn = it.split("\\.")[1]
                        if (res.rows[i]["attr"][attrn]) {
                            root.put(attrn, res.rows[i]["attr"][attrn])
                        } else {
                            root.put(attrn, valuesMap.get(j))
                        }
                    } else if (res.rows[i][it]) {
                        root.put(it, res.rows[i][it])
                    } else {
                        root.put(it, valuesMap.get(j))
                    }
                    writer = new StringWriter()
                    template.process(root, writer)
                }
                resultMap.put("customerId", entry)
                resultMap.put("url", writer.toString())
                resultList << resultMap
            }
        } catch (Exception e) {
            e.printStackTrace()
        }
        log.info("=== resultList：${resultList as JSON}===")
        return resultList
    }

    @Transactional
    def sendMms(sendList, tenantId, templateMappings, mmsTemplate, mmsMassSend, serialNumber) {
        sendList.each {
            def batchPushData = [
                    "events"     : [],
                    "commonProps": [
                            "event": "cp_mms_event_send_mms"
                    ]
            ]
            def phones = it.keySet()
            def res
            //组装发送数据
            def dynamicData = ums86SendMmsService.ums86DynamicDatas(tenantId, it, templateMappings)
            //添加短链
            if (mmsTemplate.url) {
                dynamicData = ums86SendMmsService.addUrls(dynamicData, mmsTemplate, tenantId, it, mmsMassSend)
            }
            //发送
            if (templateMappings) {
                res = ums86SendMmsService.um86SendMms(mmsTemplate, dynamicData, serialNumber, null,null)
            } else {
                res = ums86SendMmsService.um86SendMms(mmsTemplate, null, serialNumber, phones,null)
            }
            if (res && res.code == 0) {
                if (res.data.failList) {
                    log.info("=== MMS failed to send and code is 6：${res as JSON} ===")
                    def customerIds = []
                    phones.eachWithIndex { phone, i ->
                        if (res.data.failList.contains(phone)) {
                            dataEncap(it.get(phone), phone, mmsMassSend, mmsTemplate, serialNumber, tenantId, batchPushData, "${res.code}")
                            customerIds << it.get(phone)
                        } else {
                            dataEncap(it.get(phone), phone, mmsMassSend, mmsTemplate, serialNumber, tenantId, batchPushData, "sending")
                        }
                    }
                    log.info("=== MMS failed customerIds：${customerIds as JSON} ===")
                    def sendEventList = batchPushData.events.stream().filter({ event -> !customerIds.contains(event.customerId) }).collect(Collectors.toList())
                    batchPushData = [
                            "events"     : sendEventList,
                            "commonProps": [
                                    "event": "cp_mms_event_send_mms"
                            ]
                    ]
                    log.info("=== MMS failed batchPushData：${batchPushData as JSON} ===")
                } else {
                    log.info("=== MMS success to send and code is 0：${res as JSON} ===")
                    phones.eachWithIndex { phone, i ->
                        dataEncap(it.get(phone), phone, mmsMassSend, mmsTemplate, serialNumber, tenantId, batchPushData, "sending")
                    }
                }
            } else {
                log.info("=== MMS failed to send and code is not 0：${res as JSON} ===")
                phones.eachWithIndex { phone, i ->
                    dataEncap(it.get(phone), phone, mmsMassSend, mmsTemplate, serialNumber, tenantId, batchPushData, "${res.code}")
                }
                return res
            }
            log.info("=== MMS success events: ===")
            //添加发送事件
            dmhubService.batchPushEvents(batchPushData, tenantId)
        }
    }

}
