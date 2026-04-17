package dashboard

import com.convertlab.rest.HttpClient
import org.springframework.beans.factory.annotation.Value

class GenericQueryRestService {

    @Value('${impalaQueryServer.serverUrl}')
    String impalaQueryServer

    def post(String service, payload) {
        return HttpClient.post("$impalaQueryServer$service", payload)
    }
}
