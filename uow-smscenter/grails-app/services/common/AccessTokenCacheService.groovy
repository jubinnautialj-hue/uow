package common

import com.convertlab.cd.http.HttpClient
import constants.Constants
import grails.converters.JSON
import org.springframework.beans.factory.annotation.Value

class AccessTokenCacheService {
	public static map = new HashMap<String, String>()

	@Value('${convertlab.appId}')
    String appId

	@Value('${convertlab.appSecret}')
    String appSecret

	@Value('${convertlab.serviceUrl}')
	String serviceUrl

	def get(key){
		def value = map.get(key)
		return value
	}
	
	def set(key, value){
		map.put(key, value)
	}

	def refreshAll(){
		log.info("refreshAppId:${appId}")
		def res = HttpClient.getForObject("${serviceUrl}/security/accesstoken?grant_type=client_credentials&appid=${appId}&secret=${appSecret}")
		log.info("get token result ${res as JSON}")
		if(res.access_token){
			this.set(Constants.CLTOKEN, res.access_token)
		}
	}
}