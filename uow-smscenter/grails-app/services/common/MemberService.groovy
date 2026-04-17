package common


import com.convertlab.cd.http.HttpClient
import constants.Constants
import grails.converters.JSON
import grails.gorm.transactions.Transactional
import net.sf.json.JSONObject
import org.springframework.beans.factory.annotation.Value

@Transactional
class MemberService {

    def accessTokenCacheService
    def tenantHelper

    @Value('${convertlab.serviceUrl}')
    String serviceUrl



    def createCustomer(data) {
        def token = accessTokenCacheService.get(Constants.CLTOKEN)
        def url = "${serviceUrl}/v1/customers?access_token=${token}"
        def res = HttpClient.postForObject(url, data)
        return res
    }

    def updateCustomer(customerId, data) {
        def token = accessTokenCacheService.get(Constants.CLTOKEN)
        def url = "${serviceUrl}/v1/customers/${customerId}?access_token=${token}"
        log.info("updateCustomer:${data},${customerId}")
        def res = HttpClient.putForObject(url, data)
        log.info("update customer result ${res as JSON}")
        return res
    }

    def createCustomerEvent(event) {
        def token = accessTokenCacheService.get(Constants.CLTOKEN)
        def url = "${serviceUrl}/v1/customerevents?access_token=${token}"
        log.info("create customer event with ${event as JSON}")
        def res = HttpClient.postForObject(url, event)
        return res
    }



    def getCustomer(def id) {
        def token = accessTokenCacheService.get(Constants.CLTOKEN)
        def url = "${serviceUrl}/v1/customers/${id}?access_token=${token}"
        def res = HttpClient.getForObject(url)
        log.info("getCustomer res: ${res as JSON} ")
        return res
    }

    /**
     * 根据客户身份查找客户信息
     */
    def getCustomerByIdentity(def identityType, def identityValue) {
        def token = accessTokenCacheService.get(Constants.CLTOKEN)
        def url = "${serviceUrl}/v1/customeridentities?access_token=${token}&identityType=${identityType}&identityValue=${identityValue}"
        def res = HttpClient.getForObject(url)
        log.info("getCustomerByIdentity:${res as JSON}")
        if (res) {
            return res[0]
        }
    }

    /**
     * 创建客户订单
     */
    def sendCustomerDeal(deal) {
        def token = accessTokenCacheService.get(Constants.CLTOKEN)
        def url = "${serviceUrl}/v1/deals?access_token=${token}"
        log.info("create customer order with ${deal as JSON}")
        def res = HttpClient.postForObject(url, deal)
        return res
    }


    /**
     * 取消客户订单
     */
    def cancelCustomerOrder(def orderNo) {
        JSONObject obj = new JSONObject()
        obj.put("orderNo", orderNo)
        def token = accessTokenCacheService.get(Constants.CLTOKEN)
        def url = "${serviceUrl}/v1/dealService/cancel?access_token=${token}"
        def res = HttpClient.postForObject(url, obj)
        return res
    }

    /**
     * 创建客户
     */
    def createCustomerAndIdentity(customer) {
        def token = accessTokenCacheService.get(Constants.CLTOKEN)
        def url = "${serviceUrl}/v1/customerandidentities?access_token=${token}"
        log.info("createCustomerAndIdentity:${customer as JSON}")
        def response = HttpClient.postForObject(url, customer)
        log.info("创建客户返回信息response:${response}")
        return response
    }

    /**
     * 更新客户手机号
     */
    def updateCoustomerMobileByCoustomerId(def mobile, def coustomerId) {
        def mobiles = [mobile: mobile]
        def token = accessTokenCacheService.get(Constants.CLTOKEN)
        def urls = "${serviceUrl}/v1/customers/${coustomerId}?access_token=${token}"
        def res = HttpClient.putForObject(urls, mobiles)
        log.info("update customer result ${res as JSON}")
        return res
    }

    def pushCustomerEvent(event) {
        def access_token = accessTokenCacheService.get(Constants.CLTOKEN)
        def url = "${serviceUrl}/v1/collector/pushevent?access_token=${access_token}"
        log.info("pushCustomerEvent:${event as JSON}")
        HttpClient.postForObject(url, event)
    }


    /**
     * 客户退货
     */
    def customerDealRefund(def obj) {
        log.info("customerDealRefund 客户退货参数：obj: ${obj as JSON}")
        def token = accessTokenCacheService.get(Constants.CLTOKEN)
        def url = "${serviceUrl}/v1/dealService/refund?access_token=${token}"
        def response = HttpClient.postForObject(url, obj)
        log.info("customerDealRefund 客户退货返回：resopnse: ${response as JSON}")
        return  response
    }

    /**
     * 查询客户订单
     */
    def queryCustomerOrder(orderno) {
        def token = accessTokenCacheService.get(Constants.CLTOKEN)
        def url = "${serviceUrl}/v1/dealService/getDealByOrderNo?access_token=${token}&orderNo=${orderno}"
        def res = HttpClient.getForObject(url)
        log.info("查询客户订单返回res:${res as JSON}")
        return res
    }

    def getCustomerIdentity(customerId, identityType) {
        def token = accessTokenCacheService.get(Constants.CLTOKEN)
        def url = "${serviceUrl}/v1/customeridentities?access_token=${token}" +
                "&customerIds=${customerId}&identityType=${identityType}"
        def res = HttpClient.getForObject(url)
        log.info("getCustomerIdentity : ${res as JSON}")
        def identityValue
        if (res) {
            res.each { iden ->
                if (iden.identityType == identityType) {
                    identityValue = iden.identityValue
                }
            }
        }
        return identityValue
    }

    def updateCustomerOrder(id, order) {
        def token = accessTokenCacheService.get(Constants.CLTOKEN)
        def url = "${serviceUrl}/v1/deals/${id}?access_token=${token}"
        log.info("updateCustomerOrder : ${order as JSON}")
        HttpClient.putForObject(url, order)
    }

    def getCustomerIdentitys(customerId) {
        def token = accessTokenCacheService.get(Constants.CLTOKEN)
        def url = "${serviceUrl}/v1/customeridentities?access_token=${token}" +
                "&customerIds=${customerId}"
        def res = HttpClient.getForObject(url)
        log.info("getCustomerIdentity : ${res as JSON}")
        return res
    }

    def addCustomerIdentitys(data) {
        def token = accessTokenCacheService.get(Constants.CLTOKEN)
        def url = "${serviceUrl}/v1/customeridentities?access_token=${token}"
        def res = HttpClient.postForObject(url, data)
        log.info("getCustomerIdentity : ${res as JSON}")
        return res
    }

    //合并客户
    def mergCustomber(fromId, toId) {
        def token = accessTokenCacheService.get(Constants.CLTOKEN)
        def url = "${serviceUrl}/v1/customerService/mergeCustomerById?access_token=${token}&fromId=${fromId}&toId=${toId}"
        def param = [keepCustomer: true]
        log.info("url: ${url}")
        HttpClient.postForObject(url, param)
    }

    //删除客户退货订单
    def delCustomerOrderRefund(data){
        def token = accessTokenCacheService.get(Constants.CLTOKEN)
        def url = "${serviceUrl}/v1/dealService/deleteRefund?access_token=${token}"
        def res = HttpClient.postForObject(url,data)
        return res
    }


}