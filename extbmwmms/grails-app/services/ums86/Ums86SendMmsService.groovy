package ums86

import com.convertlab.cd.http.HttpClient
import grails.converters.JSON
import grails.gorm.transactions.Transactional
import org.apache.commons.lang3.StringUtils
import org.springframework.beans.factory.annotation.Value

import java.util.regex.Pattern

class Ums86SendMmsService {

    @Value('${ums86.url}')
    String url

    /*@Value('${marketing.marketing_spCode}')
    String marketing_spCode
    @Value('${marketing.marketing_loginName}')
    String marketing_loginName
    @Value('${marketing.marketing_password}')
    String marketing_password

    @Value('${notification.notification_spCode}')
    String notification_spCode
    @Value('${notification.notification_loginName}')
    String notification_loginName
    @Value('${notification.notification_password}')
    String notification_password*/

    @Value('${lingyue.token}')
    def token

    def dmhubService
    def accessTokenCacheService
    def commonService
    def templateUrlService
    def dataEncapService
    def mmsAccountService

    @Transactional
    def um86SendMms(mmsTemplate, dynamicData, serialNumber, userNumbers, flowId) {
        def spCode
        def loginName
        def password
        log.info("um86SendMms mmsTemplate: ${mmsTemplate as JSON}")
        if (mmsTemplate.sign && mmsTemplate.type && mmsTemplate.tenantId) {
            def mmsAccount = mmsAccountService.getFromCache(mmsTemplate.tenantId, mmsTemplate.type, mmsTemplate.sign)
//            def mmsAccount =  MmsAccount.findByTenantIdAndSignatureAndType(mmsTemplate.tenantId,mmsTemplate.sign,mmsTemplate.type);
            if (!mmsAccount) {
                log.warn("um86SendMms no mmsAccount found with sign: ${message.sign},type: ${message.type},tenantId: ${message.tenantId}")
                return
            }
            spCode = mmsAccount.spCode;
            loginName = mmsAccount.loginName;
//            password = mmsAccountService.getPwdFromCache(mmsAccount.password,mmsAccount.getTenantId() as String);
            password = mmsAccount.password;
        } else {
            log.info("mmsTemplate type tenantId or sign missing")
            return;
        }


        /*if (mmsTemplate.type == "marketing"){
            spCode = marketing_spCode
            loginName = marketing_loginName
            password = marketing_password
        }else if (mmsTemplate.type == "notification"){
            spCode = notification_spCode
            loginName = notification_loginName
            password = notification_password
        }*/
        def req = [
                spCode      : spCode,
                loginName   : loginName,
                password    : password,
                templateId  : mmsTemplate.templateId,
                userNumbers : userNumbers,
                dynamicData : dynamicData,
                serialNumber: serialNumber
        ]
        def mmsUrl = url + "/api/mms/send"
        log.info("Send MMS data:${req as JSON} ,flowId :${flowId == null ? "-1" : flowId}")
        log.info("Send MMS url:${mmsUrl}")
        def res
        try {
            res = HttpClient.postForObject(mmsUrl, req)
        } catch (Exception e) {
            log.warn("彩信发送失败！${e}===,res:${res}===")
            return
        }
        log.info("Send MMS result：${res as JSON}")
        return res
    }

    def ums86DynamicData(tenantId, templateId, phone, customerId, templateMappings) {

        def dynamicData = []
        def rowOne = []
        def leftover = []
        def mmsKeyMap = [:]
        def mmsKey

        if (templateId && phone) {

            templateMappings.eachWithIndex { it, i ->
                rowOne << it.label
                if (it.mmsKey == "mobile") {
                    leftover << phone
                } else {
                    if (it.mmsKey && customerId) {
                        mmsKeyMap[i] = it.mmsKey
                    } else {
                        leftover << it.defaultValue
                    }
                }
            }

            def key
            def attrStr

            if (mmsKeyMap && customerId) {
                log.info("=== mmsKeyMap：${mmsKeyMap as JSON} ========")
                mmsKey = mmsKeyMap.values().join(',')
                def token = accessTokenCacheService.get(tenantId)
                def res = dmhubService.getCustomerAttr(token, customerId, mmsKey)
                templateMappings.eachWithIndex { entry, i ->
                    key = mmsKeyMap.get(i)
                    if (key) {
                        if (key.startsWith("attr")) {
                            attrStr = key.split("\\.")[1]
                            def value = res.rows[0]["attr"][attrStr]
                            if (value) {
                                leftover.add(i, value)
                            } else {
                                leftover.add(i, templateMappings[i].defaultValue)
                            }
                        } else if (res.rows[0][key]) {
                            leftover.add(i, res.rows[0][key])
                        } else {
                            leftover.add(i, templateMappings[i].defaultValue)
                        }
                    }
                }
            }

            dynamicData << rowOne
            dynamicData << leftover
        }

        return dynamicData
    }

