package consumer.uow

import com.convertlab.kafka.KafkaConsumerManager
import com.convertlab.redis.LettuceRedisClient
import common.DbStatus
import grails.converters.JSON
import grails.gorm.transactions.Transactional
import iframe.SyncCustomerTask
import org.springframework.beans.factory.annotation.Value
import org.springframework.util.StopWatch
import org.zeroturnaround.zip.ZipUtil

class AsyncFileService extends KafkaConsumerManager {

    @Value('${kafkaServer.bootstrap.servers}')
    String bootstrapServers

    @Value('${kafkaServer.asyncFile.topic}')
    String topic
    @Value('${kafkaServer.asyncFile.groupId}')
    String groupId

    @Value('${kafkaServer.asyncFile.numConsumers}')
    Integer numConsumers

    @Value('${uow.tenantId}')
    Integer tenantId

    LettuceRedisClient idempotentRedis

    def cdpApiService

    @Override
    void processKafkaMessage(String key, Map message) {
        log.info("[AsyncFileConsumer] received ${message as JSON}")
        def sw = new StopWatch()
        sw.start(message.segmentId)
        def os
        if (message) {
            try {
                def buffer = cdpApiService.fileStream(message.segmentId)
                os = new FileOutputStream(message.path + ".zip")
                for (int x = 0; x < buffer.length; x++) {
                    os.write(buffer[x])
                }
            } catch (Exception e) {
                log.error("[AsyncFileConsumer] file:${message.listId}-${message.segmentId} ${message.path}")
                log.error("[AsyncFileConsumer] failed", e)
            } finally {
                os.close()
                sw.stop()
                log.info("[AsyncFileConsumerStatis] \n ${sw.prettyPrint()}")
            }

            try {
                def file = new File(message.path + ".zip")
                ZipUtil.unpackEntry(file, message.segmentId + ".txt", new File(message.path + ".csv"));
                saveTask(message.segmentId)
                // 删除zip文件
                //file.delete()
            } catch (Exception e) {
                log.error("[AsyncFileConsumer] unZip:${message.listId}-${message.segmentId} ${message.path}")
            }
        }
    }

    @Transactional
    def saveTask(segmentId) {
        try {
            def task = SyncCustomerTask.findBySegmentIdAndTenantId(segmentId, tenantId)
            task.setStatus(DbStatus.DOWNLOADED_COMPLETE.toString())
            task.setPath(task.path + ".csv")
            task.save(flush: true)
        } catch (Exception e) {
            log.error("Save Task status ERROR", e)
        }
    }
}
