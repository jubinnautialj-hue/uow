import com.convertlab.rest.HttpClient
import org.apache.commons.lang3.StringUtils
import org.springframework.beans.factory.annotation.Value

class GoodsGeneralService {

    @Value('${goodsServer.serverUrl}')
    String serverUrl

    @Value('${uow.tenantId}')
    Integer tenantId

    def currentTenant

    def queryByFolder(payload, data) {
        log.info("goodsqueryByFolder goodsServiceUrl: ${serverUrl} payload: ${payload}")
        def tid = currentTenant.get()
        def res = HttpClient.post("$serverUrl/list/queryByFolder?x_tenant_id=${tid}" + payload, data)
        log.info("goodsqueryByFolder res: ${res}")
        return res ? res : null
    }

    def list(payload) {
        log.info("goodslist goodsServiceUrl: ${serverUrl} payload: ${payload}")
        def tid = currentTenant.get()
        def res = HttpClient.getForObject("$serverUrl/list?x_tenant_id=${tid}" + payload)
        log.info("goodslist res: ${res}")
        return res ? res : null
    }

    def listById(id) {
        log.info("goodsfindByListId goodsServiceUrl: ${serverUrl} listId:${id}")
        def tid = currentTenant.get()
        def res = HttpClient.getForObject(serverUrl + "/list/${id}?x_tenant_id=${tid}")
        log.info("goodsfindByListId res: ${res}")
        return res ? res : null
    }

    def save(data) {
        log.info("goodslist goodsServiceUrl: ${serverUrl} saveData: ${data}")
        def res = HttpClient.post(serverUrl + "/list?x_tenant_id=${tenantId}", data)
        log.info("goodslist saveRes: ${res}")
        return res ? res : null
    }

    def batchGetCount(data) {
        log.info("goodslist batchGetCount: ${serverUrl} data: ${data}")
        def res = HttpClient.post(serverUrl + "/list/batchCount?x_tenant_id=${tenantId}", data)
        log.info("goodslist batchGetCount res: ${res}")
        return res ? res[0].count : 0
    }

    def index(queryString, data, tid) {
        log.info("goodsListIndex goodsServiceUrl: ${serverUrl}, queryString:${queryString}, data:${data}, tenantId:${tid}")
        def res = HttpClient.post(serverUrl + "/goods/index?x_tenant_id=${tid}" + "&" + queryString, data)
        log.info("goodsListIndex res: ${res}")
        return res ? res : null
    }

    def hide(String aims, Integer before, Integer after) {
        String beforeNum = aims.substring(0, before);
        String afterNum = aims.substring(aims.length() - after, aims.length());
        return beforeNum + "" + StringUtils.leftPad(afterNum, aims.length() - before, "*");
    }

    def goodsId(queryString, info, tid) {
        log.info("goodsListIndex goodsServiceUrl: ${serverUrl}, queryString:${queryString}, tenantId:${tid}")
        def res = HttpClient.getForObject(serverUrl + info + "?" + queryString + "&x_tenant_id=${tid}")
        log.info("goodsListIndex res: ${res}")
        return res ? res : null
    }
}
