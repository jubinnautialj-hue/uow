package uow.customer

import common.DbStatus
import grails.converters.JSON
import grails.gorm.transactions.Transactional
import iframe.SyncCustomerTask
import org.joda.time.DateTime
import org.springframework.beans.factory.annotation.Value
import redis.clients.jedis.Jedis

import java.security.MessageDigest

class AsyncCustomerCsvFileJob {

    static triggers = {
        cron name: "AsyncCustomerCsvFileJob", cronExpression: "0 * * * * ?"
    }

    static task_fetching_key = "iframe:async:csvCustFileV2"

    @Value('${uow.targetCustDestPath}')
    String destCustPath

    @Value('${kafkaServer.uowAsyncCallBackCustomer.topic}')
    String callBackCustTopic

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
                log.info("[AsyncCustomerCsvFileJob] task fetching, skip!")
                return
            }
            //同步客户数据到hdfs进行spark操作,以及发送消息到kafka
            fetchExtractTaskCM();
        } catch (Exception e) {
            log.info("[AsyncCustomerCsvFileJob] failed", e)
        } finally {
            redisService.withRedis { Jedis jedis ->
                jedis.del(task_fetching_key)
            }
        }
    }

    @Transactional
    def fetchExtractTaskCM() {
        List<SyncCustomerTask> tasks
        tenantHelper.doWithoutTenant {
            tasks = SyncCustomerTask.findAllByTypeAndStatusAndTenantId(1, DbStatus.LIST_TO_DATA.toString(), curTenantId)
            if (tasks) {
                log.info("[AsyncCustomerCsvFileJob] fetching downloaded tasks resq: ${tasks as JSON}")
            }
        }

        String fileName = "goods_uuid_mapping.csv"
        tasks.each { task ->
            try {
                def sourceCustPath = task.getSourcePath() + File.separator + fileName;
                def file = new File(sourceCustPath)
                def md5 = MessageDigest.getInstance("MD5").digest(file.readBytes()).encodeHex().toString().toLowerCase()
                boolean checkTask = syncCustomerTaskService.checkTaskByRemark(task.segmentId, task.listId, md5, DbStatus.LIST_TO_DATA)
                if (!checkTask) {
                    log.info("checkTaskByRemark remark")
                    return
                }
                def destPathCM = destCustPath + File.separator + "tenant_id=" + curTenantId + File.separator + "list_id=" + task.listId;
                if (!sourceCustPath.isEmpty()) {
                    task.setStatus(DbStatus.DATA_TO_SPARK.toString());
                    task.save(flush: true);
                    //同步文件到hdfs
                    hdfsService.synCsvFile(sourceCustPath, destPathCM);
                    task.setStatus(DbStatus.DATA_SPARK_COMPLETE.toString());
                    task.save(flush: true);
                    //发送消息
                    def msg = ["jobName"  : "spark-job-list-operation-bmw", "jarName": "spark-jobs",
                               "data"     : ["callbackTopic": callBackCustTopic, "tenantId": curTenantId.toString(), "listId": task.listId, "taskId": task.id, "type": "start"],
                               "requestId": UUID.randomUUID().toString().replace("-", ""), "replica": 1];
                    log.info("[AsyncCustomerCsvFileJob] task [${task.segmentId}:${task.listId}], msg: ${msg as JSON}");
                    kafkaProducerService.send("submit_spark_job", UUID.randomUUID(), msg);
                }
            } catch (Exception e) {
                log.error("[AsyncCustomerCsvFileJob] error: ${e.message}", e)
            }
        }
    }


}
