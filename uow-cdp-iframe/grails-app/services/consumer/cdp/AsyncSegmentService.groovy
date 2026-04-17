package consumer.cdp

import common.DbStatus
import grails.converters.JSON
import grails.gorm.transactions.Transactional
import groovy.json.JsonSlurper
import iframe.ListMapping
import iframe.SyncCustomerTask
import org.springframework.beans.factory.annotation.Value

class AsyncSegmentService extends CdpKafkaConsumerManager {

    @Value('${cdpKafkaServer.bootstrap.servers}')
    String bootstrapServers

    @Value('${cdpKafka.asyncSegment.topic}')
    String topic

    @Value('${cdpKafka.asyncSegment.groupId}')
    String groupId

    @Value('${cdpKafka.asyncSegment.numConsumers}')
    Integer numConsumers

    @Value('${uow.tenantId}')
    Integer tenantId

    def listGroupService

    @Transactional
    @Override
    void processKafkaMessage(Object records) {
        records.eachWithIndex { record, i ->
            if (record.value()) {
                try {
                    def message = new JsonSlurper().parseText(record.value()) as Map
                    log.info("[AsyncSegmentConsumer] ${message as JSON}")
                    message.data.each { it ->
                        if ("COMPUTE_SUCCESS" != it.status) {
                            return
                        }
                        def task = getTaskBySegmentId(it.segmentId)
                        listGroupService.groupSave(it)
                        def segment = ListMapping.findBySegmentIdAndTenantId(it.segmentId, tenantId)
                        if (!segment) {
                            log.warn("[AsyncSegmentConsumer] warn ${it.segmentId} not exist")
                            return
                        }
                        if (it.count == 0) {
                            segment.segmentStatus = DbStatus.SUCCESS.toString()
                            task.setStatus(DbStatus.SYNCHRONOUS.toString())
                        } else {
                            segment.segmentStatus = DbStatus.PROCESSING.toString()
                            task.setStatus(DbStatus.INIT.toString())
                        }

                        if (it.executeStatus == DbStatus.ESTIMATE.toString()) {
                            segment.segmentStatus = DbStatus.SUCCESS.toString()
                            task.setStatus(DbStatus.ESTIMATE.toString())
                        }
                        task.setStartTimeOfConsumption(new Date())
                        task.setType(segment.type)
                        task.setTenantId(segment.tenantId)
                        task.setListId(segment.listId)
                        task.setSegmentId(it.segmentId)
                        task.setSegmentCount(it.count)
                        task.setPath("")
                        task.setSegmentIdx(0)
                        task.setSegmentRow(0)
                        task.setUowIdx(0)
                        task.setUowCount(0)
                        task.setRemark("")
                        task.setSourcePath("")
                        task.save(flush: true)
                        log.info("[AsyncSegmentConsumer] task:${task}, segment:${segment}")
                    }
                } catch (Exception e) {
                    log.error("[AsyncSegmentConsumer] error ${record.value()}", e)
                }
            }
        }
    }

    @Transactional
    def getTaskBySegmentId(String segmentId) {
        def task = SyncCustomerTask.findBySegmentIdAndTenantId(segmentId, tenantId)
        if (!task) {
            task = new SyncCustomerTask()
            task.setSegmentId(segmentId)
            task.setDateCreated(new Date())
            task.setTenantId(tenantId)
            task.save(flush: true)
        }
        return task
    }
}
