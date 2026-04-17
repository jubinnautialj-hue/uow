import com.convertlab.rest.HttpClient
import com.fasterxml.jackson.databind.ObjectMapper
import common.HttpComponentsClientRestfulHttpRequestFactory
import grails.converters.JSON
import grails.gorm.transactions.Transactional
import org.springframework.beans.factory.annotation.Value
import org.springframework.http.HttpEntity
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpMethod
import org.springframework.http.MediaType
import org.springframework.http.client.SimpleClientHttpRequestFactory
import org.springframework.web.client.RestTemplate

class CdpListMappingService {

    @Value('${customerService.serverUrl}')
    String customerServiceUrl

    @Value('${internalService.serverUrl}')
    String internalServiceUrl

    @Value('${uow.tenantId}')
    Integer tenantId

    def currentTenant
    def nativeSqlService
    RestTemplate restTemplate

    def init() {
        SimpleClientHttpRequestFactory clientHttpRequestFactory = new SimpleClientHttpRequestFactory()

        clientHttpRequestFactory.setConnectTimeout(60000)
        clientHttpRequestFactory.setReadTimeout(60000)
        restTemplate = new RestTemplate(clientHttpRequestFactory)
        restTemplate.setRequestFactory(new HttpComponentsClientRestfulHttpRequestFactory())
    }

    def findByListId(listId) {
        def tid = currentTenant.get()
        log.info("customerfindByListId customerServiceUrl: ${customerServiceUrl} listId:${listId} currentTenant:${tid}")
        def res = HttpClient.getForObject("$customerServiceUrl/lists/${listId}/all?x_tenant_id=${tid}")
        log.info("customerfindByListId res: ${res}")
        return res ? res : null
    }

    def list(payload) {
        def tid = currentTenant.get()
        log.info("customerlist customerServiceUrl: ${customerServiceUrl} payload: ${payload}")
        def res = HttpClient.getForObject("$customerServiceUrl/lists?x_tenant_id=${tid}" + payload)
        log.info("customerlist res: ${res as JSON}")
        return res ? res : null
    }

    def listByPayload(params, payload) {
        def tid = currentTenant.get()
        def res
        try {
            String customerServiceUrl = "$customerServiceUrl/lists?x_tenant_id=${tid}" + params
            log.info("customerlistByPayload customerServiceUrl: ${customerServiceUrl}, tid:${tid}, payload: ${payload}")
            def str = new ObjectMapper().writeValueAsString(payload)
            HttpHeaders headers = new HttpHeaders()
            headers.setContentType(MediaType.APPLICATION_JSON)
            HttpEntity<String> entity = new HttpEntity<String>(str, headers)
            res = restTemplate.exchange(customerServiceUrl, HttpMethod.GET, entity, Map.class)
            log.info("customerlistByPayload res: ${res.getBody() as JSON}")
        } catch (Exception e) {
            log.error("listByPayload error: ${e.message}", e)
        }
        return res ? res.getBody() : null
    }

    def queryByFolder(payload, data) {
        def tid = currentTenant.get()
        log.info("customerqueryByFoldercustomerServiceUrl: ${customerServiceUrl} payload: ${payload}")
        def res = HttpClient.post("$customerServiceUrl/lists/queryByFolder?x_tenant_id=${tid}" + payload, data)
        log.info("customerqueryByFolder res: ${res}")
        return res ? res : null
    }

    def save(data) {
        log.info("customerlist internalServiceUrl: ${internalServiceUrl} saveData: ${data}")
        // def   tenantId=currentTenant.get()
        // def header = ['x_tenant_id': tenantId, 'Content-Type':'application/json']
        def res = HttpClient.post(internalServiceUrl + "/lists?x_tenant_id=${tenantId}", data)
        log.info("customerlist saveRes: ${res}")
        return res ? res : null
    }

    def checkName(payload) {
        log.info("customerlist internalServiceUrl: ${internalServiceUrl} checkName: ${payload}")
        // def   tenantId=currentTenant.get()
        // def header = ['x_tenant_id': tenantId, 'Content-Type':'application/json']
        def tid = currentTenant.get()
        def res = HttpClient.getForObject("$customerServiceUrl/lists/checkName?x_tenant_id=${tid}" + payload)
        log.info("customerlist checkNameRes: ${res}")
        return res ? res : null
    }

    def batchGetCount(payload) {
        log.info("customerlist batchGetCount: ${internalServiceUrl} payload: ${payload}")
        def res = HttpClient.post("$customerServiceUrl/listservice/batchgetcount?x_tenant_id=${tenantId}", payload)
        log.info("customerlist batchGetCount res: ${res}")
        return res ? res[0].count : 0
    }

    @Transactional
    def deleteBySegmentId(segmentId) {
        log.info("delete Mapping and Task by segmentId: ${segmentId}")
        def sql = "delete from cdp_list_mapping where segment_id = :segmentId"
        def sqlTask = "delete from sync_customer_task where segment_id = :segmentId"
        def rows = nativeSqlService.executeUpdate(sql, [segmentId: segmentId])
        def rowTask = nativeSqlService.executeUpdate(sqlTask, [segmentId: segmentId])
        log.info("delete Mapping and Task (${rows}) (${rowTask})")
    }

    def updataList(id, data) {
        def tid = currentTenant.get()
        log.info("updataCustomerlist customerServiceUrl: ${customerServiceUrl} payload: ${data}")
        def res = HttpClient.putForObject("$customerServiceUrl/lists/${id}?x_tenant_id=${tid}", data)
        log.info("updataCustomerlist res: ${res as JSON}")
        return res ? res : null
    }
}
