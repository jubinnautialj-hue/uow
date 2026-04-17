package dashboard

import com.google.common.cache.CacheBuilder
import com.google.common.cache.CacheLoader
import com.google.common.cache.LoadingCache

import java.util.concurrent.TimeUnit

/**
 * Created by cc on 2020/5/27.
 */
class MyCacheService {

    LoadingCache<String, Object> testCache = CacheBuilder.newBuilder().maximumSize(500).expireAfterWrite(10, TimeUnit.MINUTES).build(
            new CacheLoader<String, Object>() {
                @Override
                Object load(String key) throws Exception {
                    loadChannel(key)
                }
            }
    )


    def getFromCache(tenantId, channelId) {
        def channel = testCache.get(getCacheKey(tenantId, channelId))
    }

    void invalidateCache(tenantId, channelId) {
        testCache.invalidate(getCacheKey(tenantId, channelId))
    }

    void invalidateAllCache(tenantId, channelIds) {
        testCache.invalidateAll(channelIds.collect { getCacheKey(tenantId, it) })
    }

    def loadChannel(String key) {
        "qaz"
    }

    static getCacheKey(tenantId, channelId) {
        "${tenantId}@${channelId}".toString()
    }
}
