package common

import com.convertlab.cd.http.HttpClient
import grails.converters.JSON
import org.springframework.beans.factory.annotation.Value

class UowApiService {

    @Value('${uow.serviceUrl}')
    String serviceUrl

    @Value('${goodsServer.serverUrl}')
    String apiV2Internal

    @Value('${uow.tenantId}')
    Integer tenantId

    @Value('${apiServer.internalServerUrl}')
    String apiV2ServerUrl


    def accessTokenCacheService

    //批量创建在用商品
    def goodsBulkAdd(event) {
        def url = "${apiV2Internal}/v2/goods/bulkAdd?x_tenant_id=${tenantId}"
        def res = HttpClient.postForObject(url, event)
        return res
    }

    //删除身份
    def deleteIdentity(event) {
        long starttime = System.currentTimeMillis()
        def token = accessTokenCacheService.get(Constants.CLTOKENV2)
        def url = "${serviceUrl}/v2/customerIdentityService/delete?access_token=${token}"
        def res = com.convertlab.rest.HttpClient.deleteForObject(url, event)
        log.info("deleteIdentity res: ${res as JSON}")
        long usetime = System.currentTimeMillis() - starttime
        log.info("syncCustomerBath deleteIdentity cost ${usetime} ms")
        return res
    }
    //删除身份批量
    def deleteIdentityBulk(event) {
        long starttime = System.currentTimeMillis()
        def token = accessTokenCacheService.get(Constants.CLTOKENV2)
        def url = "${serviceUrl}/v2/customerIdentityService/bulkDelete?access_token=${token}"
        def res = com.convertlab.rest.HttpClient.deleteForObject(url, event)
        log.info("deleteIdentityBulk res: ${res as JSON}")
        long usetime = System.currentTimeMillis() - starttime
        log.info("syncCustomerBath deleteIdentityBulk cost ${usetime} ms")
        return res
    }
    //根据身份查询客户
    def findCustomerByIdentity(cdmid) {
        long starttime = System.currentTimeMillis()
        def token = accessTokenCacheService.get(Constants.CLTOKENV2)
        def url = "${serviceUrl}/v2/customerService/findCustomerByIdentity?identityType=c_cdmid&identityValue=${cdmid}&access_token=${token}"
        def res = HttpClient.getForObject(url)
        long usetime = System.currentTimeMillis() - starttime
        log.info("syncCustomerBath findCustomerByIdentity cost ${usetime} ms")
        return res
    }
    //根据身份查询客户批量
    def findCustomerByIdentityBulk(event) {
        long starttime = System.currentTimeMillis()
        def token = accessTokenCacheService.get(Constants.CLTOKENV2)
        def url = "${serviceUrl}/v2/customerService/bulkFindCustomerByIdentities?access_token=${token}"
        def res = HttpClient.postForObject(url, event)
        log.info("findCustomerByIdentityBulk body: ${event as JSON}, res: ${res as JSON}")
        long usetime = System.currentTimeMillis() - starttime
        log.info("syncCustomerBath findCustomerByIdentityBulk cost ${usetime} ms")
        return res
    }

    //pushid批量注册
    def pushInforegisterBulk(event) {
        long starttime = System.currentTimeMillis()
        def token = accessTokenCacheService.get(Constants.CLTOKENV2)
        def url = "${serviceUrl}/v2/pushInfo/registers?access_token=${token}"
        def res = HttpClient.postForObject(url, event)
        log.info("pushInforegisterBulk res: ${res as JSON}")
        long usetime = System.currentTimeMillis() - starttime
        log.info("syncCustomerBath pushInforegisterBulk cost ${usetime} ms")
        return res
    }

    //pushid注销
    def pushInfoderegister(pushIds) {
        long starttime = System.currentTimeMillis()
        def token = accessTokenCacheService.get(Constants.CLTOKENV2)
        def url = "${serviceUrl}/v2/pushInfo/deregister?access_token=${token}&provider=mybmw&pushIds=${pushIds}"
        def res = com.convertlab.rest.HttpClient.deleteForObject(url)
        log.info("pushInfoderegister res: ${res as JSON}")
        long usetime = System.currentTimeMillis() - starttime
        log.info("syncCustomerBath pushInfoderegister cost ${usetime} ms")
        return res
    }
    //根据customerId查询所有身份
    def bulkGetByCustomerId(event) {
        try {
            long starttime = System.currentTimeMillis()
            def token = accessTokenCacheService.get(Constants.CLTOKENV2)
            def url = "${apiV2ServerUrl}/v2/customerIdentityService/bulkGetByCustomerId?access_token=${token}"
            def res = HttpClient.postForObject(url, event)
            long usetime = System.currentTimeMillis() - starttime
            log.info("syncCustomerBath bulkGetByCustomerId cost ${usetime} ms")
            return res
        } catch (Exception e) {
            log.error("syncCustomerBath bulkGetByCustomerId error: ${event as JSON}", e)
            return null
        }
    }

