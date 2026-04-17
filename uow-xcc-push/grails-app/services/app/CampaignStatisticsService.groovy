package app

import com.convertlab.cd.http.HttpClient
import common.SmsUtils
import grails.converters.JSON
import org.hibernate.SQLQuery
import org.springframework.beans.factory.annotation.Value

/**
 * Created by look on 2021/01/17.
 */
class CampaignStatisticsService {

    @Value('${xcc.username}')
    String username
    @Value('${xcc.password}')
    String password
    @Value('${rest.createCampaign}')
    String createCampaign
    def nativeService
    /**
     * 查询资列表
     */
    def list(keyWord, tenantId, page, row) {
        def offset = (page -1) * row
        def keys = ["id", "tenantId","templateId","uuid", "vinsListId", "vinsListName", "vinsTotal","type","title","text", "shortText","visibleFrom", "visibleTo", "status", "downloads", "opens", "actionsTaken", "deletions", "lastUpdated", "dateCreated"]
        def selectKeys = keys.collect { SmsUtils.camel2Underline(it) }
        def sql = "SELECT "+ String.join(", ", selectKeys) + " FROM xcc_campaign_statistics " +
                " WHERE tenant_id = :tenantId  AND (title like :q or text like :q)  ORDER BY id DESC limit $offset, $row ;"

        log.info("currentTenantId: ${tenantId} keyWord: ${keyWord} ")
        SQLQuery nativeQuery = nativeService.createSqlQuery(sql)
        nativeQuery.setParameter('tenantId', tenantId)
        //nativeQuery.setParameter("status", AppNotificationTemplate.STATUS_INITIAL)
        nativeQuery.setParameter("q","%${keyWord}%".toString())
        def resultLists = nativeQuery.list()
        log.info("CampaignStatisticsLists: ${resultLists}")

        def templates = resultLists.collect { items ->
            (0..<keys.size()).collectEntries { idx -> [keys[idx], items[idx]] }
        }
        log.info("CampaignStatistics: ${templates}")

        def res = [rows: templates]
        def countSql = nativeService.createSqlQuery("select count(*) from xcc_campaign_statistics " +
                "where tenant_id = :tenantId  AND (title like :q or text like :q) ")
        countSql.setParameter('tenantId', tenantId)
        //countSql.setParameter("status", AppNotificationTemplate.STATUS_INITIAL)
        countSql.setParameter("q","%${keyWord}%".toString())

        int count = countSql.list()?.getAt(0)?: 0
        res['records'] = count
        return res
    }

}
