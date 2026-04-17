package app

import com.convertlab.rest.HttpClient
import grails.converters.JSON
import groovy.json.JsonSlurper
import org.springframework.beans.factory.annotation.Value
import org.springframework.http.HttpEntity
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpMethod
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.web.client.HttpClientErrorException

import javax.servlet.http.HttpServletRequest

class DmhubInternalService {

    @Value('${internalService.serverUrl}')
    def internalUrl

    def redisService

    def getCustomersByListId(list, rows, sinceId, tenantId) {
        def url = "${internalUrl}/listmembers?listId=${list}&rows=${rows}&sinceId=${sinceId}&sidx=customerId&x_tenant_id=${tenantId}"
        def res = HttpClient.getForObject(url)
        log.info("customers lists:${res as JSON}")
        return res
    }

    def getCustomerContext(customerIds, vars, tenantId) {
        def url = "${internalUrl}/customers/findCustomersContext?x_tenant_id=${tenantId}"
        def req = [customerIds: customerIds, select: vars]
        if (customerIds.size() == 0) {
            log.info("no customer Id")
            return
        }
        log.info("getCustomerContext with request ${req as JSON}")
        def res = HttpClient.postForObject(url, req)
        log.info("getCustomerContext result: ${res as JSON}")
        return res
    }

    def pushEvent(data) {
        log.info("event data info ${data as JSON}")
        def res = HttpClient.postForObject("$internalUrl/v2/customerEvents?x_tenant_id=${data.tenantId}", data)
        log.info("pushEvent result: $res")
    }

    def batchPushEvent(tenantId, data) {
        log.info("batch event data info ${data as JSON}")
        def res = HttpClient.postForObject("$internalUrl/v2/customerEvents/bulkAdd?x_tenant_id=${tenantId}", data)
        log.info("batchPushEvent result: $res")
    }

    def sendSystemMessage(templateName, mobiles, vars, tenantId) {
        def url = "${internalUrl}/sms/templates/sendSystemSms?x_tenant_id=${tenantId}"
        def req = [templateName: templateName, mobiles: mobiles, vars: vars]
        def res = HttpClient.postForObject(url, req)
        log.info("send system result is ${res as JSON}")
        return res
    }

    def getTenantCode(tenantId) {
        def key = "banner_setting:tenantCode:${tenantId}"
        def value = ""
        redisService.withRedis { jedis ->
            jedis.set(key, 0.toString())
            value = jedis.get(key)
            if (!value || value == "0") {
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
        def res = HttpClient.postForObject("${internalUrl}/shortUrl/create?x_tenant_id=${tenantId}", req)
        log.info("result of create short link $res")
        return res
    }

    def getApprovalSettingsByContentType(tenantId, pluginId) {
        HttpClient.getForObject("${internalUrl}/approvalProcessService/getByContentType?x_tenant_id=${tenantId}&contentType=${pluginId}")
    }

    def initiateApprovalProcess(request, tenantId, userId, userName) {
        def data = request.JSON
        HttpEntity entity = getHttpEntity(request, data)
        def url = "${internalUrl}/approvalProcessService/initiate?x_tenant_id=${tenantId}&x_user_id=${userId}&x_user_name=${userName}".toString()
        ResponseEntity<String> res
        try {
            res = HttpClient.getRestTemplate().<String> exchange(url, HttpMethod.POST, entity, String.class)
        } catch (HttpClientErrorException e) {
            log.error("Http client got error status respnse: ${e.responseBodyAsString}")
            throw e
        }

        return res
    }

    private def getHttpEntity(HttpServletRequest request, body) {
        HttpHeaders headers = new HttpHeaders()
        headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON))
        headers.setContentType(MediaType.APPLICATION_JSON)
        headers.add("user-agent", "AppleWebKit")
        if (request) {
            ["x_tenant_id", "x_user_id", "x_user_name"].each { name ->
                def headerValue = request.getHeader(name)
                if (headerValue != null) {
                    headers.set(name, headerValue)
                }
            }
        }
        HttpEntity entity = new HttpEntity(body.toString(), headers)
        log.info("headers: ${headers}")
        return entity
    }

}