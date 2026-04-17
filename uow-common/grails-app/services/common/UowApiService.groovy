package common

import com.convertlab.rest.HttpClient
import grails.converters.JSON
import org.springframework.beans.factory.annotation.Value

class UowApiService {

    @Value('${uow.serviceUrl}')
    String serviceUrl

    @Value('${cmsService.serverUrl}')
    String cmsService


    def accessTokenCacheService

    //根据customerId查询所有身份
    def bulkGetByCustomerId(event) {
        def token = accessTokenCacheService.get(Constants.CLTOKENV2)
        def url = "${serviceUrl}/v2/customerIdentityService/bulkGetByCustomerId?access_token=${token}"
        def res = HttpClient.postForObject(url, event)
        log.info("bulkGetByCustomerId res:${res as JSON}")
        return res
    }


    //NLP数据回传------url
    def customerEvents(args) {
        def token = accessTokenCacheService.get(Constants.CLTOKENV2)
        log.info("customerEvents request token:${token}")
        def url = "${serviceUrl}/v2/customerEvents?access_token=${token}" + args
        log.info("customerEvents request url:${url}")
        def res = HttpClient.getForObject(url)
        log.info("customerEvents resp res:${res}")
        return res
    }

    //获取表单数据
    def getFormData(args, tid) {
        try {
            def url = "${cmsService}/form/data/${args}&x_tenant_id=${tid}"
            log.info("getFormData request url:${url}")
            def resp = HttpClient.getForObject(url)
            log.info("getFormData resp:${resp as JSON}")
            return resp
        } catch (Exception e) {
            log.error("getFormData error", e)
            return null
        }
    }
}
