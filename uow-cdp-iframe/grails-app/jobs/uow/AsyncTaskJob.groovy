package uow

import common.DbStatus
import grails.converters.JSON
import grails.gorm.transactions.Transactional
import iframe.SyncCustomerTask
import org.joda.time.DateTime
import org.springframework.beans.factory.annotation.Value
import redis.clients.jedis.Jedis

/**
 * Created by look on 2021/4/15.
 */
class AsyncTaskJob {

    static triggers = {
        cron name: "AsyncTaskJob", cronExpression: "0 0/1 * * * ?"
    }

    static task_statistics_key = "iframe:async:taskV2"

    @Value('${rootDirectory.asyncSegment}')
    String asyncSegmentPath
    @Value('${kafkaServer.asyncFile.topic}')
    String topic

    @Value('${uow.tenantId}')
    Integer tenantId

    def redisService

    def tenantHelper

    def kafkaProducerService

    def execute() {
        try {
            def fetching = false
            redisService.withRedis { Jedis jedis ->
                fetching = jedis.setnx(task_statistics_key, '1') == 0
                if (!fetching) {
                    jedis.expire(task_statistics_key, 7200)
                }
            }
            if (fetching) {
                log.info("[AsyncTaskJob] fetching, skip!")
                return
            }
            fetchSegmentTask()
        } catch (Exception e) {
            log.info("[AsyncTaskJob] failed", e)
        } finally {
            redisService.withRedis { Jedis jedis ->
                jedis.del(task_statistics_key)
            }
        }
    }

    @Transactional
    def fetchSegmentTask() {
        def tasks

        tenantHelper.doWithoutTenant {
            tasks = SyncCustomerTask.findAllByStatusAndTenantId(DbStatus.INIT.toString(), tenantId)
            if (tasks) {
                log.info("[AsyncTaskJob] fetching task resq: ${tasks as JSON}")
            }
        }

        tasks.each { task ->
            def pathname = asyncSegmentPath + "/" + new DateTime().toString("yyyy-MM-dd")
            File file = new File(pathname);
            if (!file.exists()) {
                file.mkdirs()
            }
            def filename = pathname + "/" + task.segmentId
            log.info("[AsyncTaskJob] download file:${task.listId}-${task.segmentId} ${filename}")
            def map = [segmentId: task.segmentId, path: filename, listId: task.listId]
            kafkaProducerService.send(topic, task.segmentId, map)

            task.setPath(filename)
            task.setStatus(DbStatus.DOWNLOADED.toString())
            task.save(flush: true)

            log.info("[AsyncTaskJob] task:${task}")
        }
    }
}
