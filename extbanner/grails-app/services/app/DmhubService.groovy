package app

import com.convertlab.rest.HttpClient
import grails.converters.JSON
import org.springframework.beans.factory.annotation.Value

class DmhubService {

	@Value('${apiServer.serverUrl}')
	def apiServerUrl
	@Value('${zjSmsEventBase.name}')
	def zjSmsEventBase
	@Value('${zjSmsSend.name}')
	def zjSmsSend
	@Value('${zjSmsDelivered.name}')
	def zjSmsDelivered
	@Value('${zjSmsUnsubscribe.name}')
	def zjSmsUnsubscribe
	@Value('${zjSmsFailed.name}')
	def zjSmsFailed

	def accessTokenCacheService

	def addEvent(type,
				 content, method){
//		log.info("type:$type,method is:${method},content:${content as JSON}")
		def event =  zjSmsEventBase + zjSmsSend
		if(type == 'delivered'){
			event =  zjSmsEventBase + zjSmsDelivered
		}
		if(type == "failed"){
			event =  zjSmsEventBase + zjSmsFailed
		}
		if(type == 'unsubscribe'){
			event =  zjSmsEventBase + zjSmsUnsubscribe
		}
		def token = accessTokenCacheService.get(content.tenantId)
		def url = "${apiServerUrl}/v1/collector/pushevent?access_token=${token}".toString()
		def req = [
                source:"banner",
                event:event,
                channelType:"超级短信",
//                externalId:DateUtil.timeStampAddRandom()
		]

		if(content.batchId){
			req.attr1 = content.batchId //群发的发送批次
		}
		if(content.name){
			req.contentName = content.name
		}
		if(content.templateId){
			req.targetId = content.templateId
		}
		if(content.customerId){
			req.customerId = content.customerId
		}else {
			req.identityType = "mobile"
			req.identityValue = content.phone
		}

		if(content.campaign){
			req.campaign = content.campaign
		}

		if(content.sendDate){
			req.date = content.sendDate.format("yyyy-MM-dd'T'HH:mm:ss'Z'").toString()
//			log.info("date is :${req.date}")
		}

		def res = HttpClient.postForObject(url.toString(),req)
		log.info("add event  ${type} ${method} banner request is :${req as JSON},result is : ${res as JSON}")
		return res
	}

}