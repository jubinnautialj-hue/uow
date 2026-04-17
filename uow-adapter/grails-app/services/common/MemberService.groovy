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

    @Value('${convertlab.serviceUrl}')
    String serviceUrl

    def getCustomer(def id) {
        def token = accessTokenCacheService.get(Constants.CLTOKEN)
        def url = "${serviceUrl}/v1/customers/${id}?access_token=${token}"
        def res = HttpClient.getForObject(url)
        log.info("getCustomer res: ${res as JSON} ")
        return res
    }

    def pushCustomerEvent(event) {
        def access_token = accessTokenCacheService.get(Constants.CLTOKEN)
        def url = "${serviceUrl}/v1/collector/pushevent?access_token=${access_token}"
        log.info("pushCustomerEvent:${event as JSON}")
        HttpClient.postForObject(url, event)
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
}