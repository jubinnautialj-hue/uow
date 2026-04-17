package common

import app.M2CouponPluginToken
import redis.clients.jedis.Jedis

class AccessTokenCacheService {

    final static String prefix = "dmhub::accessToken::m2CouponPlugin::"
    final static String lock = "::lock"
    final static int expire = 6000 //second

    def redisService
    def oauthService

    def get(tenantId) {
        def value
        redisService.withRedis { Jedis jedis ->
            value = jedis.get("$prefix$tenantId")
        }
        log.info("redisGetToken:${value}")
        if (!value) {
            log.warn("canNotFetch dmhub access token from cache by tenantId: $tenantId")
            value = refreshIfNecessary(tenantId)
        }
        log.info("refreshGetToken:${value}")
        return value
    }

    def set(tenantId, token) {
        log.info("setToken:${token}")
        def tokenKey = "$prefix$tenantId"
        redisService.withRedis { Jedis jedis ->
            jedis.setex(tokenKey, expire, token)
        }
    }

    def refreshIfNecessary(tenantId) {
        def lockKey = "$prefix$tenantId$lock"
        def tokenKey = "$prefix$tenantId"
        def token
        redisService.withRedis { Jedis jedis ->
            def time = System.currentTimeMillis().toString()
            def lockFlag = jedis.setnx(lockKey, time)
            log.info("lockFlag:${lockFlag}")
            if (lockFlag) {
                jedis.expire(lockKey, 10)
                token = oauthService.getAccessToken(tenantId)
                log.info("oauthServiceToken:${token}")
                if (token) {
                    jedis.setex(tokenKey, expire, token)
                }
                if (time == jedis.get(lockKey)) {
                    jedis.del(lockKey)
                }
            }
        }
        token
    }


    def refreshAll() {
        M2CouponPluginToken.list().each {
            refreshIfNecessary(it.tenantId)
        }
    }
}
