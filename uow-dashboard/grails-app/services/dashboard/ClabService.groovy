package dashboard

import com.convertlab.rest.HttpClient
import com.google.common.cache.CacheBuilder
import com.google.common.cache.CacheLoader
import com.google.common.cache.LoadingCache

import java.util.concurrent.TimeUnit

/**
 * Created by cc on 2020/5/28.
 */
class ClabService {

    LoadingCache<String, String> tokenCache = CacheBuilder.newBuilder().maximumSize(500).expireAfterWrite(10, TimeUnit.MINUTES).build(
            new CacheLoader<String, String>() {
                @Override
                String load(String key) throws Exception {
                    loadToken(key)
                }
            }
    )

    def dashboardQueryService

    def getPushId(String customerId) {
        try {
            def token = getTokenFromCache(channel.tenantId, channel.channelId)
            if (!token) return
            def url = channel?.parsedPluginMeta?.clabapp?.url
            def resp = HttpClient.getForObject("$url/v1/customers/$customerId?access_token=$token")
            log.info("get customers ${customerId} resp: ${resp}")

            return resp?.attr?.attr14
        } catch (Exception e) {
            log.info("upload reports failed", e)
        }
        return null
    }



    /**
     * 查询客户属性
     * @param channel
     * @param customerId
     * @param attr
     * @param isExtAttr
     * @return
     */
    def getCustomerAttr(DashboardQuery channel, customerId, attr, boolean ... isExtAttr) {
        try {
            def token = getTokenFromCache(channel.tenantId, channel.channelId)
            if (!token) return
            def url = channel?.parsedPluginMeta?.clabapp?.url
            def resp = HttpClient.getForObject("${url}/v1/customers/${customerId}?access_token=${token}")
            return isExtAttr ? resp?.attr?.get(attr) : resp?.get(attr)
        } catch (Exception e) {
            log.error("getCustomerAttr failed ${customerId} ${attr} ${isExtAttr}", e)
        }
    }

    def getTokenFromCache(tenantId, channelId) {
        tokenCache.get(tokenCacheKey(tenantId, channelId))
    }

    private loadToken(String key) {
        def items = key.tokenize('@')
        getToken(dashboardQueryService.getFromCache(items[0], items[1]))
    }

    private getToken(DashboardQuery channel) {
        def url = channel?.parsedPluginMeta?.clabapp?.url
        def appId = channel?.parsedPluginMeta?.clabapp?.appId
        def secret = channel?.parsedPluginMeta?.clabapp?.secret
        if (!url || !appId || !secret) return
        try {
            def resp = HttpClient.getForObject("${url}/security/accesstoken?grant_type=client_credentials&appid=${appId}&secret=${secret}")
            log.info("get clab api token resp: ${resp}")
            return resp?.access_token ?: ""
        } catch (Exception e) {
            log.error("error occurred while get clab api token", e)
        }
        return ""
    }

    static tokenCacheKey(tenantId, channelId) {
        "${tenantId}@${channelId}".toString()
    }
}
