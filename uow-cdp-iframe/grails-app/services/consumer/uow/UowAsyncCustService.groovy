package consumer.uow

import com.convertlab.kafka.KafkaConsumerManager
import com.convertlab.redis.LettuceRedisClient
import common.DbStatus
import grails.converters.JSON
import grails.gorm.transactions.Transactional
import grails.plugin.json.builder.JsonOutput
import iframe.ListMapping
import iframe.SyncCustomerTask
import org.joda.time.DateTime
import org.springframework.beans.factory.annotation.Value

class UowAsyncCustService extends KafkaConsumerManager {

    @Value('${kafkaServer.bootstrap.servers}')
    String bootstrapServers

    @Value('${kafkaServer.uowAsyncCallBackCustomer.topic}')
    String topic
    @Value('${kafkaServer.uowAsyncCallBackCustomer.groupId}')
    String groupId

    @Value('${kafkaServer.uowAsyncCallBackCustomer.numConsumers}')
    Integer numConsumers

    @Value('${uow.accessId}')
    String accessId

    @Value('${uow.tenantId}')
    Integer tenantId

    LettuceRedisClient idempotentRedis
    def cdpKafkaProducerService
    def cdpListMappingService

    @Override
    void processKafkaMessage(String key, Map message) {
        updateSyncStatus(message)
    }

    @Transactional
    def updateSyncStatus(Map message) {
        log.info("[UowAsyncCustService] message: ${message as JSON}")
        def status = message.get("status") == null ? "" : message.get("status").toString()
        def taskId = message.get("taskId") == null ? "" : message.get("taskId").toString()
        def task = SyncCustomerTask.findByIdAndTenantId(taskId as Long, tenantId)
        log.info("find task : ${task as JSON}")

        def cdpListMapping = ListMapping.findBySegmentIdAndTenantId(task.segmentId, tenantId)
        log.info("find cdpListMapping : ${cdpListMapping as JSON}")

        def map

        if ("success" == status) {
            task.setStatus(DbStatus.SYNCHRONOUS.toString())
            if (cdpListMapping) {
                cdpListMapping.segmentStatus = DbStatus.SUCCESS.toString()
            }
            def acceptNum = cdpListMappingService.batchGetCount([listIds: [task.listId]])
            def time = new DateTime(task.startTimeOfConsumption.getTime()).plusHours(8).toString("yyyy-MM-dd HH:mm:ss")
            map = [accessId: accessId, channel: "uow", msgId: UUID.randomUUID(), msgDate: DateTime.now().plusHours(8).toString("yyyy-MM-dd"), msgType: "uow-segment", payload: [segmentId: task.segmentId, acceptNum: acceptNum, startTimeOfConsumption: time, endTimeOfConsumption: DateTime.now().plusHours(8).toString("yyyy-MM-dd HH:mm:ss")]]
            log.info("sparkjob success")
        } else {
            task.setStatus(DbStatus.DATA_SPARK_FAILED.toString())
            if (cdpListMapping) {
                cdpListMapping.segmentStatus = DbStatus.FAIL.toString()
            }
            log.info("sparkjob failed")
        }
        if (cdpListMapping != null) {
            cdpListMapping.save(flush: true)
        }
        task.save(flush: true)

        if (map) {
            def str = JsonOutput.toJson(map)
            cdpKafkaProducerService.send(UUID.randomUUID(), str)
        }

        log.info(" update status finshed:${taskId}")
    }
}
