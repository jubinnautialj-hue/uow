package consumer.uow

import common.TimeUtils
import constants.RedisKeys
import grails.converters.JSON
import grails.gorm.transactions.Transactional
import iframe.AttributeMapping
import org.joda.time.DateTime
import org.springframework.beans.factory.annotation.Value
import org.springframework.util.StopWatch
import redis.clients.jedis.Jedis

import java.util.regex.Matcher
import java.util.regex.Pattern
import java.util.stream.Collectors

class UowSyncService {

    @Value('${uow.customerId}')
    String buyerCustomerId

    @Value('${uow.pushAppKey}')
    String pushAppKey

    @Value('${kafkaServer.asyncCustomerList.topic}')
    String asyncCustomerListTopic

    @Value('${kafkaServer.asyncCsvFile.topic}')
    String asyncCsvFileTopic

    @Value('${kafkaServer.cdpIdentityLog.topic}')
    String cdpIdentityLog

    @Value('${uowSyncService.idempotent.enable}')
    private boolean idempotentEnable

    @Value('${uow.tenantId}')
    Integer tenantId

    private final static String SYNC_CDMID_IDEMPOTENT = "sync:cdmid:idempotent:v1"

    def kafkaProducerService

    def cdpApiService

    def uowApiService

    def redisService

    def syncCustomer(Map message) {
        try {
            if (!message.data || message.data.size() < 0) {
                log.warn("syncCustomer message.data < 0")
                return
            }
            def sw = new StopWatch()
            sw.start(message.msg + "(${message.data.size()}):getAttributeBatch")
            def attrMeta = getCdpAttrMapping()
            def attrMap = getAttributeMap(message.data)
            sw.stop()

            sw.start(message.msg + "(${message.data.size()}):getIdMappingBatch")
            def identityMap = getIdentityMap(message.data)
            sw.stop()

            /*try {
                kafkaProducerService.send(cdpIdentityLog, UUID.randomUUID(), [type: message.type, identity: identityMap])
            } catch (Exception e) {
                log.error("return value to file error: ${e.message}", e)
            }*/
            syncCustomerBath(message.msg, message.data, attrMap, attrMeta, identityMap)

            calculatingData(message)
            if (sw.getTotalTimeMillis() > 1000) {
                log.info("[syncCustomerWarning] \n ${sw.prettyPrint()}")
            }
        } catch (Exception e) {
            log.error("syncCustomer error: ${e.message}", e)
        }
    }

