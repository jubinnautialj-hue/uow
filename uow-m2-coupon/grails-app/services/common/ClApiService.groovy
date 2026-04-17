package common

import constants.Constants
import grails.converters.JSON
import org.springframework.beans.factory.annotation.Value

class ClApiService {

    def accessTokenCacheNewService
    /*@Value('${convertlab.serviceUrl}')
    String serviceUrl*/
    @Value('${apiV2Server.serverUrl}')
    String serviceUrl

    //采集客户事件
    def pushCustomerEvent(tenantId, event) {
        def result
        try {
            log.info("pushTenantId:${tenantId}")
            def token = accessTokenCacheNewService.get(common.Constants.CLTOKEN)
            log.info("pushCustomeToken:${token}")
            def url = "${serviceUrl}/v2/customerEvents?access_token=${token}"
            log.info("pushCustomerEvent:${event as JSON}")
            result = com.convertlab.cd.http.HttpClient.postForObject(url, event)
        } catch (Exception e) {
            log.error("pushCustomerEvent error: ${e.message}")
        }
        return result
    }

    def searchCustomerEvent(tenantId, customerId, event) {
        def result
        try {
            log.info("searchTenantId:${tenantId}")
            def token = accessTokenCacheNewService.get(common.Constants.CLTOKEN)
            log.info("searchCustomeToken:${token}")
            def url = "${serviceUrl}/v2/customerEvents?access_token=${token}&customerId=${customerId}&event=${event}"
            log.info("searchCustomerUrl:${url}")
            result = com.convertlab.cd.http.HttpClient.getForObject(url)
        } catch (Exception e) {
            log.error("searchCustomerEvent error: ${e.message}")
        }
        return result
    }
}
