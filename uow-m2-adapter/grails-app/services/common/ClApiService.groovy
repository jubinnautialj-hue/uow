package common

import constants.Constants
import grails.converters.JSON
import org.springframework.beans.factory.annotation.Value

class ClApiService {

    def accessTokenCacheService

    @Value('${convertlab.serviceUrl}')
    String serviceUrl


    def getGoodsUser(uuid){
        def token = accessTokenCacheService.get(Constants.CLTOKEN)
        def url = "${serviceUrl}/goods/v1/uuid/${uuid}/goodsUser?access_token=${token}"
        def res = com.convertlab.cd.http.HttpClient.getForObject(url)
        if(res.rows){
            return res.rows
        }
    }

    def getGoods(uuid){
        if (uuid){
            def token = accessTokenCacheService.get(Constants.CLTOKEN)
            def url = "${serviceUrl}/goods/v1/goods/uuid/${uuid}?access_token=${token}"
            return com.convertlab.cd.http.HttpClient.getForObject(url)
        }
    }

    def getLastedEvent(customerId,event, endTime){
        def token = accessTokenCacheService.get(Constants.CLTOKEN)
        def url = "${serviceUrl}/v1/customerevents?access_token=${token}" +
                "&customerId=${customerId}&event=${event}&lastUpdatedTo=${endTime}" +
                "&max=10&sidx=id&sord=desc"
        log.info("getLastedEvent: ${url}")
        def result = com.convertlab.cd.http.HttpClient.getForObject(url,null)
        return result
    }

    def updateCustomer(customerId, data) {
        def token = accessTokenCacheService.get(Constants.CLTOKEN)
        def url = "${serviceUrl}/v1/customers/${customerId}?access_token=${token}"
        log.info("updateCustomer:${data},${customerId}")
        def res = com.convertlab.cd.http.HttpClient.putForObject(url, data)
        log.info("update customer result ${res as JSON}")
        return res
    }
    //创建客户事件
    def createCustomerEvent(event) {
        def token = accessTokenCacheService.get(Constants.CLTOKEN)
        def url = "${serviceUrl}/v1/customerevents?access_token=${token}"
        log.info("create customer event with ${event as JSON}")
        def res = com.convertlab.cd.http.HttpClient.postForObject(url, event)
        return res
    }
    //采集客户事件
    def pushCustomerEvent(event) {
        def access_token = accessTokenCacheService.get(Constants.CLTOKEN)
        def url = "${serviceUrl}/v1/collector/pushevent?access_token=${access_token}"
        log.info("pushCustomerEvent:${event as JSON}")
        return com.convertlab.cd.http.HttpClient.postForObject(url, event)
    }

    //批量采集客户事件
    def batchpushCustomerEvent(event) {
        def access_token = accessTokenCacheService.get(Constants.CLTOKEN)
        def url = "${serviceUrl}/v1/collector/batchPushEvents?access_token=${access_token}"
        log.info("batchPushCustomerEvent:${event as JSON}")
        return com.convertlab.cd.http.HttpClient.postForObject(url, event)
    }
    def getCustomer(def id) {
        def token = accessTokenCacheService.get(Constants.CLTOKEN)
        def url = "${serviceUrl}/v1/customers/${id}?access_token=${token}"
        return com.convertlab.cd.http.HttpClient.getForObject(url)
    }

