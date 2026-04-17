package app

import com.convertlab.cd.http.HttpClient
import com.convertlab.errors.CommonErrors
import grails.converters.JSON
import org.springframework.beans.factory.annotation.Value

class DmhubTokenService {

	@Value('${apiServer.serverUrl}')
	def apiServerUrl

	@Value('${lingyue.apiServerUrl}')
	def apiUrl
	@Value('${lingyue.appId}')
	def appid
	@Value('${lingyue.appSecret}')
	def secret

	def tenantHelper
	def redisService
	def currentTenant

	def getToken(tenantId){
		log.info("get tenantId from intercepter:${tenantId.toString()}")
		def token = ""
		def key = "dmhub::token::${tenantId}".toString()
		log.info("the key is ${key}")
		redisService.withRedis{ jedis->
			token = jedis.get(key)
			log.info("token is $token")
		}
		return token
	}

	def refreshAll(){
		def list
		tenantHelper.doWithoutTenant{
			list = DmhubSetting.list()
		}
		if(!list || list.size() == 0){
			log.info("==>not DmhubSetting found")
			return
		}
		list.each{
			def url = "${apiServerUrl}/security/accesstoken?grant_type=client_credentials&appid=${it.appId}&secret=${it.appSecret}"
//			log.info("url is $url")
			def res = HttpClient.getForObject(url)
			log.info("getting token for ${it.tenantId}: ${res as JSON}")
			def token = res.access_token
			if(token){
				def key = "dmhub::token::${it.tenantId}".toString()
				def keyNoTenant = "dmhub::token".toString()
				redisService.withRedis{ jedis->
					jedis.set(key, token)
					jedis.set(keyNoTenant, token)
//					log.info("setting prizes: ${token}")
					jedis.expire(key, 2*3600)
				}
			}
		}
	}

	//获取token
	def getToken() {
		def url = "${apiUrl}/security/accesstoken?grant_type=client_credentials&appid=${appid}&secret=${secret}"
		log.info("Obtain token url: $url")
		def result
		try {
			result = HttpClient.getForObject(url)
		}
		catch (Exception e) {
			log.error("Obtain token exception:", e)
			return CommonErrors.DATA_NOT_FOUND.errorObject("Failed to obtain token")
		}
		log.info("Obtain token result: ${result as JSON}")
		return result.access_token
	}

}