    def calculatingData(Map message) {
        if (!message.sourceType) {
            return
        }
        redisService.withRedis { Jedis jedis ->
            if (message.sourceType == "cdm") {
                jedis.incrBy(RedisKeys.IdIncrementalAccept, message.data.size())
                jedis.expire(RedisKeys.IdIncrementalAccept, 2 * 3600)
                if (jedis.get(RedisKeys.IdIncrementalConsumptionTime)) {
                    jedis.set(RedisKeys.IdIncrementalConsumptionTime, TimeUtils.format(8, "yyyy-MM-dd HH:mm:ss"))
                }
            } else if (message.sourceType == "attri") {
                jedis.incrBy(RedisKeys.AttrIncrementalAccept, message.data.size())
                jedis.expire(RedisKeys.AttrIncrementalAccept, 2 * 3600)
                if (jedis.get(RedisKeys.AttrIncrementalConsumptionTime)) {
                    jedis.set(RedisKeys.AttrIncrementalConsumptionTime, TimeUtils.format(8, "yyyy-MM-dd HH:mm:ss"))
                }
            }
        }
    }
    /**
     * @param batchId : 批次Id
     * @param cdmidList : cdmidList
     * @param attrMap : cdp查询的attr列表 Map
     * @param attrMeta : 属性meta
     * @param identityMap : cdp查询的身份列表 Map
     * @return
     */
    def syncCustomerBath(batchId, cdmidList, attrMap, attrMeta, identityMap) {
        def sw = new StopWatch()
        //step1: 查询所有cdmid对应的customerId, 没有customerId则创建客户
        sw.start(batchId + "(${cdmidList.size()}):findCustomerByIdentityBulk")
        HashMap<String, String> customerIdCdmidMap = new HashMap()
        findCustomerByIdentityBulk(customerIdCdmidMap, cdmidList, attrMap, attrMeta, identityMap)
        log.info("findCustomerByIdentityBulk customerIdCdmidMap: ${customerIdCdmidMap as JSON}")
        sw.stop()

        //step2: 查询step1返回的customerIds对应的所有身份信息: [1142136017613127680,c_cdmid,00059d36fbdd59c53f06147980b456@2:["value": "00059d36fbdd59c53f06147980b456@2","type": "c_cdmid","customerId": 1142136017613127680]]
        sw.start(batchId + "(${cdmidList.size()}):findIdentityByCustomerIdBulk")
        HashMap<String, String> customerIdsIdentityMap = new HashMap<>()
        findIdentityByCustomerIdBulk(customerIdsIdentityMap, customerIdCdmidMap)
        log.info("findIdentityByCustomerIdBulk customerIdsIdentityMap: ${customerIdsIdentityMap as JSON}")
        sw.stop()

        //step3: 查询cdp的身份构造Map: [1142136017613127680,c_cdmid,00059d36fbdd59c53f06147980b456@2:["value": "00059d36fbdd59c53f06147980b456@2","type": "c_cdmid","customerId": 1142136017613127680]]
        sw.start(batchId + "(${cdmidList.size()}):findIdentityFromCdpBulk")
        HashMap<String, String> customerIdsIdentityMapFromCdp = new HashMap()
        findIdentityFromCdpBulk(customerIdsIdentityMapFromCdp, customerIdCdmidMap, identityMap)
        log.info("findIdentityFromCdpBulk customerIdsIdentityMapFromCdp: ${customerIdsIdentityMapFromCdp as JSON}")
        sw.stop()

        //step4: 比对, 赋值, 合并 删除，新增map
        sw.start(batchId + "(${cdmidList.size()}):compareIdentity")
        //[{"type":"c_copid","value":"80e7f69f7e76462fbbd295b78987e12c","customerId":1146383314404419584}]
        def customerIdentitiesBulkList = []
        //[{"customer":{"source7":null,"attr20":""},"identity":{"value":"80e7f69f7e76462fbbd295b78987e12c","type":"c_copid"}}]
        def createCustomBulkList = []
        //[{"type":"c_copid","value":"80e7f69f7e76462fbbd295b78987e12c"}]
        def deleteIdentityBulkList = []
        //["df74a140-c96c-4d0b-b237-8e6a0a0035a6"]
        Set deletePushIdlist = []
        //[{"provider":"mybmw","appKey":"cl02a317d02872ef7","pushId":"df74a140-c96c-4d0b-b237-8e6a0a0035a6","os":"android","customerId":1146383314404419584}]
        def createPushIdList = []
        compareIdentityBulk(createPushIdList, deletePushIdlist, deleteIdentityBulkList, createCustomBulkList, customerIdentitiesBulkList, customerIdsIdentityMap, customerIdsIdentityMapFromCdp, customerIdCdmidMap)
        sw.stop()

        log.info("compareIdentityBulk customerIdentitiesBulkList: ${customerIdentitiesBulkList as JSON}")
        log.info("compareIdentityBulk createCustomBulkList: ${createCustomBulkList as JSON}")
        log.info("compareIdentityBulk deleteIdentityBulkList: ${deleteIdentityBulkList as JSON}")
        log.info("compareIdentityBulk deletePushIdlist: ${deletePushIdlist as JSON}")
        log.info("compareIdentityBulk createPushIdList: ${createPushIdList as JSON}")

        if (deleteIdentityBulkList.size() > 0) {
            def iterator = deleteIdentityBulkList.iterator()
            while (iterator.hasNext()) {
                def it = iterator.next()
//                createCustomBulkList.removeAll { customer -> it.type == customer.identity.type && it.value == customer.identity.value }
                customerIdentitiesBulkList.stream().each { creaeIdentity ->
                    if (it.type == creaeIdentity.type && it.value == creaeIdentity.value) {
                        creaeIdentity.forceDelete = true
                        iterator.remove()
                        log.info("syncCustomerBath customerIdentitiesBulkList add forceDelete type " + it.type + " value " + it.value)
                    }
                }
            }
        }

        //step5: 更新attr
        sw.start(batchId + "(${cdmidList.size()}):createCustomerAttr")
        createCustomerAttr(createCustomBulkList, customerIdCdmidMap, attrMeta, attrMap, identityMap)
        sw.stop()

        //step6: 删除
        sw.start(batchId + "(${cdmidList.size()}):deleteIdentity")
        deleteIdentity(deleteIdentityBulkList, deletePushIdlist)
        sw.stop()

        //step7: 更新身份
        sw.start(batchId + "(${cdmidList.size()}):customerIdentities")
        customerIdentities(customerIdentitiesBulkList, createPushIdList)
        sw.stop()
        log.info("[syncCustomerBath] cost ${sw.getTotalTimeMillis()} ms, size: ${cdmidList.size()} \n ${sw.prettyPrint()}")
    }

    def deleteIdentity(deleteIdentityBulkList, deletePushIdlist) {
        if (deleteIdentityBulkList.size() > 0) {
            log.info("syncCustomerBath deleteIdentityBulk size " + deleteIdentityBulkList.size())
            deleteIdentityBulkList.each { it ->
                log.info("syncCustomerBath deleteIdentityBulk type " + it.type + " value " + it.value)
            }
            //批量删除身份
            uowApiService.deleteIdentityBulk(deleteIdentityBulkList)
        }
        if (deletePushIdlist.size() > 0) {
            log.info("syncCustomerBath deletePushIdlist ${deletePushIdlist as JSON} ")
            //批量删除pushid
            uowApiService.pushInfoderegister(deletePushIdlist.join(","))
        }
    }

    def customerIdentities(customerIdentitiesBulkList, createPushIdList) {
        if (customerIdentitiesBulkList.size() > 0) {
            log.info("syncCustomerBath customerIdentitiesBulkList size " + customerIdentitiesBulkList.size())
            customerIdentitiesBulkList.each { it ->
                log.info("syncCustomerBath customerIdentitiesBulkList it ${it as JSON} ")
            }
            //批量添加身份
            uowApiService.customerIdentitiesBulk(customerIdentitiesBulkList)
        }

        if (createPushIdList.size() > 0) {
            log.info("syncCustomerBath pushidList size " + createPushIdList.size())
            createPushIdList.each { it ->
                log.info("syncCustomerBath pushidList it ${it as JSON} ")
            }
            //批量注册pushid
            uowApiService.pushInforegisterBulk(createPushIdList)
        }
    }

    def createCustomerAttr(createCustomBulkList, customerIdCdmidMap, attrMeta, attrMap, identityMap) {
        customerIdCdmidMap.keySet().each { customerId ->
            if (customerIdCdmidMap.get(customerId)) {
                def createCustomerAttr = createCustomerBulk(customerIdCdmidMap.get(customerId), attrMeta, attrMap, identityMap)
                createCustomBulkList.add(createCustomerAttr)
            }
        }
        //批量更新客户
        if (createCustomBulkList.size() > 0) {
            log.info("syncCustomerBath createCustomBulkList size " + createCustomBulkList.size())
            createCustomBulkList.each { it ->
                log.info("syncCustomerBath createCustomBulkList it ${it as JSON} ")
            }
            uowApiService.createCustomerBulk(createCustomBulkList)
        }

    }