    //将一个客户加入某个群组
    def addCustomerToGroup(requestData) {
        def token = accessTokenCacheService.get(Constants.CLTOKEN)
        def url = "${serviceUrl}/v1/listMembers?access_token=${token}"
        log.info("addCustomerToGroup-requestData url: ${url} requestData:${requestData as JSON}")
        def result
        try {
            result = com.convertlab.cd.http.HttpClient.postForObject(url, requestData)
        }
        catch (Exception e) {
            log.error("addCustomerToGroup-information--Exception:", e.message)
        }
        return result
    }
    //将多个客户加入某个群组
    def batchCustomersToGroup(requestData) {
        def token = accessTokenCacheService.get(Constants.CLTOKEN)
        def url = "${serviceUrl}/v1/listMembersBatch?access_token=${token}"
        log.info("batchCustomersToGroup-requestData url: ${url} requestData:${requestData as JSON}")
        def result
        try {
            result = com.convertlab.cd.http.HttpClient.postForObject(url, requestData)
        }
        catch (Exception e) {
            log.error("batchCustomersToGroup-information--Exception:", e.message)
        }
        return result
    }
    //将一个客户从某个群组中删除
    def deleteCustomerFromGroup(def customerId) {
        def token = accessTokenCacheService.get(Constants.CLTOKEN)
        def url = "${serviceUrl}/v1/listMembers/${customerId}?access_token=${token}"
        log.info("deleteCustomerFromGroup url: ${url} customerId:${customerId}")
        def result
        try {
            result = com.convertlab.cd.http.HttpClient.deleteForObject(url);
        }
        catch (Exception e) {
            log.error("deleteCustomerFromGroup-information--Exception:", e.message)
        }
        return result
    }
    //将多个客户从某个群组中删除
    def batchDeleteCustomersFromGroup(def customerIds,def listId) {
        def token = accessTokenCacheService.get(Constants.CLTOKEN)
        def url = "${serviceUrl}/v1/listservice/removeFromList?customerIds=${customerIds}&listId=${listId}&access_token=${token}"
        log.info("batchDeleteCustomersFromGroup-url: ${url}")
        def result
        try {
            result = com.convertlab.cd.http.HttpClient.postForObject(url)
        }
        catch (Exception e) {
            log.error("batchDeleteCustomersFromGroup-information--Exception:", e.message)
        }
        return result
    }
    /**
     * 根据客户身份查找客户信息
     */
    def getCustomerByIdentity(def identityType, def identityValue) {
        def token = accessTokenCacheService.get(Constants.CLTOKEN)
        def url = "${serviceUrl}/v1/customeridentities?access_token=${token}&identityType=${identityType}&identityValue=${identityValue}"
        def res = com.convertlab.cd.http.HttpClient.getForObject(url)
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
        def res = com.convertlab.cd.http.HttpClient.postForObject(url, deal)
        return res
    }



    /**
     * 取消客户订单
     */
    def cancelCustomerOrder(def orderNo) {
       def param = [orderNo:orderNo]
        def token = accessTokenCacheService.get(Constants.CLTOKEN)
        def url = "${serviceUrl}/v1/dealService/cancel?access_token=${token}"
        def res = com.convertlab.cd.http.HttpClient.postForObject(url, param)
        return res
    }


    /**
     * 更新客户手机号
     */
    def updateCoustomerMobileByCoustomerId(def mobile, def coustomerId) {
        def mobiles = [mobile: mobile]
        def token = accessTokenCacheService.get(Constants.CLTOKEN)
        def urls = "${serviceUrl}/v1/customers/${coustomerId}?access_token=${token}"
        def res = com.convertlab.cd.http.HttpClient.putForObject(urls, mobiles)
        log.info("update customer result ${res as JSON}")
        return res
    }



    /**
     * 会员退货
     */
    def memberDealRefund(def obj) {
        log.info("会员退货参数obj${obj as JSON}")
        def token = accessTokenCacheService.get(Constants.CLTOKEN)
        def url = "${serviceUrl}/loyalty/v1/dealService/refund?access_token=${token}"
        def response = com.convertlab.cd.http.HttpClient.postForObject(url, obj)
    }

    /**
     * 客户退货
     */
    def customerDealRefund(def obj) {
        def token = accessTokenCacheService.get(Constants.CLTOKEN)
        def url = "${serviceUrl}/v1/dealService/refund?access_token=${token}"
        com.convertlab.cd.http.HttpClient.postForObject(url, obj)
    }


    /**
     * 增加会员身份
     * @param membershipId
     */
    def addMemberIdentity(membershipId, data) {
        if (membershipId) {
            def token = accessTokenCacheService.get(Constants.CLTOKEN)
            def url = "${serviceUrl}/loyalty/v1/membership/${membershipId}/bindIdentity?access_token=${token}"
            log.info("add member identity with ${data}")
            def res = com.convertlab.cd.http.HttpClient.postForObject(url, data)
            return res
        }
    }

    /**
     * 查询客户订单
     */
    def queryCustomerOrder(orderno) {
        def token = accessTokenCacheService.get(Constants.CLTOKEN)
        def url = "${serviceUrl}/v1/dealService/getDealByOrderNo?access_token=${token}&orderNo=${orderno}"
        def res = com.convertlab.cd.http.HttpClient.getForObject(url)
        log.info("查询客户订单返回res:${res as JSON}")
        return res
    }