    def ums86DynamicDatas(tenantId, sendCustomers, templateMappings) {

        def dynamicData = []
        def rowOne = []
        def mmsKey
        def mmsKeyMap = [:]

        templateMappings.each {
            rowOne << it.label
        }

        dynamicData << rowOne


        log.info("=== sendCustomers : ${sendCustomers as JSON} ===")
        def phones = sendCustomers.keySet()
        def customers = sendCustomers.values() as List

        phones.eachWithIndex { phone, i ->
            def leftover = []
            templateMappings.eachWithIndex { entry, j ->
                if (entry.mmsKey == "mobile") {
                    leftover << phone
                } else {
                    if (entry.mmsKey) {
                        mmsKeyMap[j] = entry.mmsKey
                    } else {
                        leftover << entry.defaultValue
                    }
                }
            }

            dynamicData << leftover
        }
        mmsKey = mmsKeyMap.values().join(',')

        def token = accessTokenCacheService.get(tenantId)
        def res = dmhubService.getCustomerAttr(token, customers, mmsKey)
        def keyStr = ""

        def attrArrs = ""
        def attrStr = ""

        dynamicData.eachWithIndex { leftover, i ->
            if (i != 0) {
                def sendCustomerId
                templateMappings.eachWithIndex { entry, k ->
                    keyStr = mmsKeyMap.get(k)
                    if (entry.mmsKey == "mobile") {
                        sendCustomerId = sendCustomers.get(leftover.get(k))
                    } else {
                        if (keyStr && res.rows[i - 1].id == sendCustomerId) {
                            if (keyStr.startsWith("attr")) {
                                attrStr = keyStr.split("\\.")[1]
                                def value = res.rows[i - 1]["attr"][attrStr]
                                if (value) {
                                    leftover.add(k, value)
                                } else {
                                    leftover.add(k, templateMappings[k].defaultValue)
                                }
                            } else if (res.rows[i - 1][keyStr]) {
                                leftover.add(k, res.rows[i - 1][mmsKeyMap.get(k)])
                            } else {
                                leftover.add(k, templateMappings[k].defaultValue)
                            }
                        }
                    }
                }
            }
        }

        return dynamicData
    }

    def customerAndMobileMap(customerDatas, mmsMassSend, mmsTemplate, serialNumber, tenantId) {
        def errorCustomer = []
        def sendCustomers = [:]
        def sendSize = 100
        def sendList = []
        customerDatas.eachWithIndex { entry, i ->
            if (entry.mobile && mobileRegexp(entry.mobile)) {
                sendCustomers[entry.mobile] = entry.id
                if (sendCustomers.size() == sendSize) {
                    sendList.add(sendCustomers)
                    sendCustomers = [:]
                }
            } else {
                errorCustomer << entry.id
                dataEncapService.dataEncap(entry.id, entry.mobile, mmsMassSend, mmsTemplate, serialNumber, tenantId, null, "1")
            }
        }
        if (sendCustomers.size()) {
            sendList << sendCustomers
        }

        log.info("=== Collection of customers whose mobile phone numbers do not meet the rules：${errorCustomer}  ===")
        log.info("=== send MMS customer and mobile phone number list：${sendList as JSON}  ===")
        return sendList
    }

    Boolean mobileRegexp(mobile) {
        if (Pattern.matches("^(86|1)(3[0-2]|5[5|6]|8[5|6]|4[5|6]|7[1|5|6]|9[6]|6[6|7])\\d{8}\$|^170[4|7|8|9]\\d{7}\$", mobile)) {
            //联通正则
            return true
        } else if (Pattern.matches("^(86|1)(3[4-9]|5[0-2]|5[4]|5[7-9]|7[2|8]|8[2|3|4|7|8]|4[7]|65|9[5|7|8])\\d{8}\$|^170[3|5|6]\\d{7}\$", mobile)) {
            //移动正则
            return true
        } else if (Pattern.matches("^(86|1)(3[3]|5[3]|4[9]|7[3|4|7]|8[0|1|9]|9[0|1|3|9]|6[2|8])\\d{8}\$|^170[0|1|2]\\d{7}\$", mobile)) {
            //电信正则
            return true
        }
        return false
    }

    //拼装url 单发
    def addUrl(dynamicData, url, tenantId, customerId, templateId, name, campaign) {
        //获取参数
        url = template(new URI(url).getPath(), customerId, tenantId)
        log.info("=== url:$url ===")
        //组装短链
        url = commonService.getShortUrl(url, "cp_mms_event_mms_clicked", tenantId, customerId, templateId, name, campaign)

        //添加模板头
        dynamicData.get(0).add(dynamicData.get(0).size(), "短链")
        //添加对应的值
        dynamicData.eachWithIndex { entry, i ->
            if (i != 0) {
                dynamicData.get(i).add(dynamicData.get(i).size(), url)
            }
        }
        return dynamicData
    }

    //拼装url 群发
    def addUrls(dynamicData, mmsTemplate, tenantId, sendCustomers, mmsMassSend) {

        //添加模板头
        dynamicData.get(0).add(dynamicData.get(0).size(), "短链")

        def customers = sendCustomers.values() as List

        def templateUrl = new URI(mmsTemplate.url).getPath()
        log.info("===创建Url模板：$templateUrl====")

        def resultList = dataEncapService.freeMarkerURL(templateUrl, customers, tenantId)
        resultList.eachWithIndex { entry, i ->
            //创建短链
            def shortUrl = commonService.getShortUrl(entry.get("url"), "cp_mms_event_mms_clicked", tenantId, entry.get("customerId"), mmsMassSend.templateId, mmsTemplate.name, mmsTemplate.campaignUuid)
            dynamicData.get(i + 1).add(dynamicData.get(i + 1).size(), shortUrl)
        }

        return dynamicData
    }

    def template(template, customerId, tenantId) {

        def map = [:]

        (template =~ /\$\{([^\}]*)\}/).each { match ->

            String variable = match[1].toString()
            String key = variable.substring(0, variable.indexOf("!"))
            String defaultValue = variable.substring(variable.indexOf("!") + 2, variable.length() - 1)

            if (customerId) {
                def token = accessTokenCacheService.get(tenantId)
                def res = dmhubService.getCustomerAttr(token, customerId, key)
                map.put(key, res.rows[0][key])
            }

            template = StringUtils.replace(template, match[0].toString(), map."$key" ?: "$defaultValue")
        }

        return template
    }
}
