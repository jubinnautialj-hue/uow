package app

import com.convertlab.rest.HttpClient
import common.Constants
import grails.converters.JSON
import org.springframework.beans.factory.annotation.Value

class UowApiService {

    @Value('${uow.serviceUrl}')
    String serviceUrl

    @Value('${dataExtractor.serverUrl}')
    String dataExtractorServerUrl

    @Value('${cmsServer.serverUrl}')
    String cmsServerUrl

    def accessTokenCacheService
    def currentTenant

    //---dispatcher------url
    def membersLists(args) {
        def token = accessTokenCacheService.get(Constants.CLTOKENV2)
        log.info("[accessTokenCacheService] request token:${token}")
        def url = "${serviceUrl}/v2/listMembers?access_token=${token}" + args
        log.info("[membersLists] request url:${url}")
        def res = HttpClient.getForObject(url)
        log.info("[membersLists] resp res:${res}")
        return res
    }

    //根据身份查询客户
    def findCustomerByIdentity(cdmid) {
        def token = accessTokenCacheService.get(Constants.CLTOKENV2)
        def url = "${serviceUrl}/v2/customers?id=${cdmid}&access_token=${token}"
        log.info("[findCustomerByIdentity] request url:${url}")
        def res = HttpClient.getForObject(url)
        return res
    }

    //查询客户App推送身份
    def findPushInfo(mobile) {
        def token = accessTokenCacheService.get(Constants.CLTOKENV2)
        def url = "${serviceUrl}/v2/pushInfo/getByCustomerIdentity?identityType=mobile&identityValue=${mobile}&access_token=${token}"
        log.info("[findPushInfo] request url:${url}")
        def res = HttpClient.getForObject(url)
        return res
    }

    //dataExtractorServerUrl
    def dataExtractor(requestData) {
        def eventJobUrl = "${dataExtractorServerUrl.toString()}/dataExtractTasks/?x_tenant_id=${currentTenant.get()}".toString()
        log.info("[dataExtractor] requestData: ${requestData as JSON}")

        def res = HttpClient.postForObject(eventJobUrl, requestData)

        log.info("[dataExtractor] res: ${res as JSON}")
        return res
    }

    //查询客户营销信息
    def findCampaignInfo(contentId) {
        def url = "${cmsServerUrl}/marketingCampaignNew/content?contentType=appPush&controller=marketingCampaignNew&action=listContent&contentId=${contentId}"
        log.info("[findCampaignInfo] request url:${url}")
        def res = HttpClient.getForObject(url)
        log.info("[findCampaignInfo] res :${res}")
        return res
    }
    //获取单个营销活动
    def findCampaignInfoByUuid(uuid) {
        def token = accessTokenCacheService.get(Constants.CLTOKENV2)
        def url = "${serviceUrl}/v2/campaign/${uuid}?access_token=${token}"
        log.info("findCampaignInfoByUuid request url:${url}")
        def res = HttpClient.getForObject(url)
        return res
    }
}