    /**
     * 根据CustomerId查找客户标签
     */
    def getCustomerTagByCustomerId(def customerId) {
        def token = accessTokenCacheService.get(Constants.CLTOKEN)
        def url = "${serviceUrl}/v1/tagservice/getCustomerTags?access_token=${token}&customerId=${customerId}"
        def res = com.convertlab.cd.http.HttpClient.getForObject(url)
        return res
    }

    def getMemberPointChangeHis(memberId, page, event) {
        def token = accessTokenCacheService.get(Constants.CLTOKEN)
        def url = "${serviceUrl}/loyalty/v1/membership/${memberId}/point?access_token=${token}" +
                "&sord=desc&sidx=date_created&rows=10&page=${page}"
        if (event) {
            url += "&externalId=${event}"
        }
        def res = com.convertlab.cd.http.HttpClient.getForObject(url)
        return res.rows
    }

    def getMetaEvent() {
        def token = accessTokenCacheService.get(Constants.CLTOKEN)
        def url = "${serviceUrl}/v1/meta/customer?access_token=${token}"
        def res = com.convertlab.cd.http.HttpClient.getForObject(url)
        return res.events
    }

    def updateMember(memberId, memberInfo) {
        def token = accessTokenCacheService.get(Constants.CLTOKEN)
        def url = "${serviceUrl}/loyalty/v1/membership/${memberId}?access_token=${token}" +
                "&forceUpdate=false"
        log.info("updateMember : ${memberInfo as JSON}")
        return com.convertlab.cd.http.HttpClient.putForObject(url, memberInfo)
    }
    //查询客户身份
    def getCustomerIdentity(identityType, identityValue) {
        def token = accessTokenCacheService.get(Constants.CLTOKEN)
        def url = "${serviceUrl}/v1/customeridentities?access_token=${token}&identityType=${identityType}&identityValue=${identityValue}"
        log.info("getCustomerIdentity--url: $url,identityType: ${identityType},identityValue:${identityValue}")
        def result
        try {
            result = com.convertlab.cd.http.HttpClient.getForObject(url)
        }
        catch (Exception e) {
            log.error("getCustomerIdentity--Exception:", e.message)
        }
        log.info("getCustomerIdentity--result: ${result as JSON}")
        return result
    }


    def updateCustomerOrder(id,order){
        def token = accessTokenCacheService.get(Constants.CLTOKEN)
        def url = "${serviceUrl}/v1/deals/${id}?access_token=${token}"
        log.info("updateCustomerOrder : ${order as JSON}")
        com.convertlab.cd.http.HttpClient.putForObject(url,order)
    }

    def getCustomerEvent(id){
        def token = accessTokenCacheService.get(Constants.CLTOKEN)
        def url = "${serviceUrl}/v1/customerevents/${id}?access_token=${token}"
        return com.convertlab.cd.http.HttpClient.getForObject(url)
    }

    def addCustomerIdentity(identity){
        def token = accessTokenCacheService.get(Constants.CLTOKEN)
        def url = "${serviceUrl}/v1/customeridentities?access_token=${token}"
        com.convertlab.cd.http.HttpClient.postForObject(url,identity)
    }

    def createGoods(goods){
        def token = accessTokenCacheService.get(Constants.CLTOKEN)
        def url = "${serviceUrl}/goods/v1/goods?access_token=${token}"
        log.info("addGoods : ${goods as JSON}")
        def param = [goods]
        def res = com.convertlab.cd.http.HttpClient.postForObject(url,param)
        log.info("crete or update goods resut : ${res as JSON}")
    }

    def bindGoods(param){
        if (param){
            def token = accessTokenCacheService.get(Constants.CLTOKEN)
            def url = "${serviceUrl}/goods/v1/goodsUser?access_token=${token}"
            log.info("bindGoods : ${param as JSON}")
            com.convertlab.cd.http.HttpClient.postForObject(url,param)
        }
    }


    def sendGoodsEvent(event){
        def token = accessTokenCacheService.get(Constants.CLTOKEN)
        def url = "${serviceUrl}/goods/v1/events?access_token=${token}"
        log.info("sendGoodsEvent:${event}")
        def events = [event]
        def res = com.convertlab.cd.http.HttpClient.postForObject(url,events)
        log.info("sendGoodsEventRes : ${res as JSON}")
    }

