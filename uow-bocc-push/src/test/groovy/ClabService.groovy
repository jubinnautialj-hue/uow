import com.convertlab.cd.http.HttpClient

class ClabService {
    static void main(String[] args) {
        try {
            def customerId = 500000000000000036

            def name = getCustomerAttr(customerId, "name")
            def copid = getCustomerAttr(customerId, "attr15", true)

            println "name: $name"
            println "copid: $copid"
        } catch (Exception e) {
            println "HttpClientEnhancer $e"
        }
    }

    def static getCustomerAttr(customerId, attr, boolean ... isExtAttr) {
        try {
            def url = "https://uow-dev-api.lingyue-digital.com"
            def token = "155ace6ce359ea9fd2af4c16c7767471"
            def resp = HttpClient.getForObject("${url}/v1/customers/${customerId}?access_token=${token}")
            return isExtAttr ? resp?.attr?.get(attr) : resp?.get(attr)
        } catch (Exception e) {
            println "getCustomerAttr $e"
        }
    }

    static String businessId(parsedExtras) {
        (parsedExtras?.id) ? parsedExtras?.id : parsedExtras?.ID
    }
}
