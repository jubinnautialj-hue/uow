package m2

import com.convertlab.cd.http.HttpClient
import constants.Constants
import constants.M2TokenErrorCode
import grails.converters.JSON
import org.springframework.beans.factory.annotation.Value

class M2ApiService {
    @Value('${m2.url}')
    String prodUrl

    def m2ApiTokenCacheService

    def queryVoucherList(requestData) {
        def url = "${prodUrl}/m2/openapi/voucher/v1/queryVoucherList"
        log.info("queryVoucherList-requestData url: ${url} requestData:${requestData as JSON}")

        def header = getHeader()
        log.info("queryVoucherList-header: ${header as JSON}")
        def result
        try {
            result = HttpClient.postForObject(url, requestData, header)
        }
        catch (Exception e) {
            log.error("queryVoucherListException:", e.message)
        }
        log.info("ListResult: ${result}")
        return result
    }

    private Map getHeader() {
        def token = m2ApiTokenCacheService.get(Constants.MTOKEN)
        log.info("HeaderToken: ${token}")
        def header = ["Content-Type": "application/json", "client-type": "UOW", accessToken: token]
        return header
    }

    def getToken(requestData) {
        //def requestData=["platform":platform,"timeStamp":currentDay,"apiKey":apiKey]
        def url = "${prodUrl}/m2/openapi/platform/v1/login"
        log.info("m2TokenRequestData url: ${url} requestData:${requestData as JSON}")
        String token = ""
        try {
            def result = HttpClient.postForObject(url, requestData)
            log.info("m2TokenResult: ${result as JSON}")
            if (result.msgCode == M2TokenErrorCode.SUCCESS) {
                token = result.data.token
            }
        }
        catch (Exception e) {
            log.error("m2TokenRequestException:", e.message)
        }
        return token
    }

}