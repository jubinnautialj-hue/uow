package app

import com.convertlab.cd.http.HttpClient
import grails.converters.JSON
import org.springframework.beans.factory.annotation.Value

class DmhubInternalService {

    @Value('${apiServer.serverUrl}')
    def serverUrl
    @Value('${internalService.serverUrl}')
    def internalUrl
    @Value('${customerService.serverUrl}')
    String customerServiceUrl
    @Value('${lingyue.token}')
    def token

    def accessTokenCacheService
    def redisService


    def getCustomersByListId(list, rows, sinceId, tenantId) {
        def token = accessTokenCacheService.get(tenantId)
        def url = "${serverUrl}/v1/listMembers?" + "access_token=${token}&listId=${list}&rows=${rows}&sinceId=${sinceId}&sidx=customerId"
        def res = HttpClient.getForObject(url)
        log.info("get list members res is ${res as JSON}")
        return res.items
    }

    def getCustomerContext(customerIds, tenantId) {
        def token = accessTokenCacheService.get(tenantId)
        def idList = customerIds.join(',')
        def url = "${serverUrl}/v1/customers?idList=${idList}&access_token=${token}&select=id,mobile&rows=9999&decrypt=true"
        if (customerIds.size() == 0) {
            log.info("no customer Id")
            return
        }
        def res = HttpClient.getForObject(url)
        log.info("getCustomerContext result: ${res as JSON}")
        return res.rows
    }


    def sendSystemMessage(templateName, mobiles, vars, tenantId) {
        def url = "${internalUrl}/sms/templates/sendSystemSms?x_tenant_id=${tenantId}"
        def req = [templateName: templateName, mobiles: mobiles, vars: vars]
        def res = HttpClient.postForObject(url, req)
        log.info("send system result is ${res as JSON}")
        return res
    }

    def getCid(customerId, tenantId) {
        def res = [:]
        try {
            log.info("getCid customerServiceUrl: ${customerServiceUrl}, cid:${customerId}, tid:${tenantId}")
            res = HttpClient.getForObject("$customerServiceUrl/customerservice/encodeId?x_tenant_id=${tenantId}&id=${customerId}")
            log.info("getCid res: ${res}")
        } catch (Exception e) {
            log.error("getCid error:${customerId}", e)
        }
        return res.encodedIdStr
    }

    def getTenantCode(tenantId) {
        def key = "mms_setting:tenantCode:${tenantId}"
        def value = ""
        redisService.withRedis { jedis ->
            value = jedis.get(key)
            if (!value) {
                def url = "${internalUrl}/tenant/code?x_tenant_id=${tenantId}"
                def res = HttpClient.getForObject(url)
                value = res.tid
                jedis.set(key, value.toString())
            }
        }
        log.info("get teantCode is ${value}")
        return value
    }

    def createShortUrl(req, tenantId) {
        log.info("request to create short link ${req as JSON}")
        def res = HttpClient.postForObject("${internalUrl}/shortUrl/create?x_tenant_id=${tenantId}", req)
        log.info("result of create short link ${res as JSON}")
        return res
    }

}