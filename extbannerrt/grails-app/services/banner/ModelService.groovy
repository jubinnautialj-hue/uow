package banner

import com.google.common.cache.Cache
import com.google.common.cache.CacheBuilder
import grails.gorm.transactions.ReadOnly

import java.util.concurrent.TimeUnit

class ModelService {

    Cache<String, Optional<Model>> modelCache = CacheBuilder.newBuilder()
            .maximumSize(10000)
            .expireAfterWrite(1, TimeUnit.HOURS)
            .build()

    def findByBannerKeyFromCache(bannerKey) {
        def modelWrapper = modelCache.getIfPresent(bannerKey as String)

        if (!modelWrapper) {
            modelWrapper = Optional.ofNullable(findByBannerKey(bannerKey))
            modelCache.put(bannerKey, modelWrapper)
        }

        modelWrapper.isPresent() ? modelWrapper.get() : null
    }

    @ReadOnly
    def findByBannerKey(bannerKey) {
        Model.findByBannerKey(bannerKey)
    }

    def invalidateCache(bannerKey) {
        modelCache.invalidate(bannerKey)
    }

}
