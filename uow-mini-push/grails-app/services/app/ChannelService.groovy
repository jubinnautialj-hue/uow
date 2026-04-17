package app
import com.fasterxml.jackson.databind.ObjectMapper
import com.google.common.cache.CacheBuilder
import com.google.common.cache.CacheLoader
import com.google.common.cache.LoadingCache
import groovy.json.JsonSlurper

import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit

/**
 * Created by cc on 2020/5/27.
 */
class ChannelService {

    LoadingCache<String, Object> channelCache = CacheBuilder.newBuilder().maximumSize(500).expireAfterWrite(10, TimeUnit.MINUTES).build(
            new CacheLoader<String, Object>() {
                @Override
                Object load(String key) throws Exception {
                    loadChannel(key)
                }
            }
    )

    def tenantHelper

    def getByChannelId(tenantId, channelId) {
        AppNotificationChannel channel = null
        if (!tenantId || !channelId) return channel
        tenantHelper.doWithTenantId(tenantId as Integer) {
            try {
                channel = AppNotificationChannel.findByChannelId(channelId as Long)
                if (channel && channel.pluginMeta && !channel.parsedPluginMeta) {
                    if(channel.pluginMeta.contains("null")){
                        channel.pluginMeta = channel.pluginMeta.replaceAll("null","\"\"");
                    }
                    channel.parsedPluginMeta = new ObjectMapper().readValue(channel.pluginMeta,Map.class)
                }
            } catch (Exception e) {
                log.error("failed to get channel, tenantId: ${tenantId}, channelId: ${channelId}", e)
            }
        }
        return channel
    }

    AppNotificationChannel getFromCache(tenantId, channelId) {
        log.info("getFromCache channel before: ${tenantId} ,channelId ${channelId}");
        def channel = channelCache.get(channelCacheKey(tenantId, channelId))
        log.info("getFromCache channel : ${channel},tenantId:${tenantId},channelId:${channelId}")
        channel instanceof AppNotificationChannel ? channel : null
    }

    void invalidateCache(tenantId, channelId) {
        channelCache.invalidate(channelCacheKey(tenantId, channelId))
    }

    void invalidateAllCache(tenantId, channelIds) {
        channelCache.invalidateAll(channelIds.collect { channelCacheKey(tenantId, it) })
    }

    def loadChannel(String key) {
        def items = key.tokenize('@')
        getByChannelId(items[0], items[1]) ?: [:]
    }

    static channelCacheKey(tenantId, channelId) {
        "${tenantId}@${channelId}".toString()
    }
}