    //创建或更新客户
    def createCustomer(event) {
        long starttime = System.currentTimeMillis()
        def token = accessTokenCacheService.get(Constants.CLTOKENV2)
        def url = "${serviceUrl}/v2/customers?forceUpdate=false&access_token=${token}"
        def res = HttpClient.postForObject(url, event)
        long usetime = System.currentTimeMillis() - starttime
        log.info("syncCustomerBath createCustomer cost ${usetime} ms")
        return res
    }
    //创建或更新客户批量
    def createCustomerBulk(event) {
        long starttime = System.currentTimeMillis()
        def token = accessTokenCacheService.get(Constants.CLTOKENV2)
        def url = "${serviceUrl}/v2/customers/bulkAdd?forceUpdate=false&access_token=${token}"
        def res = HttpClient.postForObject(url, event)
        log.info("createCustomerBulk res: ${res as JSON}")
        long usetime = System.currentTimeMillis() - starttime
        log.info("syncCustomerBath createCustomerBulk cost ${usetime} ms")
        return res
    }
    //添加客户身份批量
    def customerIdentitiesBulk(event) {
        long starttime = System.currentTimeMillis()
        def token = accessTokenCacheService.get(Constants.CLTOKENV2)
        def url = "${serviceUrl}/v2/customerIdentityService/bulkAdd?access_token=${token}"
        def res = HttpClient.postForObject(url, event)
        log.info("customerIdentitiesBulk res: ${res as JSON}")
        long usetime = System.currentTimeMillis() - starttime
        log.info("syncCustomerBath customerIdentitiesBulk cost ${usetime} ms")
        return res
    }
    //解绑
    def unbinding(event) {
        long starttime = System.currentTimeMillis()
        def token = accessTokenCacheService.get(Constants.CLTOKENV2)
        def url = "${serviceUrl}/v2/customerService/wechat/unbinding?access_token=${token}"
        def res = HttpClient.postForObject(url, event)
        log.info("unbinding res: ${res as JSON}")
        long usetime = System.currentTimeMillis() - starttime
        log.info("syncCustomerBath unbinding cost ${usetime} ms")
        return res
    }
    //客户合并
    def mergeByIdentity(event) {
        long starttime = System.currentTimeMillis()
        def token = accessTokenCacheService.get(Constants.CLTOKENV2)
        def url = "${serviceUrl}/v2/customerService/mergeByIdentity?access_token=${token}"
        def res = HttpClient.postForObject(url, event)
        log.info("mergeByIdentity res: ${res as JSON}")
        long usetime = System.currentTimeMillis() - starttime
        log.info("syncCustomerBath mergeByIdentity cost ${usetime} ms")
        return res
    }
    //创建客户事件
    def customerEvents(event) {
        def token = accessTokenCacheService.get(Constants.CLTOKENV2)
        def url = "${serviceUrl}/v2/customerEvents?access_token=${token}"
        def res = HttpClient.postForObject(url, event)
        return res
    }
    //
    def bulkAddCustomerEvents(event) {
        def token = accessTokenCacheService.get(Constants.CLTOKENV2)
        def url = "${serviceUrl}/v2/customerEvents/bulkAdd?access_token=${token}"
        def res = HttpClient.postForObject(url, event)
        return res
    }

    def getByCustomerPushInfo(identityValue) {
        def token = accessTokenCacheService.get(Constants.CLTOKENV2)
        def url = "${apiV2ServerUrl}/v2/pushInfo/getByCustomerIdentity?identityType=c_cdmid&identityValue=${identityValue}&access_token=${token}"
        try {
            def res = HttpClient.getForObject(url)
            log.info("getByCustomerPushInfo url: ${url}, res: ${res as JSON}")
            return res
        } catch (Exception e) {
            log.error("getByCustomerPushInfo error url: ${url},", e)
            return null
        }
    }
}
