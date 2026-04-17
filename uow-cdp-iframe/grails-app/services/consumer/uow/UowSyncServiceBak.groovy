package consumer.uow


import grails.converters.JSON
import grails.gorm.transactions.Transactional
import groovy.json.JsonOutput
import groovy.json.JsonSlurper
import iframe.AttributeMapping
import org.joda.time.DateTime
import org.springframework.beans.factory.annotation.Value
import com.google.common.collect.Lists
import org.springframework.util.StopWatch

import java.util.stream.Collectors

class UowSyncServiceBak {


    @Value('${uow.customerId}')
    String buyerCustomerId

    @Value('${uow.pushAppKey}')
    String pushAppKey

    @Value('${kafkaServer.asyncCsvFile.topic}')
    String asyncCsvFileTopic


    @Value('${uowSyncService.idempotent.enable}')
    private boolean idempotentenable

    @Value('${uow.tenantId}')
    Integer tenantId

    private final static String uowSyncServiceDdempotent = "uowSyncService:idempotent"


    def kafkaProducerService

    def cdpApiService

    def uowApiService

    def redisService

    def syncCustomer(Map message) {
        def customerIds = []
        def cid = []
        try {
            def sw = new StopWatch()
            sw.start(message.segmentId + "(${message.data.size()}):getAttributeBatch")
            def batch = getAttributeBatch(message.data)
            sw.stop()

            sw.start(message.segmentId + "(${message.data.size()}):getIdMappingBatch")
            def identityMap = getIdentityMap(message.data)
            sw.stop()

            def cdpMapping = getCdpAttrMapping()
            syncCustomerBath(batch, cid, customerIds, cdpMapping, identityMap)

            if (sw.getTotalTimeMillis() > 1000) {
                log.info("[syncCustomerWarning] \n ${sw.prettyPrint()}")
            }
        } catch (Exception e) {
            log.error("syncCustomer error: ", e)
        }
        return [customerIds: customerIds, cid: cid]
    }


    def syncCustomerBathStart() {
        redisService.withRedis { jedis ->
            String uuid = UUID.randomUUID().toString().replace("-", "")
            jedis.set(uowSyncServiceDdempotent, uuid)
            jedis.expire(uowSyncServiceDdempotent, 8 * 3600)
        }
    }