    def getCustomerStatistic(customerId){
        def token = accessTokenCacheService.get(Constants.CLTOKEN)
        def url ="${serviceUrl}/v1/customerStatistics?access_token=${token}&customerId=${customerId}"
        def res = com.convertlab.cd.http.HttpClient.getForObject(url)
        if (res && res.items){
            return res.items[0]
        }
    }

    def getListMember(start,end,listId){
        def listMember = []
        def token = accessTokenCacheService.get(Constants.CLTOKEN)
        String url = "${serviceUrl}/v1/listservice/members?access_token=${token}"+
                "&listId=${listId}&joinListDateSince=${start}&joinListDateTo=${end}"+
                "&select=mobile&rows=500"
        int page = 1
        while(true){
            def requesturl = "${url}&page=${page}"
            def list = com.convertlab.cd.http.HttpClient.getForObject(requesturl)
            def row = list.rows
            if(row){
                listMember.addAll(row)
            }else{
                break
            }
            page += 1
        }
        return listMember;
    }

    def getCustomerByCustomerId(id){
        def token = accessTokenCacheService.get(Constants.CLTOKEN)
        def url = "${serviceUrl}/v1/customers/${id}?access_token=${token}"
        log.info("getCustomerByCustomerId url${id}")
        def result =  com.convertlab.cd.http.HttpClient.getForObject(url)
        log.info("getCustomerByCustomerId result  ${result as JSON}")
        if(result){
            return  result.contentName
        }
    }
    //根据客户cdmId查询客户
    def getCustomerByCdmId(cdmId) {
        def token = accessTokenCacheService.get(Constants.CLTOKEN)
        def url = "${serviceUrl}/v1/customers?access_token=${token}&cdmId=${cdmId}"
        log.info("getCustomerByCdmId--url: ${url},cdmId: ${cdmId}")
        def result
        try {
            result = com.convertlab.cd.http.HttpClient.getForObject(url)
        }
        catch (Exception e) {
            log.error("getCustomerByCdmId--Exception:", e.message)
        }
        log.info("getCustomerByCdmId--result: ${result as JSON}")
        return result
    }
    //根据客户unionId查询客户
    def getCustomerByUnionId(unionId) {
        def token = accessTokenCacheService.get(Constants.CLTOKEN)
        def url = "${serviceUrl}/v1/customers?access_token=${token}&unionId=${unionId}"
        log.info("getCustomerByUnionId--url: ${url},unionId: ${unionId}")
        def result
        try {
            result = com.convertlab.cd.http.HttpClient.getForObject(url)
        }
        catch (Exception e) {
            log.error("getCustomerByUnionId--Exception:", e.message)
        }
        log.info("getCustomerByUnionId--result: ${result as JSON}")
        return result
    }

    def updateCustomercontentName(customerId, data) {
        def token = accessTokenCacheService.get(Constants.CLTOKEN)
        def url = "${serviceUrl}/v1/customers/${customerId}?access_token=${token}&forceUpdate=true"
        log.info("updateCustomer contentName:${data},${customerId}")
        def res = com.convertlab.cd.http.HttpClient.putForObject(url, data)
        log.info("update customer contentName result ${res as JSON}")
        return res
    }
    def updateCustomerInfo(customerId, data) {
        def token = accessTokenCacheService.get(Constants.CLTOKEN)
        def url = "${serviceUrl}/v1/customers/${customerId}?access_token=${token}&forceUpdate=true&nullAble=false"
        log.info("updateCustomerInfoData:${data  as JSON},${customerId}")
        def res = com.convertlab.cd.http.HttpClient.putForObject(url, data)
        log.info("updateCustomerInfoResult ${res as JSON}")
        return res
    }
    def smsReport(data) {
        def token = accessTokenCacheService.get(Constants.CLTOKEN)
        def url = "${serviceUrl}/v1/sms/report?access_token=${token}"
        log.info("sms report request with ${data as JSON}")
        def res = com.convertlab.cd.http.HttpClient.postForObject(url, data)
        log.info("sms report result ${res as JSON}")
        return res
    }

