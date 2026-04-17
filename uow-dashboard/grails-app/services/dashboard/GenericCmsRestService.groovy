package dashboard

import com.convertlab.rest.HttpClient
import org.springframework.beans.factory.annotation.Value

class GenericCmsRestService {

    @Value('${cmsServer.serverUrl}')
    String cmsServerUrl

    def getForObject(String service, payload) {
        log.info("cmsServer $cmsServerUrl$service")
        return HttpClient.getForObject("$cmsServerUrl$service", payload)
    }

    def post(String service, payload) {
        return HttpClient.post("$cmsServerUrl$service", payload)
    }
}