    def syncCustomerBath(batch, cid, customerIds, cdpMapping, identityMap) {
        log.info("syncCustomerBath")


        //批量创建客户，添加身份，最大100，所以以100分批
        long allstarttime = System.currentTimeMillis()
        List<List> parts = Lists.partition(batch.data, 100)

        parts.stream().forEach({ list ->
            long starttime = System.currentTimeMillis()
            log.info("syncCustomerBath list size " + list.size())
            //已存在用户
            def hasidList = []
            //未创建客户
            def noidList = []
            HashSet noidListTmp = new HashSet()

            //生成查询客户条件
            def cidlist = []
            list.each { it ->
                if (it.cid) {
                    String idempotent = null;
                    redisService.withRedis { jedis ->
                        idempotent = jedis.get(uowSyncServiceDdempotent)
                    }
                    redisService.withRedis { jedis ->
                        String flag = null
                        String key = idempotent + ":cdmid:" + it.cid
                        flag = jedis.get(key)
                        if (flag == null) {
                            jedis.set(key, "1")
                            jedis.expire(key, 8 * 3600)
                            log.info("syncCustomerBath cid " + it.cid)
                            def map = [type: "c_cdmid", value: it.cid]
                            //用于查询客户
                            cidlist.add(map)
                            //先存入全部客户，后面会把已存在的客户的cdmid删除
                            noidListTmp.add(it.cid)
                        } else {
                            log.info("syncCustomerBath customerIdentitiesBulk cid " + it.cid)
                        }
                    }
                }
            }

            //100个cidlist都已处理过 上面有幂等判断
            if (!cidlist) {
                return
            }


            //获取dm hub已存在客户
            log.info("syncCustomerBath  findCustomerByIdentityBulk cidlist size" + cidlist.size())
            //查cdmid的客户是否已存在
            def customers = uowApiService.findCustomerByIdentityBulk(cidlist)
            customers.data.each { it ->
                //it内容是客户信息与cdmid身份
                if (it.customer.id) {
                    //已创建客户
                    hasidList.add(it)
                    //删除已存在客户，剩下未存在客户
                    noidListTmp.remove(it.identity.value)
                }
            }
            //获取dm hub不存在客户
            HashMap map = new HashMap()
            list.each { it ->
                if (noidListTmp.contains(it.cid)) {
                    //cdp list里对象存入noidlist
                    //cdp list it内容是cdmid与属性
                    noidList.add(it)
                }
                map.put(it.cid.trim(), it)
            }
            //以上是为了获取hasidList   noidList
            log.info("syncCustomerBath hasidList size " + hasidList.size())
            log.info("syncCustomerBath noidList size " + noidList.size())


            HashMap<String, String> cdmidMap = new HashMap()


            def customerIdentitiesBulkList = []
            def updateMobileAndTagBulkList = []
            def createCustomBulkList = []
            def pushidList = []
            log.info("syncCustomerBath  hasidList")
            def openidlist = []
            def pushiddellist = []
            long starttimecustomerIdentitiesBulkhasidList = System.currentTimeMillis()
            //已存在用户 批量创建更新客户
            hasidList.each { it ->
                it.identity.value = it.identity.value.trim()
                cid.add(it.identity.value)
                customerIds.add(it.customer.id)
                def listit = map.get(it.identity.value.trim())
                log.info("syncCustomerBath handle cdmid " + it.identity.value + " customerId " + it.customer.id)
                //创建客户属性
                def createCostomBulk = createCustomerBulk(listit, cdpMapping)
                log.info("syncCustomerBath createCostomBulk ${createCostomBulk as JSON} ")
                //增加到list  批量提交
                createCustomBulkList.add(createCostomBulk)

                //客户id和cdmid的对应关系
                cdmidMap.put(it.customer.id + "", it.identity.value)
                //从cdp返回参数中获取身份
                def customerIdentitiesBulkres = customerIdentitiesBulk(it.customer.id, it.identity.value, identityMap)
                customerIdentitiesBulkres.identitys.each { identity ->
                    customerIdentitiesBulkList.add(identity)

                }
                //从cdp返回参数中获取手机号，tag
                def customerInfo = updateMobileAndTagBulk(it.identity.value, customerIdentitiesBulkres.mobile, customerIdentitiesBulkres, customerIdentitiesBulkres.email)
                if (customerInfo != null) {
                    updateMobileAndTagBulkList.add(customerInfo)
                }

                //查询客户所有的pushid，增加到pushid 删除list
                def pushInfo = uowApiService.getByCustomerPushInfo(it.identity.value)
                if (pushInfo && pushInfo.data) {
                    pushInfo.data.each { pushIt -> pushiddellist.add(pushIt.pushId) }
                }

            }
            long endtimecustomerIdentitiesBulkhasidList = System.currentTimeMillis() - starttimecustomerIdentitiesBulkhasidList
            log.info("syncCustomerBath  customerIdentitiesBulkhasidList cost ${endtimecustomerIdentitiesBulkhasidList} ms")

            log.info("syncCustomerBath  noidList")

            long starttimecustomerIdentitiesBulk = System.currentTimeMillis()
            //未存在客户 因为批量创建客户是异步操作，所以只能单个创建客户，来获取客户id
            noidList.each { it ->

                //单个创建客户
                def customerInforeal = createCustomerBulk(it, cdpMapping)
                log.info("syncCustomerBath customerInforeal ${customerInforeal as JSON} ")
                def customerResp = uowApiService.createCustomer(customerInforeal)
                if (customerResp.id) {
                    log.info("syncCustomerBath handle cdmid " + it.cid + " customerId " + customerResp.id)
                    cid.add(it.cid)
                    customerIds.add(customerResp.id)

                    cdmidMap.put(customerResp.id + "", it.cid)

                    //从cdp返回参数中获取身份
                    def customerIdentitiesBulkres = customerIdentitiesBulk(customerResp.id, it.cid, identityMap)


                    //customerIdentitiesBulkres.identitys=getLastIdentities(customerIdentitiesBulkres.identitys)
                    customerIdentitiesBulkres.identitys.each { identity ->
                        customerIdentitiesBulkList.add(identity)
                    }
                    //从cdp返回参数中获取手机号，tag
                    def customerInfo = updateMobileAndTagBulk(it.cid, customerIdentitiesBulkres.mobile, customerIdentitiesBulkres, customerIdentitiesBulkres.email)
                    if (customerInfo != null) {
                        updateMobileAndTagBulkList.add(customerInfo)
                    }
                } else {
                    log.info("[UowSync]customerInfo error: ${customerResp as JSON}")
                }

            }
            long endtimecustomerIdentitiesBulk = System.currentTimeMillis() - starttimecustomerIdentitiesBulk
            log.info("syncCustomerBath  customerIdentitiesBulknoidList cost ${endtimecustomerIdentitiesBulk} ms")
            //def distintcustomerIdentitiesBulkList= getLastIdentities(customerIdentitiesBulkList)
            //customerIdentitiesBulkList=distintcustomerIdentitiesBulkList

            //将cdp 所有身份加入到map,用于和已存在客户身份进行比对
            HashMap<String, String> allidenty = new HashMap<>()
            customerIdentitiesBulkList.each { it ->
                allidenty.put(it.customerId + it.type + it.value, "")
            }


            log.info("syncCustomerBath cdmidMap ${cdmidMap as JSON} ")


            HashMap<String, String> allHasidenty = new HashMap<>()
            //删除原有身份--除cdmId之外
            //已存在用户，删除需要查询客户身份，批量最大100，所以以100分批
            List<List> hasidcustomersbatch = Lists.partition(hasidList, 100)
            def deleteList = []
            log.info("syncCustomerBath  deleteList")
            hasidcustomersbatch.stream().forEach { listdelete ->
                log.info("syncCustomerBath customerid " + listdelete.get(0).customer.id)
                String[] customerIdss = new String[listdelete.size()]
                int i = 0
                HashSet cmidtmp = new HashSet()
                listdelete.each { it ->
                    customerIdss[i++] = it.customer.id
                    if (it.identity.type == "c_cdmid") {
                        cmidtmp.add(it.identity.value)
                    }
                }
                def customerIdsMap = [customerIds: customerIdss]
                //批量查询客户身份，最大100，判断类型是不是c_cdmid
                def resp = uowApiService.bulkGetByCustomerId(customerIdsMap)
                //删除多余身份
                resp.data.each { identity ->
                    //已存在的身份
                    allHasidenty.put(identity.customerId + identity.type + identity.value, "")
                    //删除客户身上多余cdmid
                    if (identity.type == "c_cdmid" && cdmidMap.get(identity.customerId.toString()) != identity.value) {
                        def deleteIdentityMap = [type: identity.type, value: identity.value]
                        deleteList.add(deleteIdentityMap)
                    }
                    if (allidenty.get(identity.customerId + identity.type + identity.value) == null) {
                        if (identity.type == "c_usid") {
                            pushiddellist.add(identity.value)
                        }
                        if (identity.type != "c_cdmid" && identity.type != "wechat-unionid" && identity.type != "wechat") {
                            def deleteIdentityMap = [type: identity.type, value: identity.value]
                            deleteList.add(deleteIdentityMap)
                            log.info("syncCustomerBath db del  ${identity as JSON} ")
                        }
                    }
                }
            }

            //新增pushid
            customerIdentitiesBulkList.each { it ->
                if (it.type == "c_usid") {
                    def push = [provider: "mybmw", appKey: pushAppKey, pushId: it.value, os: "android", customerId: it.customerId]
                    pushidList.add(push)
                }
            }

            //去掉在MA中已经存在的身份  不再重复删除新增
            def customerIdentitiesBulkListRepeat = []
            customerIdentitiesBulkList.each { it ->
                if (allHasidenty.get(it.customerId + it.type + it.value) == null) {
                    log.info("identity_type :${it.type} not exist: ${it}")
                    customerIdentitiesBulkListRepeat.add(it)
                }
            }
            customerIdentitiesBulkList = customerIdentitiesBulkListRepeat

            HashMap unionidcoustomeid = new HashMap()

            HashMap gcidcoustomeid = new HashMap()
            def gcidlist = []
            HashMap copidcoustomeid = new HashMap()
            def copidlist = []
            HashMap usidcoustomeid = new HashMap()
            def usidlist = []
            HashMap usidgicdcpidcoustomeid = new HashMap()
            def openidCustomeridlist = []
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
                    //if(it.type != "c_cdmid" ) {
                    //新增身份 加入到删除列表  可能再其他客户身上
                    if (it.type != "c_cdmid" && it.type != "wechat-unionid" && it.type != "wechat") {
                        def deleteIdentityMap = [type: it.type, value: it.value]
                        deleteList.add(deleteIdentityMap)
                    }

                    if (it.type == "c_usid") {
                        pushiddellist.add(it.value)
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
                                        log.info("syncCustomerBath  usid attr  ${custmp as JSON} ")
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

                                            def wechatunionid = null
                                            openidlistidentityres.data.each { itidentity ->

                                                if (itidentity.type == "wechat-unionid") {
                                                    wechatunionid = itidentity.value
                                                }
                                            }

                                            //删除unionid
                                            openitdelete = 1
                                            for (itidentity in openidlistidentityres.data) {
                                                if (itidentity.type == "wechat" && openitdelete != 2) {

                                                    //解绑openid
                                                    //def deleteIdentityMap = [type: itidentity.type, value: itidentity.value]
                                                    //uowApiService.deleteIdentity(deleteIdentityMap)
                                                    def addopenidMap = [type: "wechat-unionid", value: wechatunionid, wechatunionid: wechatunionid]
                                                    log.info("syncCustomerBath wechat1 del ${addopenidMap as JSON} ")
                                                    //只有unionid,openid身份 客户AB合并
                                                    openidmergeList2.add(addopenidMap)
                                                    //进行合并操作，不删除unioid
                                                    openitdelete = 2
                                                    //客户A添加身份时不再增加微信身份
                                                    identihascreate.add(itidentity.value)
                                                    identihascreate.add(wechatunionid)
                                                    //uowApiService.deleteCustomer(itidentity.customerId)
                                                }
                                            }

                                        }
                                        if (openidlistidentityres.data.size() > 2) {
                                            def wechatunionid = null
                                            openidlistidentityres.data.each { itidentity ->

                                                if (itidentity.type == "wechat-unionid") {
                                                    wechatunionid = itidentity.value
                                                }
                                            }

                                            //删除unionid
                                            openitdelete = 1


                                            for (itidentity in openidlistidentityres.data) {
                                                if (itidentity.type == "wechat" && openitdelete != 2) {
                                                    log.info("syncCustomerBath wechat2 del ${itidentity as JSON} ")
                                                    //解绑openid
                                                    //def deleteIdentityMap = [type: itidentity.type, value: itidentity.value]
                                                    //uowApiService.deleteIdentity(deleteIdentityMap)
                                                    def addopenidMap = [type: "wechat", value: itidentity.value, wechatunionid: wechatunionid]
                                                    //解绑unionid openid  生成客户C  客户C和客户A合并
                                                    openidmergeList.add(addopenidMap)
                                                    //客户A添加身份时不再增加微信身份
                                                    identihascreate.add(itidentity.value)
                                                    identihascreate.add(wechatunionid)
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

                                            //def deleteIdentityMap = [unionid: openidit.identity.value]
                                            //uowApiService.unbinding(deleteIdentityMap)
                                        }

                                    } else {
                                        def openidcustomid = [customerIds: [openidit.customer.id]]
                                        //查询客户身份
                                        def openidlistidentityres = uowApiService.bulkGetByCustomerId(openidcustomid)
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

            long starttimeopenidCustomeridlist = System.currentTimeMillis()

            //解绑自身uninid
            openidCustomeridlist.each { it ->
                //客户A身上已经有其他微信身份 解绑
                log.info("syncCustomerBath  openidCustomeridlist customerid ${it} ")
                unbindunoidopenid(customerIdentitiesBulkList, it)
            }
            long endtimeopenidCustomeridlist = System.currentTimeMillis() - starttimeopenidCustomeridlist
            log.info("syncCustomerBath  openidCustomeridlist cost ${endtimeopenidCustomeridlist} ms")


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
                    log.info("syncCustomerBath  unbinding it ${deleteIdentityMap as JSON} ")
                    def res = uowApiService.unbinding(deleteIdentityMap)
                    if (res.customerId) {
                        def wechatadd = [from: [identityType: res.identities[0].type, identityValue: res.identities[0].value], to: [identityType: "c_cdmid", identityValue: cdmidMap.get(customerId + "")]]
                        log.info("syncCustomerBath  openidmergeList it ${wechatadd as JSON} ")
                        uowApiService.mergeByIdentity(wechatadd)

                    } else {
                        log.info("syncCustomerBath  openidmergeList del it ${it as JSON} ")
                        deleteList.add([type: "wechat", value: it.value])
                        deleteList.add([type: "wechat-unionid", value: it.wechatunionid])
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


                    //客户A身上已经有其他微信身份 解绑
                    //unbindunoidopenid(customerIdentitiesBulkList, customerId)


                    //从客户B身上的unionid身份合并到客户A身上的cdmid身份
                    def wechatadd = [from: [identityType: it.type, identityValue: it.value], to: [identityType: "c_cdmid", identityValue: cdmidMap.get(customerId + "")]]
                    log.info("syncCustomerBath  openidmergeList2 it ${wechatadd as JSON} ")
                    uowApiService.mergeByIdentity(wechatadd)

                }
            }

            long starttimecheckonelist = System.currentTimeMillis()
            //查询只有gcid copid usid
            def checkonemap = []
            deleteList.each { it ->
                if (it.type == "c_gcid" || it.type == "c_copid" || it.type == "c_usid") {
                    def checkone = [type: it.type, value: it.value]
                    checkonemap.add(checkone)
                }
            }

            def checkonelist = []
            def checkoneCusIdlist = []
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
                    log.info("syncCustomerBath  checkonelist comtomerid ${comtomerid} ")
                    String cdmidvalue = cdmidMap.get(comtomerid + "")
                    log.info("syncCustomerBath  checkonelist cdmidvalue ${cdmidvalue} ")
                    def demerge = [from: [identityType: it.type, identityValue: it.value], to: [identityType: "c_cdmid", identityValue: cdmidvalue]]
                    log.info("syncCustomerBath  checkonelist merge   it ${demerge as JSON} ")
                    uowApiService.mergeByIdentity(demerge)

                    checkonetypevaluemap.put(it.type + it.value, "")
                }

                //deletelist删除只有gcid usid copid
                def deletelistnew = []
                deleteList.each { it ->
                    if (checkonetypevaluemap.get(it.type + it.value) == null) {
                        def demap = [type: it.type, value: it.value]
                        deletelistnew.add(demap)
                    }
                }
                deleteList = deletelistnew

            }


            long endtimecheckonelist = System.currentTimeMillis() - starttimecheckonelist
            log.info("syncCustomerBath  checkonelist cost ${endtimecheckonelist} ms")


            if (deleteList.size() > 0) {
                def iterator = deleteList.iterator()
                while (iterator.hasNext()) {
                    def it = iterator.next()
                    customerIdentitiesBulkList.stream().each { creaeIdentity ->
                        if (it.type == creaeIdentity.type && it.value == creaeIdentity.value) {
                            creaeIdentity.forceDelete = true
                            iterator.remove()
                            log.info("syncCustomerBath customerIdentitiesBulkList add forceDelete type " + it.type + " value " + it.value)
                        }
                    }
                }
            }

            if (deleteList.size() > 0) {
                log.info("syncCustomerBath  deleteIdentityBulk size " + deleteList.size())
                deleteList.each { it ->
                    log.info("syncCustomerBath  deleteIdentityBulk type " + it.type + " value " + it.value)
                }
                //批量删除身份
                uowApiService.deleteIdentityBulk(deleteList)
            }
            if (pushiddellist.size() > 0) {
                log.info("syncCustomerBath  pushiddellist ${pushiddellist as JSON} ")
                //批量删除pushid
                uowApiService.pushInfoderegister(pushiddellist.join(","))
            }

            //批量更新客户
            if (createCustomBulkList.size() > 0) {
                log.info("syncCustomerBath  createCustomBulkList size " + createCustomBulkList.size())
                createCustomBulkList.each { it ->
                    log.info("syncCustomerBath  createCustomBulkList it ${it as JSON} ")
                }
                uowApiService.createCustomerBulk(createCustomBulkList)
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


            if (customerIdentitiesBulkList.size() > 0) {
                log.info("syncCustomerBath  customerIdentitiesBulkList size " + customerIdentitiesBulkList.size())
                customerIdentitiesBulkList.each { it ->
                    log.info("syncCustomerBath  customerIdentitiesBulkList it ${it as JSON} ")
                }
                //批量添加身份
                uowApiService.customerIdentitiesBulk(customerIdentitiesBulkList)
            }
            if (updateMobileAndTagBulkList.size()) {
                log.info("syncCustomerBath  updateMobileAndTagBulkList size " + updateMobileAndTagBulkList.size())
                updateMobileAndTagBulkList.each { it ->
                    def itstr = JsonOutput.toJson(it)
                    def ittmp = new JsonSlurper().parseText(itstr)
                    ittmp.customer.mobile = ""
                    ittmp.customer.email = ""
                    log.info("syncCustomerBath  updateMobileAndTagBulkList it ${ittmp as JSON} ")
                }
                //批量创建更新客户
                uowApiService.createCustomerBulk(updateMobileAndTagBulkList)
            }
            if (pushidList.size() > 0) {
                log.info("syncCustomerBath  pushidList size " + pushidList.size())
                pushidList.each { it ->
                    log.info("syncCustomerBath  pushidList it ${it as JSON} ")
                }
                //批量注册pushid
                uowApiService.pushInforegisterBulk(pushidList)
            }
            long usetime = System.currentTimeMillis() - starttime
            log.info("syncCustomerBath cost " + usetime + " ms, size " + list.size())
        });


        long endTime = System.currentTimeMillis()
        long allusetime = endTime - allstarttime
        log.info("syncCustomerBath all cost " + allusetime + " ms,size " + batch.data.size() + " allendtime: " + endTime)
    }

