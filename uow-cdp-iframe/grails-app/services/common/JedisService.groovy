package common

import org.joda.time.DateTime
import redis.clients.jedis.Jedis

class JedisService {

    def redisService


    def redisIncrByKey(key, ... integer) {
        if (!key) {
            return
        }
        if (integer) {
            redisService.withRedis { Jedis jedis ->
                jedis.incrBy(key, integer)
                jedis.expire(key, 2 * 3600)
            }
        } else {
            redisService.withRedis { Jedis jedis ->
                jedis.incr(key)
                jedis.expire(key, 2 * 3600)
            }
        }
    }

    def redisSetKeyAsNow(key, seconds) {
        if (!key || !seconds) {
            return
        }
        redisService.withRedis { Jedis jedis ->
            jedis.set(key, TimeUtils.format(8, "yyyy-MM-dd HH:mm:ss"), "NX", "EX", seconds)
        }
    }

}
