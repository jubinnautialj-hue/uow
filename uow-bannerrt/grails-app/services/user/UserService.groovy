package user

import com.convertlab.rest.HttpClient
import grails.gorm.transactions.Transactional
import org.springframework.beans.factory.annotation.Value
import grails.converters.JSON

@Transactional
class UserService {

    @Value('${copServer.serverUrl}')
    String copServer

    def getUserInfo(apiToken){
        def headers = [Authorization: "Bearer ${apiToken}"]
        def res = [:]
        try {
            res = HttpClient.getForObject("$copServer/api/v3/profile", headers)
        }catch(Exception e){
            log.info("failed to get profile", e)
        }
        //def res = [msg:"success", code: 200, data:[gcid:"1234",ucid:"asfdfa"]]

        log.info("${res as JSON}")
        res
    }

}
