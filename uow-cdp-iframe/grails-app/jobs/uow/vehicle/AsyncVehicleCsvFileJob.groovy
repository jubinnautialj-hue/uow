package uow.vehicle

import common.DbStatus
import grails.converters.JSON
import grails.gorm.transactions.Transactional
import iframe.SyncCustomerTask
import org.joda.time.DateTime
import org.springframework.beans.factory.annotation.Value
import redis.clients.jedis.Jedis

import java.security.MessageDigest

class AsyncVehicleCsvFileJob {

    static triggers = {
        cron name: "AsyncVehicleCsvFileJob", cronExpression: "0 * * * * ?"
    }

    static task_fetching_key = "iframe:async:csvFileV2"

    @Value('${uow.targetVehicleDestPath}')
    String destPath

    @Value('${kafkaServer.uowAsyncGoods.topic}')
    String callBackTopic

    @Value('${uow.customerId}')
    String customerId

    @Value('${uow.tenantId}')
    Integer curTenantId

    def redisService
    def tenantHelper
    def hdfsService
    def kafkaProducerService
    def syncCustomerTaskService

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
                log.info("[AsyncVehicleCsvFileJob] task fetching, skip!")
                return
            }
            //同步车辆数据到hdfs进行spark操作,以及发送消息到kafka
            fetchExtractTask();
        } catch (Exception e) {
            log.info("[AsyncVehicleCsvFileJob] failed", e)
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
            tasks = SyncCustomerTask.findAllByTypeAndStatusAndTenantId(2, DbStatus.VIN_TO_GOODS.toString(), curTenantId)
            if (tasks) {
                log.info("[AsyncVehicleCsvFileJob] fetching downloaded tasks resq: ${tasks as JSON}")
            }
        }

        String fileName = "goods_uuid_mapping.csv"
        tasks.each { task ->
            try {
                def sourcePath = task.getSourcePath() + File.separator + fileName
                def file = new File(sourcePath)
                def md5 = MessageDigest.getInstance("MD5").digest(file.readBytes()).encodeHex().toString().toLowerCase()
                boolean checkTask = syncCustomerTaskService.checkTaskByRemark(task.segmentId, task.listId, md5, DbStatus.VIN_TO_GOODS)
                if (!checkTask) {
                    log.info("checkTaskByRemark remark")
                    return
                }
                def destPathVehicle = destPath + File.separator + "tenant_id=" + curTenantId + File.separator + "list_id=" + task.listId;
                if (!sourcePath.isEmpty()) {
                    task.setStatus(DbStatus.GOODS_TO_SPARK.toString());
                    task.save(flush: true);
                    hdfsService.synCsvFile(sourcePath, destPathVehicle);
                    task.setStatus(DbStatus.GOODS_SPARK_COMPLETE.toString());
                    task.save(flush: true);
                    //发送消息
                    def msg = ["jobName"  : "spark-job-goods-operation-bmw", "jarName": "spark-jobs",
                               "data"     : ["callbackTopic": callBackTopic, "tenantId": curTenantId.toString(), "listId": task.listId,
                                             "customerId"   : customerId, "customerRole": "管理员", "taskId": task.id, "type": "start"],
                               "requestId": UUID.randomUUID().toString().replace("-", ""), "replica": 1];
                    log.info("[AsyncVehicleCsvFileJob] task [${task.segmentId}:${task.listId}], msg: ${msg as JSON}");
                    kafkaProducerService.send("submit_spark_job", UUID.randomUUID(), msg);
                }
            } catch (Exception e) {
                log.error("[AsyncVehicleCsvFileJob] error: ${e.message}", e)
            }
        }
    }
}
