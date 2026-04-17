package common

import com.convertlab.cd.http.HttpClient
import constants.M2TokenErrorCode
import grails.converters.JSON
import model.PlatformInfo
import org.joda.time.DateTime
import org.springframework.beans.factory.annotation.Value

class M2ApiTokenCacheService {
    public static map = new HashMap<String, String>()

    @Value('${m2.platform}')
    String platform

    @Value('${m2.plainText}')
    String plainText

    @Value('${m2.ciphertextBlob}')
    String ciphertextBlob
    def m2ApiService

    def get(key) {
        def value = map.get(key)
        return value
    }

    def set(key, value) {
        map.put(key, value)
    }

    def refreshAll() {
        String currentDay = DateTime.now().plusHours(8).toString("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'");
        PlatformInfo platformInfo = new PlatformInfo()
        platformInfo.ciphertextBlob = ciphertextBlob
        platformInfo.platform = platform
        platformInfo.plainText = plainText
        log.info("platform: ${platform} plainText: ${plainText}")
        String apiKey = ApiKeyUtils.getApiKey(currentDay, platformInfo)
        log.info("currentDay: ${currentDay} apiKey: ${apiKey}")
        def requestData = ["platform": platform, "timeStamp": currentDay, "apiKey": apiKey]
        String token = m2ApiService.getToken(requestData)
        log.info("refreshToken: ${token}")
        this.set(constants.Constants.MTOKEN, token)
    }
}