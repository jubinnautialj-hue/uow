package consumer.uow

import com.convertlab.kafka.KafkaConsumerManager
import com.convertlab.redis.LettuceRedisClient
import common.DbStatus
import grails.converters.JSON
import grails.gorm.transactions.Transactional
import iframe.SyncCustomerTask
import org.springframework.beans.factory.annotation.Value
import redis.clients.jedis.Jedis

class UowAsyncTaskService extends KafkaConsumerManager {

    @Value('${kafkaServer.bootstrap.servers}')
    String bootstrapServers

    @Value('${kafkaServer.asyncTask.topic}')
    String topic
    @Value('${kafkaServer.asyncTask.groupId}')
    String groupId

    @Value('${kafkaServer.asyncTask.numConsumers}')
    Integer numConsumers

    @Value('${uow.tenantId}')
    Integer tenantId

    LettuceRedisClient idempotentRedis

    def redisService

    @Override
    void processKafkaMessage(String key, Map message) {
        def task_fetching_key = "iframe:task:${message.segmentId}"
        try {
            def fetching = false
            redisService.withRedis { Jedis jedis ->
                fetching = jedis.setnx(task_fetching_key, '1') == 0
                if (!fetching) {
                    jedis.expire(task_fetching_key, 60)
                }
            }
            if (fetching) {
                log.info("[UowAsyncTaskConsumer] task fetching, skip!")
                return
            }
            asyncTask(message)
        } catch (Exception e) {
            log.error("[UowAsyncTaskConsumer] failed", e)
        } finally {
            redisService.withRedis { Jedis jedis ->
                jedis.del(task_fetching_key)
            }
        }
    }

    @Transactional
    def asyncTask(message) {
        try {
            log.info("[UowAsyncTaskConsumer] task [${message.segmentId}:${message.listId}], msg: ${message as JSON}")
            def task = SyncCustomerTask.findBySegmentIdAndTenantId(message.segmentId, tenantId)
            if (task) {
                def uowIdx = message.idx
                if (uowIdx >= task.getSegmentIdx()) {
                    if (task.type == 1) {
                        task.setStatus(DbStatus.LIST_TO_DATA.toString())
                    } else if (task.type == 2) {
                        task.setStatus(DbStatus.VIN_TO_GOODS.toString())
                    }
                }
                task.setUowIdx(uowIdx)
                task.setUowCount(task.uowCount + message.row)
                task.save(flush: true)
            }
        } catch (Exception e) {
            log.error("[UowAsyncTaskConsumer] task [${message.segmentId}:${message.listId}], exception:${e.message}")
        }
    }

}
