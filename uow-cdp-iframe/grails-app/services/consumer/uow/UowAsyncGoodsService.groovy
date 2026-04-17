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

class UowAsyncGoodsService extends KafkaConsumerManager {

    @Value('${kafkaServer.bootstrap.servers}')
    String bootstrapServers

    @Value('${kafkaServer.uowAsyncGoods.topic}')
    String topic
    @Value('${kafkaServer.uowAsyncGoods.groupId}')
    String groupId

    @Value('${kafkaServer.uowAsyncGoods.numConsumers}')
    Integer numConsumers
    @Value('${uow.accessId}')
    String accessId

    @Value('${uow.tenantId}')
    Integer tenantId

    @Value('${kafkaServer.uowVehicleUpdated.topic}')
    String vehicleUpdatedTopic

    @Value('${vehicleGroup.notify.enabled}')
    Boolean notifyEnable

    LettuceRedisClient idempotentRedis
    def cdpKafkaProducerService
    def goodsGeneralService
    def kafkaProducerService


    @Override
    void processKafkaMessage(String key, Map message) {
        updateSyncStatus(message);
    }

    @Transactional
    def updateSyncStatus(Map message) {
        log.info("[UowAsyncGoodsService] message: ${message as JSON}");
        def status = message.get("status") == null ? "" : message.get("status").toString();
        def taskId = message.get("taskId") == null ? "" : message.get("taskId").toString();
        def task = SyncCustomerTask.findByIdAndTenantId(taskId as Long, tenantId);
        log.info("find task : ${task as JSON}");

        def cdpListMapping = ListMapping.findBySegmentIdAndTenantId(task.segmentId, tenantId)
        log.info("find cdpListMapping : ${cdpListMapping as JSON}")
        //def map
        def notifyMsg
        if ("success" == status) {
            task.setStatus(DbStatus.SYNCHRONOUS.toString());
            if (cdpListMapping) {
                cdpListMapping.segmentStatus = DbStatus.SUCCESS.toString()
            }
            /*本次不上
            def acceptNum = goodsGeneralService.batchGetCount([listIds: [task.listId]])
            def time = new DateTime(task.startTimeOfConsumption.getTime()).plusHours(8).toString("yyyy-MM-dd HH:mm:ss")
            map = [accessId: accessId, channel: "uow", msgId: UUID.randomUUID(), msgDate: DateTime.now().plusHours(8).toString("yyyy-MM-dd"), msgType: "uow-segment", payload: [segmentId: task.segmentId, acceptNum: acceptNum, startTimeOfConsumption: time, endTimeOfConsumption: DateTime.now().plusHours(8).toString("yyyy-MM-dd HH:mm:ss")]]
            */
            notifyMsg = [tenantId: tenantId, listId: task.listId]
        } else {
            task.setStatus(DbStatus.GOODS_SPARK_FAILED.toString());
            if (cdpListMapping) {
                cdpListMapping.segmentStatus = DbStatus.FAIL.toString()
            }
        }
        if (cdpListMapping != null) {
            cdpListMapping.save(flush: true)
        }
        task.save(flush: true);
        /*if (map) {
            def str = JsonOutput.toJson(map)
            cdpKafkaProducerService.send(UUID.randomUUID(), str)
        }*/

        if (notifyEnable && notifyMsg) {
            log.info("[notify to xcc] notifyMsg: ${notifyMsg as JSON}")
            kafkaProducerService.send(vehicleUpdatedTopic, UUID.randomUUID(), notifyMsg)
        }

        log.info(" update status finshed:${taskId}");
    }
}
