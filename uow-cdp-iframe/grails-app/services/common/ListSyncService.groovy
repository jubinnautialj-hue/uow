package common

import com.convertlab.rest.HttpClient
import org.springframework.beans.factory.annotation.Value

/**
 * Created by look on 2021/04/21.
 */
class ListSyncService {

    @Value('${uow.serviceUrl}')
    String serviceUrl

    def accessTokenCacheService

    def kafkaProducerService

    /**
     * 清空群组
     * @param template
     * @return totalVins
     */
    def deleteListMember(tenantId, listId) {
        log.info("deleteListMember ${listId}")
        long startId = 0, limit = 1000
        while (true) {
            List<Long> listMembers = this.listMembers(listId as long, startId, limit)
            listMembers.each { customerId ->
                def data = [tenantId: tenantId, listId: listId as long, customerId: customerId, type: "static"]
                log.info("deleteListMember ${listId}:data:${data}")
                kafkaProducerService.send("delete_list_member", customerId, data)
            }

            if (listMembers.size < limit) {
                break
            }
            startId = listMembers.get(listMembers.size - 1)
        }
    }

    /**
     * 分页查询群组成员
     * @param listId
     * @param startId
     * @return
     */
    def listMembers(listId, startId, limit) {
        def res
        try {
            def token = accessTokenCacheService.get(Constants.CLTOKENV2)
            def url = "${serviceUrl}/v2/listMembers?listId=${listId}&limit=${limit}&sort=customerId&customerId[gt]=${startId}&access_token=${token}"
            res = HttpClient.getForObject(url)
            log.info("listMembers ${listId}:start:${startId}:limit:${limit}, res(${res?.customerIds.size}): ${res}")

        } catch (Exception e) {
            log.error("listMembers error${listId}:start:${startId}:limit:${limit}")
            log.error("listMembers error", e)
        }
        return res ? res.customerIds : []
    }
}
