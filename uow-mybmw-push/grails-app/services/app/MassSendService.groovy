package app

import com.google.common.cache.CacheBuilder
import com.google.common.cache.CacheLoader
import com.google.common.cache.LoadingCache

import java.util.concurrent.TimeUnit

/**
 * Created by cc on 2020/5/27.
 */
class MassSendService {

    LoadingCache<String, Object> massSendCache = CacheBuilder.newBuilder().maximumSize(50).expireAfterWrite(10, TimeUnit.MINUTES).build(
            new CacheLoader<String, Object>() {
                @Override
                Object load(String key) throws Exception {
                    loadMassSend(key)
                }
            }
    )

    def tenantHelper
    def nativeSqlService

    def getByMassSendId(tenantId, massSendId) {
        AppNotificationMassSend massSend = null
        if (!tenantId || !massSendId) return massSend
        tenantHelper.doWithTenantId(tenantId as Integer) {
            try {
                massSend = AppNotificationMassSend.findByMassSendId(massSendId as Long)
            } catch (Exception e) {
                log.error("failed to get mass send, tenantId: ${tenantId}, massSendId: ${massSendId}", e)
            }
        }
        return massSend
    }

    def deleteAllByChannelIds(tenantId, channelIds) {
        log.info("delete all mass sends with tenantId: ${tenantId}, channelIds: ${channelIds}")
        def sql = "delete from mybmw_app_notification_mass_send where tenant_id = :tenantId and channel_id in :channelIds"
        def rows = nativeSqlService.executeUpdate(sql, [tenantId: tenantId, channelIds: channelIds])
        log.info("${rows} mass sends deleted")
    }

    def deleteAllByTemplateIds(tenantId, templateIds) {
        log.info("delete all mass sends with tenantId: ${tenantId}, templateIds: ${templateIds}")
        def sql = "delete from mybmw_app_notification_mass_send where tenant_id = :tenantId and template_id in :templateIds"
        def rows = nativeSqlService.executeUpdate(sql, [tenantId: tenantId, templateIds: templateIds])
        log.info("${rows} mass sends deleted")
    }

    AppNotificationMassSend getFromCache(tenantId, massSendId) {
        def massSend = massSendCache.get(massSendCacheKey(tenantId, massSendId))
        massSend instanceof AppNotificationMassSend ? massSend : null
    }

    def loadMassSend(String key) {
        def items = key.tokenize('@')
        getByMassSendId(items[0], items[1]) ?: [:]
    }

    static massSendCacheKey(tenantId, massSendId) {
        "${tenantId}@${massSendId}".toString()
    }
}
