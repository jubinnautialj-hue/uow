package common

import constants.Constants
import grails.converters.JSON
import org.springframework.beans.factory.annotation.Value

class ClApiService {

    def accessTokenCacheService

    @Value('${convertlab.serviceUrl}')
    String serviceUrl

    def smsReport(data) {
        try {
            def token = accessTokenCacheService.get(Constants.CLTOKEN)
            def url = "${serviceUrl}/v1/sms/report?access_token=${token}"
            log.info("sms report request with ${data as JSON}")
            def res = com.convertlab.rest.HttpClient.post(url, data)
            log.info("sms report result ${res as JSON}")
            return res
        } catch (Exception e) {
            log.error("sms report error data: ${data as JSON}", e)
            return null
        }
    }

    def BulkCustomerEvents(data) {
        try {
            def token = accessTokenCacheService.get(Constants.CLTOKENV2)
            def url = "${serviceUrl}/v2/customerEvents/bulkAdd?access_token=${token}"
            def res = com.convertlab.cd.http.HttpClient.postForObject(url, data)
            return res
        } catch (Exception e) {
            log.error("BulkCustomerEvents error data: ${data as JSON}", e)
            return null
        }
    }

    //创建客户事件
    def customerEvents(event) {
        try {
            def token = accessTokenCacheService.get(Constants.CLTOKENV2)
            def url = "${serviceUrl}/v2/customerEvents?access_token=${token}"
            def res = com.convertlab.cd.http.HttpClient.postForObject(url, event)
            return res
        } catch (Exception e) {
            log.error("customerEvents error data: ${event as JSON}", e)
            return null
        }
    }
    //批量采集客户事件
    def batchpushCustomerEvent(event) {
        try {
            def access_token = accessTokenCacheService.get(Constants.CLTOKEN)
            def url = "${serviceUrl}/v1/collector/batchPushEvents?access_token=${access_token}"
            log.info("batchPushCustomerEventUrl： ${url}")
            log.info("batchPushCustomerEvent:${event as JSON}")
            return com.convertlab.cd.http.HttpClient.postForObject(url, event)
        } catch (Exception e) {
            log.error("batchpushCustomerEvent error data: ${event as JSON}", e)
            return null
        }
    }
}
