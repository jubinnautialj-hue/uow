package app

import com.google.common.cache.CacheBuilder
import com.google.common.cache.CacheLoader
import com.google.common.cache.LoadingCache
import groovy.json.JsonSlurper

import java.util.concurrent.TimeUnit

/**
 * Created by cc on 2020/5/27.
 */
class TaskService {

    LoadingCache<String, Object> taskCache = CacheBuilder.newBuilder().maximumSize(500).expireAfterWrite(10, TimeUnit.MINUTES).build(
            new CacheLoader<String, Object>() {
                @Override
                Object load(String key) throws Exception {
//                    loadTask(key)
                }
            }
    )

    def tenantHelper

    def getByTaskId(tenantId, taskId) {
        AppNotificationTask task = null
        if (!tenantId || !taskId) return task
        tenantHelper.doWithTenantId(tenantId as Integer) {
            try {
                task = AppNotificationTask.findByTaskId(taskId as Long)
            } catch (Exception e) {
                log.error("failed to get task, tenantId: ${tenantId}, taskId: ${taskId}", e)
            }
        }
        return task
    }

    def getByTemplateIdAndBatchId(tenantId, templateId, batchId) {
        log.info("getByTemplateIdAndBatchId, tenantId: ${tenantId}, templateId: ${templateId}, batchId: ${batchId}")
        AppNotificationTask task = null
        tenantHelper.doWithTenantId(tenantId as Integer) {
            try {
                task = AppNotificationTask.findByTenantIdAndTemplateIdAndBatchId(tenantId as Integer, templateId as Long, batchId as
                        Integer)
            } catch (Exception e) {
                log.error("failed to get task, tenantId: ${tenantId}, templateId: ${templateId}, batchId: ${batchId}", e)
            }
        }
        return task
    }

    AppNotificationTask getFromCache(tenantId, taskId) {
        def task = taskCache.get(taskCacheKey(tenantId, taskId))
        task instanceof AppNotificationTask ? task : null
    }

    void invalidateCache(tenantId, taskId) {
        taskCache.invalidate(taskCacheKey(tenantId, taskId))
    }

    void invalidateAllCache(tenantId, taskIds) {
        taskCache.invalidateAll(taskIds.collect { taskCacheKey(tenantId, it) })
    }

    def loadTask(String key) {
        def items = key.tokenize('@')
        getByTaskId(items[0], items[1]) ?: [:]
    }

    static taskCacheKey(tenantId, taskId) {
        "${tenantId}@${taskId}".toString()
    }
}
