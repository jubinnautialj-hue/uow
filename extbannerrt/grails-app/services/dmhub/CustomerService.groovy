package dmhub

import com.convertlab.rest.HttpClient
import org.springframework.beans.factory.annotation.Value

class CustomerService {

    @Value('${internalService.serverUrl}')
    String serverUrl

    def bulkGetListMembers(tenantId, data) {
        HttpClient.postForObject("$serverUrl/v2/listMembers/bulkGet?x_tenant_id=${tenantId}", data)
    }

    def bulkGetCustomerTags(tenantId, data) {
        HttpClient.postForObject("$serverUrl/v2/customerTags/bulkGet?x_tenant_id=${tenantId}", data)
    }

    def findCustomerByIdentity(tenantId, identityType, identityValue) {
        HttpClient.getForObject("$serverUrl/v2/customerService/findCustomerByIdentity?x_tenant_id=${tenantId}&identityType=${identityType}&identityValue=${identityValue}")
    }

}