package common

import constants.Constants
import org.springframework.beans.factory.annotation.Value

class ClApiV2Service {
    def accessTokenCacheService

    @Value('${convertlab.serviceUrl}')
    String serviceUrl


    /**
     * push推送
     * @param event
     * @return
     */
    def appPush(event) {
        def token = accessTokenCacheService.get(Constants.CLTOKENV2)
        def url = "${serviceUrl}/v2/pushInfo/register?access_token=${token}"
        def result
        try {
            result = com.convertlab.cd.http.HttpClient.postForObject(url, event)
        }
        catch (Exception e) {
            log.error("appPush member information--Exception:", e)
        }
        return result
    }

    /**
     * 批量加群
     * @param event
     * @return
     */
    def bulkAdd(event) {
        def token = accessTokenCacheService.get(Constants.CLTOKENV2)
        def url = "${serviceUrl}/v2/listMembers/bulkAdd?access_token=${token}"
        def result
        try {
            result = com.convertlab.cd.http.HttpClient.postForObject(url, event)
        }
        catch (Exception e) {
            log.error("listMembers bulkAdd error:${e.message}", e)
        }
        return result
    }

    /**
     * 批量加事件
     * @param event
     * @return
     */
    def batchCustomerEvents(event) {
        def token = accessTokenCacheService.get(Constants.CLTOKENV2)
        def url = "${serviceUrl}/v2/customerEvents/bulkAdd?access_token=${token}"
        def result
        try {
            result = com.convertlab.cd.http.HttpClient.postForObject(url, event)
        }
        catch (Exception e) {
            log.error("batchCustomerEvents bulkAdd error:${e.message}", e)
        }
        return result
    }

    /**
     * 单个用户加事件
     * @param event
     * @return
     */
    def customerEvents(event) {
        def token = accessTokenCacheService.get(Constants.CLTOKENV2)
        def url = "${serviceUrl}/v2/customerEvents?access_token=${token}"
        def result
        try {
            result = com.convertlab.cd.http.HttpClient.postForObject(url, event)
        }
        catch (Exception e) {
            log.error("customerEvents error:${e.message}", e)
        }
        return result
    }
}