    def unbindunoidopenid(def customerIdentitiesBulkList, def customerId) {
        log.info("syncCustomerBath  hasunioid unbindunoidopenid it ${customerId} ")
        //客户A身上已经有其他微信身份 解绑
        def openidcustomid = [customerIds: [customerId]]
        //查询客户身份
        def openidlistidentityres = uowApiService.bulkGetByCustomerId(openidcustomid)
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

    private updateMobileAndTagBulk(def cdmId, String mobile, def customerIdentities, def email) {
        def customerInfo = [:], customer = [:], identity = [:]
        if (mobile) {
            if (mobile.length() == 13 && mobile.substring(0, 2) == "86") {
                mobile = mobile.substring(2)
            }
            if (mobile.length() == 11) {
                customer.mobile = mobile
            }
        }
        if (customer.mobile == null) {
            customer.mobile = ""
        }
        customer.email = email
        customer.attr14 = customerIdentities.gcid
        customer.attr20 = customerIdentities.copid
        customer.attr30 = customerIdentities.usid
        customer.attr36 = "0"
        customer.attr38 = "0"
        customer.attr25 = ""
        identity.type = "c_cdmid"
        identity.value = cdmId
        if (customer) {
            customerInfo.customer = customer
            customerInfo.identity = identity
            //uowApiService.createCustomer(customerInfo)
            return customerInfo
        }

        return null
    }

    private getAttrTouch(def displayName) {
        if (!displayName) {
            return null
        }
        def touch
        switch (displayName) {
            case "可触达":
                touch = 0
                break
            case "不可触达":
                touch = 1
                break
            case "未知":
                touch = 2
                break
        }
        return touch
    }

    private getGender(def displayName) {
        if (!displayName) {
            return null
        }
        def gender
        switch (displayName) {
            case "M":
                gender = 1
                break
            case "F":
                gender = 2
                break
        }
        return gender
    }

    private getSalutation(def displayName) {
        if (!displayName) {
            return null
        }
        def salutation
        switch (displayName) {
            case "M":
                salutation = "先生"
                break
            case "F":
                salutation = "女士"
                break
        }
        return salutation
    }

    private getTouch(def displayName) {
        if (!displayName) {
            return null
        }
        def touch
        switch (displayName) {
            case "是":
                touch = "Y"
                break
            case "否":
                touch = "N"
                break
        }
        return touch
    }


    def syncVin(Map message) {
        bulkAdd(message.data, message.segmentId)
    }

    private bulkAdd(def list, def segmentId) {
        try {
            def event = []
            list.each { it ->
                def data = [uuid: it]
                event.add(data)
            }
            def bulkRes = getGoodsBulkAdd(event)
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
//            log.info("writeCSV FileList(${FileList.size()}): ${FileList}, segmentId: ${segmentId}")

            def msg = [data: FileList, segmentId: segmentId]
            kafkaProducerService.send(asyncCsvFileTopic, UUID.randomUUID(), msg)
        } catch (Exception e) {
            log.error("list: ${list as JSON}, bulkAddException", e)
        }
    }

    private getGoodsBulkAdd(def event) {
        def bulkRes
        try {
            bulkRes = uowApiService.goodsBulkAdd(event)
        } catch (Exception e) {
            log.error("bulkRes event:${event as JSON}, error", e)
        }
        return bulkRes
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

    private createCustomerBulk(def list, def cdpMapping) {
        def customerInfo = [:], customer = [:], identity = [:]
        list?.attributes?.each { attrs ->
            if (cdpMapping.(attrs.idname.toString()) && ((!attrs.value) || (attrs.value.length() <= 128))) {
                def uowAttrName = cdpMapping.(attrs.idname).uowAttrName
                if (uowAttrName.toString().trim() == "gender") {
                    customer.(uowAttrName.toString()) = getGender(attrs.value)
                } else if (uowAttrName.toString() == "attr23") {
                    customer.(uowAttrName.toString()) = getSalutation(attrs.value)
                } else if (filterAttrTouch(uowAttrName.toString())) {
                    customer.(uowAttrName.toString()) = getAttrTouch(attrs.value)
                } else if (filterAttr(uowAttrName.toString())) {
                    customer.(uowAttrName.toString()) = getTouch(attrs.value)
                } else {
                    customer.(uowAttrName.toString()) = attrs.value
                }
            }
        }
        if (customer.gender == null) {
            customer.gender = 0
        }
        customer.attr1 = list.cid
        identity.type = "c_cdmid"
        identity.value = list.cid
        customerInfo.customer = customer
        customerInfo.identity = identity
        return customerInfo
    }

    private filterAttr(def attr) {
        def attrList = ["attr27", "attr28"]
        return attrList.contains(attr)
    }

    private filterAttrTouch(def attr) {
        def attrTouchList = ["attr16", "attr17", "attr19", "attr26", "attr34"]
        return attrTouchList.contains(attr)
    }

    private customerIdentitiesBulk(def customerId, def cdmId, def identityMap) {
        long starttimecustomerIdentitiesBulk = System.currentTimeMillis()
        def mobile, email, gcId, copId, usId
        def identitys = []
        HashMap identymap = new HashMap()
        HashMap repeatmap = new HashMap()
        identityMap.(cdmId.toString()).each { item ->
            def identity = [:]
            def identityType
            switch (item.idType.toString()) {
                case "mobilenumber":
                    try {
                        mobile = item.idValue
                        break
                    } catch (Exception e) {
                        log.error("mobilenumber: ${item}")
                    }
                case "gcid": gcId = item.idValue
                    identityType = "c_" + item.idType
                    break
                case "copid": copId = item.idValue
                    identityType = "c_" + item.idType
                    break
                case "usid": usId = item.idValue
                    identityType = "c_" + item.idType
                    break
                case "unionid": identityType = "wechat-unionid"
                    break
                case "openid": identityType = "wechat"
                    break
                case "email": email = item.idValue
                    break
                default: identityType = "c_" + item.idType
                    break
            }


            if (identityType) {
                identity.type = identityType
                identity.value = item.idValue
                identity.customerId = customerId
                //identity.lastModified = item.lastModified
                identitys.add(identity)

                if (identymap.get(identity.type) == null) {
                    identymap.put(identity.type, "")
                } else {
                    repeatmap.put(identity.type, "")
                    log.info("syncCustomerBath  repeat identy  ${identity as JSON}")
                }
            }

        }
        def identitystmp = []
        //cdp一个身份返回多个值处理
        identitys.each { it ->
            if (repeatmap.get(it.type) == null) {
                identitystmp.add(it)
            }
        }
        identitys = identitystmp
        //同一批次相同身份幂等处理
        def identitysnew = []
        if (idempotentenable) {

            String idempotent = null;
            redisService.withRedis { jedis ->
                idempotent = jedis.get(uowSyncServiceDdempotent)
            }

            log.info("syncCustomerBath idempotent " + idempotent)

            if (idempotent != null) {
                identitys.each { it ->
                    redisService.withRedis { jedis ->
                        String flag = null
                        String key = idempotent + ":identity:" + it.type + ":" + it.value
                        flag = jedis.get(key)
                        if (flag == null) {
                            identitysnew.add(it)
                            jedis.set(key, "1")
                            jedis.expire(key, 8 * 3600)
                        } else {
                            log.info("syncCustomerBath  customerIdentitiesBulk type idempotent " + it.type + " value " + it.value)
                        }
                    }
                }
                identitys = identitysnew
            }

        }
        long endtimecustomerIdentitiesBulk = System.currentTimeMillis() - starttimecustomerIdentitiesBulk
        log.info("syncCustomerBath  customerIdentitiesBulk cost ${endtimecustomerIdentitiesBulk} ms")
        return [mobile: mobile, identitys: identitys, gcid: gcId, copid: copId, usid: usId, email: email]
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


    def customerDelete(List cdmidList) {
        def sw = new StopWatch()
        def createCustomBulkList = []
        def customerIdList = []
        def pushidDellist = []
        def deleteList = []
        def eventMap = [:]

        sw.start("findCustomerByIdentityBulk")
        def customers = uowApiService.findCustomerByIdentityBulk(cdmidList)
        sw.stop()

        customers.data.each { it ->
            if (it?.customer?.id) {
                log.info("[UowCdmIdDeleteCustomer] cdmid:${it.identity.value}, customerId:${it.customer.id}")
                def attrMap = [customer: [attr1: null, mobile: null, attr14: null, attr20: null, attr30: null, email: null], identity: [type: "c_cdmid", value: it.identity.value]]
                createCustomBulkList.add(attrMap)
                customerIdList.add(it.customer.id)

                def event = [customerId: it.customer.id, c_email: it.customer.email, c_mobile: it.customer.mobile, date: DateTime.now().plusHours(8).toString("yyyy-MM-dd HH:mm:ss")]
                eventMap.put(it.customer.id, event)
            }
        }


        if (customerIdList.size() > 0) {
            def customerIdsMap = [customerIds: customerIdList]
            def identityResp = uowApiService.bulkGetByCustomerId(customerIdsMap)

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
                        pushidDellist.add(identity.value)
                    }
                }
            }
        }

        def list = eventMap.values().stream().collect(Collectors.toList())
        sw.start("bulkAddCustomerEvents")
        if (list) {
            def eventBulkAdd = [events: list, commonProps: [event: "c_cdm_delete"]]
            def resp = uowApiService.bulkAddCustomerEvents(eventBulkAdd)
            log.info("[UowCdmIdDeleteCustomer] bulkAddCustomerEvents requset:${eventBulkAdd as JSON}, resp:${resp as JSON}")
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

        sw.start("pushInfoderegister")
        if (pushidDellist.size() > 0) {
            log.info("[UowCdmIdDeleteCustomer] pushiddellist ${pushidDellist as JSON} ")
            //批量删除pushid
            uowApiService.pushInfoderegister(pushidDellist.join(","))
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
    }
}
