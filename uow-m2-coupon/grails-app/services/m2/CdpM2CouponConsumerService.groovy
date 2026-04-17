package m2

import com.convertlab.kafka.KafkaConsumerManager
import grails.converters.JSON
import org.joda.time.DateTime
import org.joda.time.format.DateTimeFormat
import org.springframework.beans.factory.annotation.Value

/**
 * Anniversary
 */
class CdpM2CouponConsumerService extends KafkaConsumerManager {

    @Value('${kafkaServer.bootstrap.servers}')
    String bootstrapServers

    @Value('${kafkaServer.m2coupon.topic}')
    String topic

    @Value('${kafkaServer.m2coupon.groupId}')
    String groupId

    @Value('${kafkaServer.m2coupon.numConsumers}')
    Integer numConsumers

    def clApiService

    def currentTenant

    @Override
    void processKafkaMessage(String key, Map message) {
        def data = message.data
        if (data) {
            try {
                def dateStr = DateTime.now().toString("yyyy-MM-dd HH:mm:ss");
                def eventDate = DateTime.parse(dateStr, DateTimeFormat.forPattern("yyyy-MM-dd HH:mm:ss")).toString()
                data = data.split(",")
                def eventMap = [identityType: "c_cdmid", identityValue: data[0], event: "c_m2_couopn_vin", date: eventDate,
                                c_campaignId: data[1], c_vin: data[2], c_m2_couopn_send: eventDate]
                log.info("[M2CouponCon] eventMap: ${eventMap.event} ${eventMap as JSON}")
                def eventResult = clApiService.pushCustomerEvent(currentTenant.get(), eventMap)
                log.info("couponResultEventMap:${eventMap as JSON} couponResultEventResult:${eventResult as JSON}")
            } catch (Exception e) {
                log.error("[M2CouponCon] error: ${e.message}, data: ${message.data}")
            }

        }
    }

}
