package dashboard

import com.google.common.cache.CacheBuilder
import com.google.common.cache.CacheLoader
import com.google.common.cache.LoadingCache
import grails.converters.JSON
import groovy.json.JsonSlurper
import redis.clients.jedis.Jedis

import java.util.concurrent.TimeUnit

/**
 * Created by cc on 2020/5/27.
 */
class DashboardQueryService {
    def genericQueryRestService

    def redisService

    def tenantHelper

    LoadingCache<String, Object> dashboardCache = CacheBuilder.newBuilder().maximumSize(500).expireAfterWrite(10, TimeUnit.MINUTES).build(
            new CacheLoader<String, Object>() {
                @Override
                Object load(String key) throws Exception {
                    loadChannel(key)
                }
            }
    )

    def query(DashboardQuery query) {
        def resp
        log.info("query ${query.type} isCached(${query.isCached}) param: ${query.queryMeta}")

        if (query.isCached) {
            def redisResp
            def key = this.queryCacheKey(query.tenantId, query.type)
            redisService.withRedis { Jedis jedis ->
                redisResp = jedis.get(key)
                log.info("query ${query.type} isCached(${query.isCached}), redis get ($key) resp: $redisResp")
            }

            if (redisResp) {
                resp = new JsonSlurper().parseText(redisResp) as Map
            } else {
                def impalaResp = genericQueryRestService.post(query.queryUrl, query.queryMeta)
                log.info("query ${query.type} isCached(${query.isCached}), impala resp: ${impalaResp}")

                redisService.withRedis { Jedis jedis ->
                    def result = jedis.setex(key, query.expired as Integer, (impalaResp as JSON).toString())
                    log.info("query ${query.type} isCached(${query.isCached}), redis psetex ($key) resp: $result")
                }
                resp = impalaResp
            }
        } else {
            def impalaResp = genericQueryRestService.post(query.queryUrl, query.queryMeta)
            log.info("query ${query.type} isCached(${query.isCached}), impala resp: ${impalaResp}")
            resp = impalaResp
        }

        log.info("query ${query.type} isCached(${query.isCached}) resp: ${resp}")
        return resp
    }

    def getByDashboardId(tenantId, dashboardId) {
        DashboardQuery dashboard = null
        if (!tenantId || !dashboardId) return dashboard
        tenantHelper.doWithTenantId(tenantId as Integer) {
            try {
                dashboard = DashboardQuery.findById(dashboardId as Long)
                if (dashboard && dashboard.paramMeta && !dashboard.parsedParamMeta) {
                    dashboard.parsedParamMeta = new JsonSlurper().parseText(dashboard.paramMeta) as Map
                }
                if (dashboard && dashboard.queryMeta && !dashboard.parsedQueryMeta) {
                    dashboard.parsedQueryMeta = new JsonSlurper().parseText(dashboard.queryMeta) as Map
                }
            } catch (Exception e) {
                log.error("failed to get dashboard, tenantId: ${tenantId}, dashboardId: ${dashboardId}", e)
            }
        }
        return dashboard
    }

    DashboardQuery getFromCache(tenantId, dashboardId) {
        def dashboard = dashboardCache.get(dashboardCacheKey(tenantId, dashboardId))
        dashboard instanceof DashboardQuery ? dashboard : null
    }

    void invalidateCache(tenantId, dashboardId) {
        dashboardCache.invalidate(dashboardCacheKey(tenantId, dashboardId))
    }

    void invalidateAllCache(tenantId, dashboardIds) {
        dashboardCache.invalidateAll(dashboardIds.collect { dashboardCacheKey(tenantId, it) })
    }

    def loadChannel(String key) {
        def items = key.tokenize('@')
        getByDashboardId(items[0], items[1]) ?: [:]
    }

    static queryCacheKey(tenantId, type) {
        "${tenantId}@${type}".toString()
    }

    static dashboardCacheKey(tenantId, dashboardId) {
        "${tenantId}@${dashboardId}".toString()
    }
}