    /*根据客户身份合并客户*/
    def mergeCustomerByIdentities(fromIdentityType, fromIdentityValue, toIdentityType, toIdentityValue) {
        def token = accessTokenCacheService.get(Constants.CLTOKEN)
        def url = "${serviceUrl}/v1/customerService/mergeCustomerByIdentities?access_token=${token}";
        def requestData = [
                "from": [
                        "identityType" : fromIdentityType,
                        "identityValue": fromIdentityValue
                ],
                "to"  : [
                        "identityType" : toIdentityType,
                        "identityValue": toIdentityValue
                ],
        ]
        def mergeResult
        log.info("mergeCustomerByIdentities--url: $url," + "====>requestData:${requestData as JSON}")
        try {
            mergeResult = com.convertlab.cd.http.HttpClient.postForObject(url, requestData)
        }
        catch (Exception e) {
            log.error("mergeCustomerByIdentities information--Exception:", e.message)
        }
        log.info("mergeCustomerByIdentities information--mergeResult: ${mergeResult as JSON}")
        return mergeResult
    }

    //根据客户id查询客户身份
    def getCustomerIdentityByCustomerId(customerId) {
        def token = accessTokenCacheService.get(Constants.CLTOKEN)
        def url = "${serviceUrl}/v1/customeridentities?access_token=${token}&customerIds=${customerId}"
        log.info("getCustomerIdentityByCustomerId--url: $url,identityType: ${customerId}")
        def result
        try {
            result = com.convertlab.cd.http.HttpClient.getForObject(url)
        }
        catch (Exception e) {
            log.error("getCustomerIdentityByCustomerId--Exception:", e.message)
        }
        log.info("getCustomerIdentityByCustomerId--result: ${result as JSON}")
        return result
    }
    //带身份创建客户   &mergeByMobile=false : 当客户属性手机号 或 邮箱相同时不会合并
    def addCustomerAndIdentities(requestData) {
        def token = accessTokenCacheService.get(Constants.CLTOKEN)
        def url = "${serviceUrl}/v1/customerandidentities?access_token=${token}&mergeByMobile=false"
        log.info("add customer information--url: $url," + "====>req:${requestData as JSON}")
        def result
        try {
            result = com.convertlab.cd.http.HttpClient.postForObject(url, requestData)
        }
        catch (Exception e) {
            log.error("add member information--Exception:", e.message)
        }
        log.info("add member information--result: ${result as JSON}")
        return result
    }
    //根据客户id合并客户
    def mergeCustomerById(fromCustomerId, toCustomerId) {
        def token = accessTokenCacheService.get(Constants.CLTOKEN)
        def url = "${serviceUrl}/v1/customerService/mergeCustomerById?access_token=${token}&fromId=${fromCustomerId}&toId=${toCustomerId}"
        log.info("mergeCustomerById information--url: $url")
        def result
        try {
            result = com.convertlab.cd.http.HttpClient.postForObject(url, null)
        }
        catch (Exception e) {
            log.error("mergeCustomerById information--Exception:", e.message)
        }
        log.info("mergeCustomerById information--result: ${result as JSON}")
        return result
    }
    //客户微信解绑
    def wechatUnbinding(requestData) {
        def token = accessTokenCacheService.get(Constants.CLTOKEN)
        def url = "${serviceUrl}/v1/customers/wechat/unbinding?access_token=${token}"
        log.info("wechatUnbinding information--url: $url" + "--requestData $requestData")
        def result
        try {
            result = com.convertlab.cd.http.HttpClient.postForObject(url, requestData)
        }
        catch (Exception e) {
            log.error("wechatUnbinding information--Exception:", e.message)
        }
        log.info("wechatUnbinding information--result: ${result as JSON}")
        return result
    }
    //删除客户
    def deleteCustomer(customerId) {
        def token = accessTokenCacheService.get(Constants.CLTOKEN)
        def url = "${serviceUrl}/v1/customers/${customerId}?access_token=${token}"
        log.info("deleteCustomer information--url: $url" + "customerId: $customerId")
        def result
        try {
            result = com.convertlab.cd.http.HttpClient.deleteForObject(url);
        }
        catch (Exception e) {
            log.error("deleteCustomer information--Exception:", e.message)
        }
        log.info("deleteCustomer information--result: ${result}")
        return result
    }
    //采集客户事件
    def pushEvent(requestData) {
        def token = accessTokenCacheService.get(Constants.CLTOKEN)
        def url = "${serviceUrl}/v1/collector/pushevent?access_token=${token}"
        log.info("pushevent information--url: $url" + "--requestData $requestData")
        def result
        try {
            result = com.convertlab.cd.http.HttpClient.postForObject(url, requestData)
        }
        catch (Exception e) {
            log.error("pushevent information--Exception:", e.message)
        }
        log.info("pushevent information--result: ${result}")
        return result
    }

}
