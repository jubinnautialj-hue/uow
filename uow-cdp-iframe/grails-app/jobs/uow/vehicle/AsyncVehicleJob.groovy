package uow.vehicle

import common.DbStatus
import grails.converters.JSON
import grails.gorm.transactions.Transactional
import iframe.SyncCustomerTask
import org.joda.time.DateTime
import org.springframework.beans.factory.annotation.Value
import redis.clients.jedis.Jedis

class AsyncVehicleJob {

    static triggers = {
        cron name: "AsyncVehicleJob", cronExpression: "0 0/1 * * * ?"
    }

    static task_fetching_key = "iframe:async:vehicleV2"

    @Value('${kafkaServer.asyncVehicle.topic}')
    String topic

    @Value('${uow.tenantId}')
    Integer tenantId

    @Value('${rootDirectory.asyncCM}')
    String csvFileCMPath

    def redisService
    def tenantHelper
    def kafkaProducerService
    def listSyncService

    def execute() {
        try {
            def fetching = false
            redisService.withRedis { Jedis jedis ->
                fetching = jedis.setnx(task_fetching_key, '1') == 0
                if (!fetching) {
                    jedis.expire(task_fetching_key, 7200)
                }
            }
            if (fetching) {
                log.info("[AsyncVehicleJob] task fetching, skip!")
                return
            }
            fetchExtractTask()
        } catch (Exception e) {
            log.info("[AsyncVehicleJob] failed", e)
        } finally {
            redisService.withRedis { Jedis jedis ->
                jedis.del(task_fetching_key)
            }
        }
    }

    @Transactional
    def fetchExtractTask() {
        List<SyncCustomerTask> tasks
        tenantHelper.doWithoutTenant {
            tasks = SyncCustomerTask.findAllByTypeAndStatusAndTenantId(2, DbStatus.DOWNLOADED_COMPLETE.toString(), tenantId)
            if (tasks) {
                log.info("[AsyncVehicleJob] fetching downloaded tasks resq: ${tasks as JSON}")
            }
        }

        tasks.each { task ->
            int per = 1000, collate = 100, idx = 0, count = 0
            def type
            def data = []
            def pathname = csvFileCMPath + File.separator + new DateTime().toString("yyyy-MM-dd") + File.separator + task.segmentId;
            new File(task.getPath()).eachLine { line ->
                if (line == "VIN" || line == "CID,VIN") {
                    type = line
                    return
                }

                count++

                if (line) {
                    if (type == "CID,VIN") {
                        line = line.split(",")[1]
                    }

                    if (line.trim().length() > 0) {
                        data << line
                        if (count % per == 0) {
                            idx++
                            data.collate(collate).each { it ->
                                def msg = ["segmentId": task.segmentId, "listId": task.listId, "type": task.type, "idx": idx, "row": it.size, "data": it, "pathname": pathname]
                                log.info("[AsyncVehicleJob] task [${task.segmentId}:${task.listId}], msg: ${msg as JSON}")
                                kafkaProducerService.send(topic, UUID.randomUUID(), msg)
                            }

                            task.setStatus(DbStatus.SENDING.toString())
                            task.setSegmentIdx(idx)
                            task.setSegmentRow(task.segmentRow + data.size)
                            task.setSourcePath(pathname)
                            task.save(flush: true)
                            log.info("[AsyncVehicleJob] task[${task.segmentId}:${task.listId}]: ${task as JSON}")
                            data.clear()
                        }
                    }
                }
            }
            if (data) {
                idx++
                data.collate(collate).each { it ->
                    def msg = ["segmentId": task.getSegmentId(), "listId": task.getListId(), "type": task.type, "idx": idx, "row": it.size, "data": it, "pathname": pathname]
                    log.info("[AsyncVehicleJob] task [${task.segmentId}:${task.listId}], msg: ${msg as JSON}")
                    kafkaProducerService.send(topic, UUID.randomUUID(), msg)
                }
                task.setStatus(DbStatus.SENDING.toString())
                task.setSegmentIdx(idx)
                task.setSegmentRow(task.segmentRow + data.size)
                task.setSourcePath(pathname)
                task.save(flush: true)
                log.info("[AsyncVehicleJob] task [${task.segmentId}:${task.listId}]: ${task as JSON}")
                data.clear()
            }

            task.setStatus(DbStatus.SENDING_COMPLETE.toString())
            task.save(flush: true)
            log.info("[AsyncVehicleJob] task [${task.segmentId}:${task.listId}]: ${task as JSON}")
        }
    }
}
