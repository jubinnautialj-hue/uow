package app

import com.google.common.cache.CacheBuilder
import com.google.common.cache.CacheLoader
import com.google.common.cache.LoadingCache
import groovy.json.JsonSlurper

import java.util.concurrent.TimeUnit

/**
 * Created by cc on 2020/5/27.
 */
class TemplateService {

    LoadingCache<String, Object> templateCache = CacheBuilder.newBuilder().maximumSize(500).expireAfterWrite(10, TimeUnit.MINUTES).build(
            new CacheLoader<String, Object>() {
                @Override
                Object load(String key) throws Exception {
                    loadTemplate(key)
                }
            }
    )

    def tenantHelper
    def nativeSqlService

    def getByTemplateId(tenantId, templateId) {
        AppNotificationTemplate template = null
        if (!tenantId || !templateId) return template
        tenantHelper.doWithTenantId(tenantId as Integer) {
            try {
                template = AppNotificationTemplate.findByTemplateId(templateId as Long)
                if (template && template.pluginInfo && !template.parsedPluginInfo) {
                    template.parsedPluginInfo = new JsonSlurper().parseText(template.pluginInfo) as Map
                }
                if (template && template.extras && !template.parsedExtras) {
                    template.parsedExtras = new JsonSlurper().parseText(template.extras) as Map
                }
            } catch (Exception e) {
                log.error("failed to get template, tenantId: ${tenantId}, templateId: ${templateId}", e)
            }
        }
        return template
    }

    def deleteAllByChannelIds(tenantId, channelIds) {
        log.info("delete all templates with tenantId: ${tenantId}, channelIds: ${channelIds}")
        def sql = "delete from app_notification_template where tenant_id = :tenantId and channel_id in :channelIds"
        def rows = nativeSqlService.executeUpdate(sql, [tenantId: tenantId, channelIds: channelIds])
        log.info("${rows} templates deleted")
    }

    AppNotificationTemplate getFromCache(tenantId, templateId) {
        def template = templateCache.get(templateCacheKey(tenantId, templateId))
        template instanceof AppNotificationTemplate ? template : null
    }

    def invalidateCache(tenantId, templateId) {
        templateCache.invalidate(templateCacheKey(tenantId, templateId))
    }

    def invalidateAllCache(tenantId, templateIds) {
        templateCache.invalidateAll(templateIds.collect { templateCacheKey(tenantId, it) })
    }

    def loadTemplate(String key) {
        def items = key.tokenize('@')
        getByTemplateId(items[0], items[1]) ?: [:]
    }

    static templateCacheKey(tenantId, templateId) {
        "${tenantId}@${templateId}".toString()
    }
}
