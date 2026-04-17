package consumer.group

import com.convertlab.cd.kafka.KafkaConsumerManager
import grails.converters.JSON
import org.joda.time.DateTime
import org.joda.time.format.DateTimeFormat
import org.springframework.beans.factory.annotation.Value

class VoucherEventFileDataService extends KafkaConsumerManager {
    @Value('${kafkaServer.bootstrap.servers}')
    String bootstrapServers

    @Value('${kafkaServer.voucher_event.topic}')
    String topic

    @Value('${kafkaServer.voucher_event.groupId}')
    String groupId

    @Value('${kafkaServer.voucher_event.numConsumers}')
    Integer numConsumers

    @Value('${logFilePath}')
    String logFilePath

    @Value('${kafkaServer.event_map.topic}')
    String EventMapTopic

    def kafkaProducerService

    def redisService

    @Override
    void processKafkaMessage(String key, Map message) {
        def dates = message.datas
        if (dates instanceof Map) {
            dates = [message.datas]
        }
        try {
            dates.each { record ->
                if (record) {
                    if (!record.context.endTime) {
                        log.warn("endTime is null: ${record as JSON}")
                        return
                    }
                    def dateStr = new DateTime(Long.valueOf(record.event_ts) * 1000).toString("yyyy-MM-dd HH:mm:ss")
                    def eventDate = DateTime.parse(dateStr, DateTimeFormat.forPattern("yyyy-MM-dd HH:mm:ss")).toString()
                    def eventMap = [identityType    : "c_copid", identityValue: record.userid, externalId: record.id, date: eventDate, event: "c_${record.eventid}",
                                    c_startTime     : DateTime.parse(record.context.startTime, DateTimeFormat.forPattern("yyyy-MM-dd HH:mm:ss")).plusHours(-8).toString(),
                                    c_endTime       : DateTime.parse(record.context.endTime, DateTimeFormat.forPattern("yyyy-MM-dd HH:mm:ss")).plusHours(-8).toString(),
                                    c_event_ts      : eventDate,
                                    c_eventDealerCBU: record.context.eventDealerCBU, c_eventDealerName: record.context.eventDealerName,
                                    c_objectid      : record.objectid, c_voucherId: record.context.voucherId, c_campaignId: record.context.campaignId]
                    log.info("voucher eventMap: ${eventMap.event} ${eventMap}")
                    kafkaProducerService.send(EventMapTopic, UUID.randomUUID(), [datas: eventMap])
                }
            }
        } catch (Exception e) {
            log.error("VoucherEventConsumerException:${e.message}", e)
        }
    }
}
