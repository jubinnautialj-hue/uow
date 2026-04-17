package consumer.group

import com.convertlab.cd.kafka.KafkaConsumerManager
import grails.converters.JSON
import groovy.io.FileType
import groovy.json.JsonSlurper
import org.springframework.beans.factory.annotation.Value
import redis.clients.jedis.Jedis

class EventSyncFileDataService extends KafkaConsumerManager {

    @Value('${kafkaServer.bootstrap.servers}')
    String bootstrapServers

    @Value('${kafkaServer.uow-trigger.topic}')
    String topic

    @Value('${kafkaServer.uow-trigger.groupId}')
    String groupId

    @Value('${kafkaServer.uow-trigger.numConsumers}')
    Integer numConsumers

    @Value('${logFilePath}')
    String logFilePath

    @Value('${kafkaServer.voucher_event.topic}')
    String VoucherEventTopic

    def kafkaProducerService

    def redisService

    static event_sync_fetching_key = "uowadapter:eventsync:fetching"

    @Override
    void processKafkaMessage(String key, Map message) {
        log.info("[EventSync] receive message: ${message as JSON}")
        def fetching = false
        redisService.withRedis { Jedis jedis ->
            fetching = jedis.setnx(event_sync_fetching_key, '1') == 0
            if (!fetching) {
                jedis.expire(event_sync_fetching_key, 7200)
            }
        }

        if (fetching) {
            log.info("[EventSync] report fetching, skip!")
            return
        }
        if (message.trigger == "voucher" && message.path) {
            syncVoucher(message.path)
        }

        redisService.withRedis { Jedis jedis ->
            jedis.del(event_sync_fetching_key)
        }
    }

    def syncVoucher(path) {
        try {
            def list = []
            def dir = new File(path)
            dir.eachFileRecurse(FileType.FILES) { file ->
                list << file
            }
            def eventIds = ["VoucherExpired", "VoucherIssue", "VoucherRedeem", "VoucherDisuse"]
            def json = new JsonSlurper()
            list.each {
                it.eachLine("UTF-8") { record ->
                    record = json.parseText(record) as Map
                    if (eventIds.contains(record.eventid)) {
                        kafkaProducerService.send(VoucherEventTopic, UUID.randomUUID(), [datas: record])
                    }
                }
            }
        } catch (Exception e) {
            log.error("syncVoucherExceptionRecord:${e.message}", e)
        }
    }
}