    def compareIdentityBulk(createPushIdList, deletePushIdList, deleteIdentityBulkList, createCustomBulkList, customerIdentitiesBulkList, customerIdsIdentityMap, customerIdsIdentityMapFromCdp, cdmidMap) {
        customerIdsIdentityMapFromCdp.keySet().each { identity ->
            def item = customerIdsIdentityMapFromCdp[identity]
            if (!customerIdsIdentityMap[identity]) {
                log.info("identity_type: ${item.type}, not exist:${identity}")
                customerIdentitiesBulkList.add(item)
            }
            if (item.type == "c_usid") {
                def push = [provider: "mybmw", appKey: pushAppKey, pushId: item.value, os: "android", customerId: item.customerId]
                createPushIdList.add(push)
            }
            if (item.type == "c_cdmid") {
                def pushInfo = uowApiService.getByCustomerPushInfo(item.value)
                if (pushInfo && pushInfo.data) {
                    pushInfo.data.each { pushIt -> deletePushIdList.add(pushIt.pushId) }
                }
            }
        }

        customerIdsIdentityMap.keySet().each { identity ->
            def item = customerIdsIdentityMap[identity]
            if (item.type == "c_usid") {
                deletePushIdList.add(item.value)
            }
            if (item.type == "c_cdmid" && cdmidMap.get(item.customerId) != item.value) {
                log.info("syncCustomerBath delete cdmid: ${item as JSON} ")
                deleteIdentityBulkList.add([type: item.type, value: item.value])
            }
            if (!customerIdsIdentityMapFromCdp[identity]) {
                if (item.type != "c_cdmid" && item.type != "wechat-unionid" && item.type != "wechat") {
                    deleteIdentityBulkList.add([type: item.type, value: item.value])
                    log.info("syncCustomerBath db del ${item as JSON} ")
                }
            }
        }

        HashMap unionidcoustomeid = new HashMap()
        HashMap gcidcoustomeid = new HashMap()
        def gcidlist = []
        HashMap copidcoustomeid = new HashMap()
        def copidlist = []
        HashMap usidcoustomeid = new HashMap()
        def usidlist = []
        HashMap usidgicdcpidcoustomeid = new HashMap()
        def openidCustomeridlist = []
        def openidlist = []
        //新增身份list
        if (customerIdentitiesBulkList.size() > 0) {
            customerIdentitiesBulkList.each { it ->
                if (it.type == "wechat-unionid") {
                    log.info("syncCustomerBath wechat-unionid add ${it as JSON} ")
                    def openidlistmap = [type: it.type, value: it.value]
                    openidlist.add(openidlistmap)
                    openidCustomeridlist.add(it.customerId)
                    unionidcoustomeid.put(it.value, it.customerId)
                }
                //新增身份 加入到删除列表  可能再其他客户身上
                if (it.type != "c_cdmid" && it.type != "wechat-unionid" && it.type != "wechat") {
                    def deleteIdentityMap = [type: it.type, value: it.value]
                    deleteIdentityBulkList.add(deleteIdentityMap)
                }

                if (it.type == "c_usid") {
                    deletePushIdList.add(it.value)
                    usidcoustomeid.put(it.value, it.customerId)
                    def usidtmp = [type: it.type, value: it.value]
                    usidlist.add(usidtmp)
                }
                if (it.type == "c_gcid") {
                    gcidcoustomeid.put(it.value, it.customerId)
                    def gcidtmp = [type: it.type, value: it.value]
                    gcidlist.add(gcidtmp)
                }
                if (it.type == "c_copid") {
                    copidcoustomeid.put(it.value, it.customerId)
                    def copidtmp = [type: it.type, value: it.value]
                    copidlist.add(copidtmp)
                }
                if (it.type == "c_gcid" || it.type == "c_copid" || it.type == "c_usid") {
                    usidgicdcpidcoustomeid.put(it.type + it.value, it.customerId)
                }
            }
        }
        log.info("syncCustomerBath usidgicdcpidcoustomeid ${usidgicdcpidcoustomeid as JSON} ")
        //如果gcid是其他客户的属性，删除掉
        if (gcidcoustomeid.size() > 0) {
            def findCustomerres = uowApiService.findCustomerByIdentityBulk(gcidlist)
            if (findCustomerres.data != null && findCustomerres.data.size() > 0) {

                //已存在
                if (findCustomerres.data instanceof List) {
                    findCustomerres.data.each { findCustomerit ->
                        if (findCustomerit instanceof Map) {
                            if (findCustomerit.containsKey("customer")) {
                                if (findCustomerit.customer.id != gcidcoustomeid.get(findCustomerit.identity.value)) {
                                    def attrtmp = [source7: findCustomerit.customer.source7, attr14: ""]
                                    def identmp = [value: findCustomerit.identity.value, type: findCustomerit.identity.type]
                                    def custmp = [customer: attrtmp, identity: identmp]
                                    log.info("syncCustomerBath  gcid attr  ${custmp as JSON} ")
//                                    createCustomBulkList.add(custmp)
                                    uowApiService.createCustomer(custmp)
                                }
                            }
                        }
                    }
                }
            }
        }

        //如果copid是其他客户的属性，删除掉
        if (copidcoustomeid.size() > 0) {
            def findCustomerres = uowApiService.findCustomerByIdentityBulk(copidlist)
            if (findCustomerres.data != null && findCustomerres.data.size() > 0) {

                //已存在
                if (findCustomerres.data instanceof List) {
                    findCustomerres.data.each { findCustomerit ->
                        if (findCustomerit instanceof Map) {
                            if (findCustomerit.containsKey("customer")) {
                                if (findCustomerit.customer.id != copidcoustomeid.get(findCustomerit.identity.value)) {
                                    def attrtmp = [source7: findCustomerit.customer.source7, attr20: ""]
                                    def identmp = [value: findCustomerit.identity.value, type: findCustomerit.identity.type]
                                    def custmp = [customer: attrtmp, identity: identmp]
                                    log.info("syncCustomerBath  copid attr  ${custmp as JSON} ")
//                                    createCustomBulkList.add(custmp)
                                    uowApiService.createCustomer(custmp)
                                }
                            }
                        }
                    }
                }
            }
        }


        //如果usid是其他客户的属性，删除掉
        if (usidcoustomeid.size() > 0) {
            def findCustomerres = uowApiService.findCustomerByIdentityBulk(usidlist)
            if (findCustomerres.data != null && findCustomerres.data.size() > 0) {

                //已存在
                if (findCustomerres.data instanceof List) {
                    findCustomerres.data.each { findCustomerit ->
                        if (findCustomerit instanceof Map) {
                            if (findCustomerit.containsKey("customer")) {
                                if (findCustomerit.customer.id != usidcoustomeid.get(findCustomerit.identity.value)) {
                                    def attrtmp = [source7: findCustomerit.customer.source7, attr30: ""]
                                    def identmp = [value: findCustomerit.identity.value, type: findCustomerit.identity.type]
                                    def custmp = [customer: attrtmp, identity: identmp]
                                    log.info("syncCustomerBath usid attr  ${custmp as JSON} ")
//                                    createCustomBulkList.add(custmp)
                                    uowApiService.createCustomer(custmp)
                                }
                            }
                        }
                    }
                }
            }
        }


        HashSet identihascreate = new HashSet()
        //查询需要合并的微信身份
        def openidmergeList = []
        def openidmergeList2 = []
        if (openidlist.size() > 0) {
            //判断openid已绑定在其他客户
            def openidlistres = uowApiService.findCustomerByIdentityBulk(openidlist)
            if (openidlistres.data != null && openidlistres.data.size() > 0) {

                //已存在
                if (openidlistres.data instanceof List) {
                    openidlistres.data.each { openidit ->
                        if (openidit instanceof Map) {
                            if (openidit.containsKey("customer")) {
                                if (openidit.customer.id != unionidcoustomeid.get(openidit.identity.value)) {
                                    def openidcustomid = [customerIds: [openidit.customer.id]]
                                    //查询客户身份
                                    def openidlistidentityres = uowApiService.bulkGetByCustomerId(openidcustomid)
                                    if (!openidlistidentityres) {
                                        return
                                    }
                                    log.info("syncCustomerBath customer more info ${openidlistidentityres as JSON} ")
                                    //客户有多个身份
                                    int openitdelete = 0

                                    if (openidlistidentityres.data.size() == 1) {
                                        def addopenidMap = [type: "wechat-unionid", value: openidit.identity.value, wechatunionid: openidit.identity.value]
                                        log.info("syncCustomerBath unionid merge ${addopenidMap as JSON} ")
                                        //只有unionid 客户AB合并
                                        openidmergeList2.add(addopenidMap)
                                        //客户A添加身份时不再增加微信身份
                                        identihascreate.add(openidit.identity.value)
                                        //进行合并操作 不进行删除unionid
                                        openitdelete = 2
                                    }
                                    if (openidlistidentityres.data.size() == 2) {

                                        //删除unionid
                                        openitdelete = 1
                                        for (itidentity in openidlistidentityres.data) {
                                            if (itidentity.type == "wechat" && openitdelete != 2) {

                                                //解绑openid
                                                //def deleteIdentityMap = [type: itidentity.type, value: itidentity.value]
                                                //uowApiService.deleteIdentity(deleteIdentityMap)
                                                def addopenidMap = [type: "wechat-unionid", value: openidit.identity.value, wechatunionid: openidit.identity.value]
                                                log.info("syncCustomerBath wechat1 del ${addopenidMap as JSON} ")
                                                //只有unionid,openid身份 客户AB合并
                                                openidmergeList2.add(addopenidMap)
                                                //进行合并操作，不删除unioid
                                                openitdelete = 2
                                                //客户A添加身份时不再增加微信身份
                                                identihascreate.add(itidentity.value)
                                                identihascreate.add(openidit.identity.value)
                                                //uowApiService.deleteCustomer(itidentity.customerId)
                                            }
                                        }

                                    }
                                    if (openidlistidentityres.data.size() > 2) {
                                        //删除unionid
                                        openitdelete = 1


                                        for (itidentity in openidlistidentityres.data) {
                                            if (itidentity.type == "wechat" && openitdelete != 2) {
                                                def addopenidMap = [type: "wechat", value: itidentity.value, wechatunionid: openidit.identity.value]
                                                log.info("syncCustomerBath wechat2 del ${addopenidMap as JSON} ")
                                                openidmergeList.add(addopenidMap)
                                                //客户A添加身份时不再增加微信身份
                                                identihascreate.add(itidentity.value)
                                                identihascreate.add(openidit.identity.value)
                                                //进行解绑合并操作，不删除unionid
                                                openitdelete = 2
                                            }
                                        }
                                    }
                                    //删除unionid
                                    if (openitdelete == 1) {
                                        log.info("syncCustomerBath unionid del ${openidit as JSON} ")
                                        //删除unionid
                                        def deleteIdentityMap = [type: "wechat-unionid", value: openidit.identity.value]
                                        uowApiService.deleteIdentity(deleteIdentityMap)
                                    }
                                } else {
                                    def openidcustomid = [customerIds: [openidit.customer.id]]
                                    //查询客户身份
                                    def openidlistidentityres = uowApiService.bulkGetByCustomerId(openidcustomid)
                                    if (!openidlistidentityres) {
                                        return
                                    }
                                    openidlistidentityres.data.each { itidentity ->
                                        if (itidentity.type == "wechat-unionid" || itidentity.type == "wechat") {
                                            identihascreate.add(itidentity.value)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        //解绑自身uninid
        openidCustomeridlist.each { it ->
            //客户A身上已经有其他微信身份 解绑
            log.info("syncCustomerBath  openidCustomeridlist customerid ${it} ")
            unbindunoidopenid(customerIdentitiesBulkList, it)
        }
        if (openidmergeList.size() > 0) {
            HashMap openidmap = new HashMap()
            customerIdentitiesBulkList.each { it ->
                if (it.type == "wechat-unionid") {
                    openidmap.put(it.value, it.customerId)
                }
            }
            openidmergeList.each { it ->
                def customerId = openidmap.get(it.wechatunionid)

                //客户A身上已经有其他微信身份 解绑
                //unbindunoidopenid(customerIdentitiesBulkList, customerId)


                def deleteIdentityMap = [openid: it.value, unionid: it.wechatunionid]
                log.info("syncCustomerBath unbinding it ${deleteIdentityMap as JSON} ")
                def res = uowApiService.unbinding(deleteIdentityMap)
                if (res.customerId) {
                    if (!cdmidMap.get(customerId as Long)) {
                        log.info("cdmidMap not found customerId ${customerId as Long} cdmidMap ${cdmidMap as JSON}")
                    }
                    def wechatadd = [from: [identityType: res.identities[0].type, identityValue: res.identities[0].value], to: [identityType: "c_cdmid", identityValue: cdmidMap.get(customerId as Long)]]
                    log.info("syncCustomerBath openidmergeList it ${wechatadd as JSON} ")
                    uowApiService.mergeByIdentity(wechatadd)
                } else {
                    log.info("syncCustomerBath openidmergeList del it ${it as JSON} ")
                    deleteIdentityBulkList.add([type: "wechat", value: it.value])
                    deleteIdentityBulkList.add([type: "wechat-unionid", value: it.wechatunionid])
                    identihascreate.remove(it.value)
                    identihascreate.remove(it.wechatunionid)
                    def openidadd = ["type": "wechat", "customerId": customerId, "value": it.value]
                    customerIdentitiesBulkList.add(openidadd)
                }

            }
        }

        //合并
        if (openidmergeList2.size() > 0) {
            //获取客户A上unionid对应的客户id
            HashMap openidmap = new HashMap()
            customerIdentitiesBulkList.each { it ->
                if (it.type == "wechat-unionid") {
                    openidmap.put(it.value, it.customerId)
                }
            }
            openidmergeList2.each { it ->
                log.info("syncCustomerBath merge unionid " + it.wechatunionid)
                def customerId = openidmap.get(it.wechatunionid)

                //从客户B身上的unionid身份合并到客户A身上的cdmid身份
                def wechatadd = [from: [identityType: it.type, identityValue: it.value], to: [identityType: "c_cdmid", identityValue: cdmidMap.get(customerId as Long)]]
                log.info("syncCustomerBath  openidmergeList2 it ${wechatadd as JSON} ")
                uowApiService.mergeByIdentity(wechatadd)

            }
        }

        //查询只有gcid copid usid
        def checkonemap = []
        deleteIdentityBulkList.each { it ->
            if (it.type == "c_gcid" || it.type == "c_copid" || it.type == "c_usid") {
                def checkone = [type: it.type, value: it.value]
                checkonemap.add(checkone)
            }
        }

        def checkonelist = []
        //判断只有gcid,copid,usid一个身份
        if (checkonemap.size() > 0) {
            def checkonemapcustomers = uowApiService.findCustomerByIdentityBulk(checkonemap)

            if (checkonemapcustomers.data != null && checkonemapcustomers.data.size() > 0) {
                //已存在
                if (checkonemapcustomers.data instanceof List) {
                    checkonemapcustomers.data.each { checkone ->
                        if (checkone instanceof Map) {
                            if (checkone.containsKey("customer")) {
                                def customerIdcheckone = checkone.customer.id
                                def customerIdsMapcheckone = [customerIds: [customerIdcheckone]]
                                def respcheckone = uowApiService.bulkGetByCustomerId(customerIdsMapcheckone)
                                if (!respcheckone) {
                                    return
                                }
                                if (respcheckone.data.size() == 1) {
                                    def checkonemaptmp = [type: checkone.identity.type, value: checkone.identity.value, customerId: customerIdcheckone]
                                    checkonelist.add(checkonemaptmp)
                                }
                            }
                        }
                    }
                }
            }
        }


        if (checkonelist.size() > 0) {
            //只有gcid copid usid 合并
            def checkonetypevaluemap = [:]
            checkonelist.each { it ->

                String comtomerid = usidgicdcpidcoustomeid.get(it.type + it.value)
                log.info("syncCustomerBath checkonelist comtomerid: ${comtomerid} ")
                log.info("cdmidMap: ${cdmidMap}")
                String cdmidvalue = cdmidMap.get(comtomerid as Long)
                log.info("syncCustomerBath checkonelist cdmidvalue: ${cdmidvalue} ")
                def demerge = [from: [identityType: it.type, identityValue: it.value], to: [identityType: "c_cdmid", identityValue: cdmidvalue]]
                log.info("syncCustomerBath checkonelist merge it ${demerge as JSON} ")
                uowApiService.mergeByIdentity(demerge)

                checkonetypevaluemap.put(it.type + it.value, "")
            }

            //deletelist删除只有gcid usid copid
            def deletelistnew = []
            deleteIdentityBulkList.each { it ->
                if (checkonetypevaluemap.get(it.type + it.value) == null) {
                    def demap = [type: it.type, value: it.value]
                    deletelistnew.add(demap)
                }
            }
            deleteIdentityBulkList = deletelistnew
        }

        if (identihascreate.size() > 0) {
            def customerIdentitiesBulkListnew = []
            customerIdentitiesBulkList.each { it ->
                if (!identihascreate.contains(it.value)) {
                    customerIdentitiesBulkListnew.add(it)
                }
            }
            customerIdentitiesBulkList = customerIdentitiesBulkListnew
        }
    }

    def findIdentityFromCdpBulk(customerIdsIdentityMapFromCdp, customerIdCdmidMap, identityMap) {
        customerIdCdmidMap.keySet().each { customerId ->
            identityMap.get(customerIdCdmidMap[customerId]).each { it ->
                def identity = [:]
                if (it.idType == "mobilenumber" || it.idType == "email") {
                    return
                }
                identity.type = identityMatching(it.idType)
                identity.value = it.idValue
                identity.customerId = customerId
                customerIdsIdentityMapFromCdp.put([identity.customerId, identity.type, identity.value].join(","), identity)
            }
            customerIdsIdentityMapFromCdp.put([customerId, "c_cdmid", customerIdCdmidMap[customerId]].join(","), ["type": "c_cdmid", "value": customerIdCdmidMap[customerId], "customerId": customerId])
        }
    }

    def identityMatching(type) {
        def identityType
        if (type == "unionid") {
            identityType = "wechat-unionid"
        } else if (type == "openid") {
            identityType = "wechat"
        } else {
            identityType = "c_" + type
        }
        return identityType
    }

    def findCustomerByIdentityBulk(cdmidCustomerIdMap, cdmidList, attrMap, attrMeta, identityMap) {
        Set<String> existCdmidList = []
        Set<String> failedCdmidList = []
        List<Map<String, String>> identityList = []

        try {
            //设置cdmid缓存,
            cdmidList.each { cdmid ->
                redisService.withRedis { jedis ->
                    String flag = null
                    String key = SYNC_CDMID_IDEMPOTENT + cdmid
                    flag = jedis.get(key)
                    if (flag == null) {
                        jedis.set(key, "1")
                        jedis.expire(key, 8 * 3600)
                        identityList.add([type: "c_cdmid", value: cdmid])
                        log.info("findCustomerByIdentityBulk set cache: ${cdmid}")
                    } else {
                        log.warn("findCustomerByIdentityBulk cached ${cdmid}")
                    }
                }
            }
            if (!identityList) {
                log.warn("findCustomerByIdentityBulk cached return")
                return
            }
            def customers = uowApiService.findCustomerByIdentityBulk(identityList)
            //已存在的cdmid
            customers.data.each { it ->
                if (it.identity.customerId) {
                    existCdmidList.add(it.identity.value)
                    cdmidCustomerIdMap.put(it.identity.customerId, it.identity.value)
                }
            }

            //不存客户新建
            cdmidList.each { cdmid ->
                if (!existCdmidList.contains(cdmid)) {
                    def customer = createCustomerBulk(cdmid, attrMeta, attrMap, identityMap)
                    log.info("findCustomerByIdentityBulk createCustomer ${cdmid} : ${customer as JSON} ")
                    def customerResp = uowApiService.createCustomer(customer)
                    log.info("findCustomerByIdentityBulk createCustomer ${cdmid} resp: ${customerResp as JSON} ")
                    if (customerResp.id) {
                        cdmidCustomerIdMap.put(customerResp.id, cdmid)
                    } else {
                        log.warn("findCustomerByIdentityBulk createCustomer ${cdmid} error: ${customerResp as JSON}")
                        failedCdmidList.add(cdmid)
                    }
                }

                //创建失败的用户进行重试
                if (failedCdmidList) {
                    kafkaProducerService.send(asyncCustomerListTopic, UUID.randomUUID(), ["data": failedCdmidList])
                    log.warn("findCustomerByIdentityBulk createCustomer retry: ${failedCdmidList as JSON}")
                }
            }
        } catch (Exception e) {
            log.warn("findCustomerByIdentityBulk createCustomer exception: ${e.message}", e)
        } finally {
            //释放身份锁
            cdmidList.each { cdmid ->
                redisService.withRedis { Jedis jedis ->
                    jedis.del(SYNC_CDMID_IDEMPOTENT + cdmid)
                }
            }


        }
    }


    def findIdentityByCustomerIdBulk(customerIdsIdentityMap, customerIdCdmidMap) {
        def identityResp = uowApiService.bulkGetByCustomerId([customerIds: customerIdCdmidMap.keySet()])
        if (!identityResp) {
            return
        }
        identityResp.data.each { it ->
            def identity = [:]
            identity.type = it.type
            identity.value = it.value
            identity.customerId = it.customerId
            customerIdsIdentityMap.put([identity.customerId, identity.type, identity.value].join(","), identity)
        }
    }

    def unbindunoidopenid(def customerIdentitiesBulkList, def customerId) {
        log.info("syncCustomerBath  hasunioid unbindunoidopenid it ${customerId} ")
        //客户A身上已经有其他微信身份 解绑
        def openidcustomid = [customerIds: [customerId]]
        //查询客户身份
        def openidlistidentityres = uowApiService.bulkGetByCustomerId(openidcustomid)
        if (!openidlistidentityres) {
            return
        }
        boolean unbindRes = false
        String unbindUnionid = null
        String unbindopenid = null
        openidlistidentityres.data.each { it ->
            if (it.type == "wechat-unionid") {
                unbindUnionid = it.value
            }
            if (it.type == "wechat") {
                unbindopenid = it.value
            }
        }


        if (unbindUnionid != null) {
            def hasUninoidMap = [unionid: unbindUnionid]
            log.info("syncCustomerBath  hasunioid hasUninoidMap it ${hasUninoidMap as JSON} ")
            def res = uowApiService.unbinding(hasUninoidMap)
            if (res.customerId) {

            } else {
                //解绑失败处理
                def deleteIdentityMap = [type: "wechat-unionid", value: unbindUnionid]
                log.info("syncCustomerBath  hasunioid deleteIdentityMap it ${deleteIdentityMap as JSON} ")
                uowApiService.deleteIdentity(deleteIdentityMap)
                if (unbindopenid != null) {
                    deleteIdentityMap = [type: "wechat", value: unbindopenid]
                    log.info("syncCustomerBath  hasunioid deleteIdentityMap it ${deleteIdentityMap as JSON} ")
                    uowApiService.deleteIdentity(deleteIdentityMap)
                }

                def identity = [:]
                def customerInfo = [:]
                def customerunbind = [:]
                customerunbind.name = ""
                identity.type = "wechat-unionid"
                identity.value = unbindUnionid
                customerInfo.customer = customerunbind
                customerInfo.identity = identity
                log.info("syncCustomerBath  hasunioid createCustomer it ${customerInfo as JSON} ")
                def customerResp = uowApiService.createCustomer(customerInfo)
                if (unbindopenid != null) {
                    if (customerResp.id) {
                        def openidadd = ["type": "wechat", "customerId": customerResp.id, "value": unbindopenid]
                        log.info("syncCustomerBath  hasunioid openidadd it ${openidadd as JSON} ")
                        customerIdentitiesBulkList.add(openidadd)
                    }
                }
            }
        }
    }

    def syncVin(Map message) {
        try {
            def event = []
            message.data.each { it ->
                def data = [uuid: it]
                event.add(data)
            }
            def bulkRes = uowApiService.goodsBulkAdd(event)
            def FileList = []
            if (bulkRes && bulkRes.data) {
                bulkRes.data.each { map ->
                    if (map.id && map.uuid && map.id != 0 && map.uuid.trim().length() > 0) {
                        FileList.add([map.id, map.uuid])
                    } else {
                        log.warn("[bulkAdd] id is null:${map.id},${map.uuid}")
                    }
                }
            } else {
                log.warn("[bulkAdd] bulkRes is null")
            }
            def msg = [data: FileList, segmentId: message.segmentId, pathname: message.pathname]
            kafkaProducerService.send(asyncCsvFileTopic, UUID.randomUUID(), msg)
        } catch (Exception e) {
            log.error("list: ${message.data as JSON}, bulkAddException", e)
        }

    }

    private getAttributeMap(def cdmIdList) {
        def res = getAttributeBatch(cdmIdList)
        def attributeMap = [:]
        if (res.data) {
            res.data.each { item ->
                if (item.cid) {
                    attributeMap.(item.cid.toString()) = item.attributes
                }
            }
        }
        return attributeMap
    }

    private getAttributeBatch(def data) {
        def attrBatch = [profileType: "CUSTOMER", cidList: data]
        return cdpApiService.getAttributeBatch(attrBatch)
    }

    private getIdentityMap(def cdmIdList) {
        def res = getIdMappingBatch(cdmIdList)
        def identityMap = [:]
        if (res.data) {
            res.data.each { item ->
                if (item.cid) {
                    identityMap.(item.cid.toString()) = item.identities
                }
            }
        }
        return identityMap
    }

    private getIdMappingBatch(def data) {
        def attrBatch = [profileType: "CUSTOMER", cidList: data, identityList: ["mobilenumber", "unionid", "copid", "usid", "gcid", "openid", "email"]]
        return cdpApiService.getIdMappingBatch(attrBatch)
    }


    def getAttr(type, value) {
        if (!value) {
            return null
        }
        def attr
        if (type == "gender") {
            if (value == "M") {
                attr = 1
            } else if (value == "F") {
                attr = 2
            }
        } else if (type == "attr23") {
            if (value == "M") {
                attr = "先生"
            } else if (value == "F") {
                attr = "女士"
            }
        } else if (["attr16", "attr17", "attr19", "attr26", "attr34"].contains(type)) {
            if (value == "可触达") {
                attr = 0
            } else if (value == "不可触达") {
                attr = 1
            } else if (value == "未知") {
                attr = 2
            }
        } else if ("attr28" == type) {
            if (value == "是") {
                attr = "Y"
            } else if (value == "否") {
                attr = "N"
            }
        } else if ("attr27" == type) {
            if (value == "是") {
                attr = 1
            } else if (value == "否") {
                attr = 0
            }
        } else {
            attr = value
        }
        return attr
    }
/**
 * 创建客户
 * @param cdmid
 * @param attrMeta
 * @param attrMap
 * @param identityMap
 * @return
 */
    private createCustomerBulk(cdmid, attrMeta, attrMap, identityMap) {
        def customerInfo = [:], customer = [gender: 0, mobile: "", email: "", attr14: null, attr30: null, attr20: null], identity = [:]
        attrMap.get(cdmid).each { attrs ->
            if (attrMeta.(attrs.idname.toString()) && ((!attrs.value) || (attrs.value.length() <= 128))) {
                def uowAttrName = attrMeta.(attrs.idname).uowAttrName
                customer.(uowAttrName.toString()) = getAttr(uowAttrName, attrs.value)
            }
        }
        identityMap.get(cdmid).each { it ->
            if (it.idType == "mobilenumber" && it.idValue) {
                def mobile = it.idValue
                if (mobile && mobile.length() == 13 && mobile.substring(0, 2) == "86") {
                    mobile = mobile.substring(2)
                }
                if (mobile.length() == 11) {
                    customer.mobile = mobile
                }
            }
            if (it.idType == "email") {
                customer.email = it.idValue
            }
            if (it.idType == "gcid") {
                customer.attr14 = it.idValue
            }
            if (it.idType == "usid") {
                customer.attr30 = it.idValue
            }
            if (it.idType == "copid") {
                customer.attr20 = it.idValue
            }
        }
        if (customer.gender == null) {
            customer.gender = 0
        }
        if (customer.birthday) {
            String regex = "\\d{4}-\\d{2}-\\d{2}"
            Pattern pattern = Pattern.compile(regex);
            Matcher matcher = pattern.matcher(customer.birthday);
            boolean bool = matcher.matches();
            if (!bool) {
                customer.birthday = "1840-01-01"
            }
        }
        customer.attr36 = "0"
        customer.attr38 = "0"
        customer.attr25 = ""
        customer.attr1 = cdmid
        identity.type = "c_cdmid"
        identity.value = cdmid
        customerInfo.customer = customer
        customerInfo.identity = identity
        return customerInfo
    }

/**
 * @return 以cdp属性为key , value为对象的map
 */
    @Transactional
    private getCdpAttrMapping() {
        def map = [:]
        List<AttributeMapping> tasks = AttributeMapping.findAllByTenantId(tenantId)
        if (tasks) {
            tasks.each { it ->
                map.(it.getCdpAttrName()) = it
            }
        }
        return map
    }


    def customerDelete(Map message) {
        List cdmidList = message.data
        def sw = new StopWatch()
        def createCustomBulkList = []
        def customerIdList = []
        Set pushIdDelList = []
        def deleteList = []
        def eventMap = [:]

        sw.start("findCustomerByIdentityBulk")
        def customers = uowApiService.findCustomerByIdentityBulk(cdmidList)
        sw.stop()


        sw.start("processing eventMap")
        customers.data.each { it ->
            if (it?.customer?.id) {
                log.info("[UowCdmIdDeleteCustomer] cdmid:${it.identity.value}, customerId:${it.customer.id}")
                def attrMap = [customer: [id: it.customer.id, attr1: null, mobile: "", attr14: null, attr20: null, attr30: null, email: ""], oldCustomer: [id: it.customer.id]]
                createCustomBulkList.add(attrMap)
                customerIdList.add(it.customer.id)

                def event = [customerId: it.customer.id, c_email: it.customer.email, c_mobile: it.customer.mobile, date: DateTime.now().plusHours(8).toString("yyyy-MM-dd HH:mm:ss")]
                eventMap.put(it.customer.id, event)
            }
        }
        sw.stop()

        sw.start("processing deleteList")
        if (customerIdList.size() > 0) {
            def customerIdsMap = [customerIds: customerIdList]
            def identityResp = uowApiService.bulkGetByCustomerId(customerIdsMap)
            if (!identityResp) {
                return
            }

            identityResp.data.each { identity ->
                def event = eventMap.get(identity.customerId)
                if (event) {
                    event.put(identity.type, identity.value)
                }

                //删除此客户身上除了unionid和openid外的所有类型身份（包括CDMID和pushid）
                if (!(identity.type == "wechat" || identity.type == "wechat-unionid")) {
                    def deleteIdentityMap = [type: identity.type, value: identity.value]
                    deleteList.add(deleteIdentityMap)
                    if (identity.type == "c_usid") {
                        pushIdDelList.add(identity.value)
                    }
                }
            }
        }
        sw.stop()

        sw.start("createCustomerBulk")
        if (createCustomBulkList.size() > 0) {
            log.info("[UowCdmIdDeleteCustomer] createCustomBulkList size " + createCustomBulkList.size())
            createCustomBulkList.each { it ->
                log.info("[UowCdmIdDeleteCustomer] attrMap it ${it as JSON} ")
            }
            //创建或更新客户批量
            uowApiService.createCustomerBulk(createCustomBulkList)
        }
        sw.stop()

        sw.start("bulkAddCustomerEvents")
        def list = eventMap.values().stream().collect(Collectors.toList())
        if (list) {
            log.info("[UowCdmIdDeleteCustomer] bulkAddCustomerEvents size ${list.size()}")
            def eventBulkAdd = [events: list, commonProps: [event: "c_cdm_delete"]]
            def resp = uowApiService.bulkAddCustomerEvents(eventBulkAdd)
            log.info("[UowCdmIdDeleteCustomer] bulkAddCustomerEvents requset:${eventBulkAdd as JSON}, resp:${resp as JSON}")
        }
        sw.stop()

        sw.start("pushInfoderegister")
        if (pushIdDelList.size() > 0) {
            log.info("[UowCdmIdDeleteCustomer] pushiddellist ${pushIdDelList as JSON}")
            //批量删除pushid
            uowApiService.pushInfoderegister(pushIdDelList.join(","))
        }
        sw.stop()


        sw.start("deleteIdentityBulk")
        if (deleteList.size() > 0) {
            log.info("[UowCdmIdDeleteCustomer] deleteIdentityBulk size " + deleteList.size())
            deleteList.each { it ->
                log.info("[UowCdmIdDeleteCustomer] deleteIdentityBulk type " + it.type + " value " + it.value)
            }
            //批量删除身份
            uowApiService.deleteIdentityBulk(deleteList)
        }
        sw.stop()
        log.info("[UowCdmIdDeleteCustomer] cost ${sw.getTotalTimeMillis()} ms, size: ${cdmidList.size()} \n ${sw.prettyPrint()}")
        if (message.sourceType && message.sourceType == "cdm") {
            redisService.withRedis { Jedis jedis ->
                jedis.incrBy(RedisKeys.IdIncrementalAccept, cdmidList.size())
                jedis.expire(RedisKeys.IdIncrementalAccept, 2 * 3600)
                if (jedis.get(RedisKeys.IdIncrementalConsumptionTime)) {
                    jedis.set(RedisKeys.IdIncrementalConsumptionTime, TimeUtils.format(8, "yyyy-MM-dd HH:mm:ss"))
                }
            }
        }
    }

}
