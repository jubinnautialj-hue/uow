package banner

import com.convertlab.cd.http.HttpClient
import grails.converters.JSON
import org.springframework.beans.factory.annotation.Value

/**
 * Created by look on 2021/03/17.
 */
class BannerService {

    @Value('${bannerrtServer.serverUrl}')
    String serverUrl

    def get(params) {
        def resp
        if (params) {
            def headers = [access_token: params.access_token, user_id: params.user_id]
            log.info("get banner headers: ${headers as JSON}, params: ${params as JSON}")
            resp = HttpClient.getForObject(serverUrl + "/api/get?banner=${params.banner}&user_type=${params.user_type}&channel=${params.channel}&touch_type=${params.touch_type}", headers)
            log.info("get banner resp: ${resp as JSON}")
        }
        return resp
    }

    def startup(params) {
        def resp
        if (params) {
            def headers = [user_id: params.user_id]
            log.info("get banner headers: ${headers as JSON}, params: ${params as JSON}")
            resp = HttpClient.getForObject(serverUrl + "/api/startup?banner=${params.banner}&user_type=${params.user_type}&channel=${params.channel}", headers)
            log.info("get banner resp: ${resp as JSON}")
        }
        return resp
    }
}
