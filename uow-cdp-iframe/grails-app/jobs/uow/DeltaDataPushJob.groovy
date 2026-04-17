package uow

import common.TimeUtils
import constants.RedisKeys
import grails.plugin.json.builder.JsonOutput
import org.joda.time.DateTime
import org.springframework.beans.factory.annotation.Value
import redis.clients.jedis.Jedis

class DeltaDataPushJob {

    @Value('${uow.accessId}')
    String accessId

    def cdpKafkaProducerService

    def redisService

    static delta_date_push_key = "uow:iframe:delta:data:push"

    static triggers = {
        cron name: "DeltaDataPushJob", cronExpression: "0 0/5 * * * ?"
    }

    def execute() {
        try {
            def fetching = false
            redisService.withRedis { Jedis jedis ->
                fetching = jedis.setnx(delta_date_push_key, '1') == 0
                if (!fetching) {
                    jedis.expire(delta_date_push_key, 7200)
                }
            }
            if (fetching) {
                log.info("[DeltaDataPushJob] fetching, skip!")
                return
            }
            deltaDataPush()
        } catch (Exception e) {
            log.info("[DeltaDataPushJob] failed", e)
        } finally {
            redisService.withRedis { Jedis jedis ->
                jedis.del(delta_date_push_key)
            }
        }
    }

    def deltaDataPush() {
        redisService.withRedis { Jedis jedis ->
            if (jedis.get(RedisKeys.IdIncrementalConsumptionTime) && DateTime.now().plusHours(8).plusMinutes(-5).toString("yyyy-MM-dd HH:mm:ss").compareTo(jedis.get(RedisKeys.IdIncrementalConsumptionTime)) > 0) {
                def idMap = [accessId: accessId, channel: "uow", msgId: UUID.randomUUID(), msgDate: TimeUtils.format(8, "yyyy-MM-dd"), msgType: "uow-kafka-increment-id",
                             payload : [receivedNum: Integer.valueOf(jedis.get(RedisKeys.IdIncrementalReceived)), acceptNum: Integer.valueOf(jedis.get(RedisKeys.IdIncrementalAccept)), startTimeOfConsumption: jedis.get(RedisKeys.IdIncrementalReceiptTime), endTimeOfConsumption: jedis.get(RedisKeys.IdIncrementalConsumptionTime)]]
                def idStr = JsonOutput.toJson(idMap)
                cdpKafkaProducerService.send(UUID.randomUUID(), idStr)
                jedis.del(RedisKeys.IdIncrementalReceiptTime)
                jedis.del(RedisKeys.IdIncrementalReceived)
                jedis.del(RedisKeys.IdIncrementalAccept)
                jedis.del(RedisKeys.IdIncrementalConsumptionTime)
            }
            if (jedis.get(RedisKeys.AttrIncrementalConsumptionTime) && DateTime.now().plusHours(8).plusMinutes(-5).toString("yyyy-MM-dd HH:mm:ss").compareTo(jedis.get(RedisKeys.AttrIncrementalConsumptionTime)) > 0) {
                def attrMap = [accessId: accessId, channel: "uow", msgId: UUID.randomUUID(), msgDate: TimeUtils.format(8, "yyyy-MM-dd"), msgType: "uow-kafka-increment-customer",
                               payload : [receivedNum: Integer.valueOf(jedis.get(RedisKeys.AttrIncrementalReceived)), acceptNum: Integer.valueOf(jedis.get(RedisKeys.AttrIncrementalAccept)), startTimeOfConsumption: jedis.get(RedisKeys.AttrIncrementalReceiptTime), endTimeOfConsumption: jedis.get(RedisKeys.AttrIncrementalConsumptionTime)]]
                def attrStr = JsonOutput.toJson(attrMap)
                cdpKafkaProducerService.send(UUID.randomUUID(), attrStr)
                jedis.del(RedisKeys.AttrIncrementalReceiptTime)
                jedis.del(RedisKeys.AttrIncrementalReceived)
                jedis.del(RedisKeys.AttrIncrementalAccept)
                jedis.del(RedisKeys.AttrIncrementalConsumptionTime)
            }
        }
    }
}
