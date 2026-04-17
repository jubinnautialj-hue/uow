package m2

import com.convertlab.kafka.KafkaConsumerManager
import common.EncryptUtil
import grails.converters.JSON
import grails.plugin.json.builder.JsonOutput
import org.joda.time.DateTime
import org.joda.time.format.DateTimeFormat
import org.springframework.beans.factory.annotation.Value

class UowCouponConsumerService extends KafkaConsumerManager {

    @Value('${kafkaServer.bootstrap.servers}')
    String bootstrapServers

    @Value('${kafkaServer.coupon.topic}')
    String topic

    @Value('${kafkaServer.coupon.groupId}')
    String groupId

    @Value('${kafkaServer.coupon.numConsumers}')
    Integer numConsumers

    @Value('${cdp.decryptKey}')
    String decryptKey

    def redisService
    def clApiService
    def m2KafkaProducerService
    def m2CouponSendService

    @Override
    void processKafkaMessage(String key, Map message) {
        try {
            def datas = message.datas
            def tenantId = message.tenantId
            def serialNumber = message.serialNumber
            /*   if (datas instanceof Map) {
                          datas = [message.datas]
                      }*/
            def dateStr = DateTime.now().toString("yyyy-MM-dd HH:mm:ss");
            def eventDate = DateTime.parse(dateStr, DateTimeFormat.forPattern("yyyy-MM-dd HH:mm:ss")).toString()
            def createDate = datas.createDate ? DateTime.parse(datas.createDate, DateTimeFormat.forPattern("yyyy-MM-dd HH:mm:ss")).plusHours(-8).toString() : ""
            def startDate = datas.startDate ? DateTime.parse(datas.startDate, DateTimeFormat.forPattern("yyyy-MM-dd HH:mm:ss")).plusHours(-8).toString() : ""
            def endDate = datas.endDate ? DateTime.parse(datas.endDate, DateTimeFormat.forPattern("yyyy-MM-dd HH:mm:ss")).plusHours(-8).toString() : ""
            def eventMap = ["externalIdGenerator": "md5", identityType: "c_cdmid", event: "c_membercoupon_send", identityValue: String.valueOf(datas.cdmId),
                            date                 : eventDate, c_createDate: createDate, c_copId: String.valueOf(datas.copId),
                            c_voucherId          : datas.voucherId ? datas.voucherId : "", c_voucherCode: datas.voucherCode ? datas.voucherCode : "",
                            c_voucherName        : datas.voucherName ? datas.voucherName : "", c_voucherSource: datas.voucherSource ? datas.voucherSource : "",
                            c_voucherType        : datas.voucherType ? datas.voucherType : "", c_condition: datas.condition ? datas.condition : "",
                            c_applyBrandType     : datas.applyBrandType, c_voucherTypeContent: datas.voucherTypeContent,
                            c_useTerms           : datas.useTerms ? datas.useTerms : "", c_needBookDealer: datas.needBookDealer ? datas.needBookDealer : "",
                            c_startDate          : startDate, c_endDate: endDate, c_satisfyAmount: datas.satisfyAmount ? datas.satisfyAmount : "",
                            c_description        : datas.description ? datas.description : "", c_voucherNum: datas.voucherNum ? datas.voucherNum : "",
                            c_channelId          : datas.channelId ? datas.channelId : "", c_subchannelId: datas.subChannelId ? datas.subChannelId : "",
                            c_cbuNo              : datas.cbuNo ? datas.cbuNo : "", c_vin: datas.vin ? datas.vin : "",campaign:datas.campaignId ? datas.campaignId : ""
            ]
            def map = [
                    "copId"       : datas.copId,
                    "cdmId"       : datas.cdmId,
                    "campaignId"  : datas.campaignId,
                    "voucherId"   : datas.voucherId,
                    "voucherNum"  : datas.voucherNum ? Integer.valueOf(datas.voucherNum) : 0,
                    "eventType"   : "Voucher",
                    "tenantId"    : tenantId,
                    "eventDate"   : dateStr,
                    "vin"         : datas.vin,
                    "mobilePhone" : datas.mobilePhone,
                    "campaignId"  : datas.campaignId,
                    "channelId"   : datas.channelId,
                    "subChannelId": datas.subChannelId,
                    "cbuNo"       : datas.cbuNo
            ]
            def eventResult = clApiService.pushCustomerEvent(tenantId, eventMap)
            log.info("couponSendEventMap:${eventMap as JSON} couponSendEventResult:${eventResult as JSON}")
            def str = JsonOutput.toJson(map)
            String encrypt = EncryptUtil.encrypt(str, decryptKey)
            m2CouponSendService.create(tenantId, serialNumber, datas.copId, datas.cdmId, "", datas.voucherId, datas.voucherNum ? Integer.valueOf(datas.voucherNum) : 0)
            m2KafkaProducerService.send(UUID.randomUUID(), encrypt)
        } catch (Exception e) {
            log.error("uowConsumerFail:" + e.getMessage())
        }
    }
}
