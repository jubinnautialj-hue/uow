package m2

import common.EncryptUtil
import constants.Constants
import grails.converters.JSON
import groovy.json.JsonSlurper
import org.apache.kafka.clients.consumer.ConsumerConfig
import org.apache.kafka.clients.consumer.KafkaConsumer
import org.joda.time.DateTime
import org.joda.time.format.DateTimeFormat
import org.springframework.beans.factory.annotation.Value

import java.text.SimpleDateFormat

/**
 * Anniversary
 */
class M2CouponConsumerService extends CdpKafkaConsumerManager {
    @Value('${m2KafkaServer.bootstrap.readServers}')
    String cdpBootstrapServers

    @Value('${m2KafkaServer.m2CouponConsumer.topic}')
    String topic

    @Value('${m2KafkaServer.m2CouponConsumer.groupId}')
    String groupId

    @Value('${cdp.decryptKey}')
    String decryptKey

    def clApiService
    def m2CouponResultService
    def m2CouponSendService

    @Override
    void init() {
        try {
            log.info("consumerInitBootstrapServers:${cdpBootstrapServers} groupId:${groupId} topic:${topic}")
            Properties props = new Properties();
            props.setProperty("bootstrap.servers", cdpBootstrapServers);
            props.setProperty("group.id", groupId);
            props.setProperty("enable.auto.commit", Constants.CONSUMER_ENABLE_AUTO_COMMIT);
            props.setProperty("auto.commit.interval.ms", Constants.CONSUMER_AUTO_COMMIT_INTERVAL_MS);
            props.setProperty("auto.offset.reset", "earliest");
            props.setProperty("session.timeout.ms", Constants.CONSUMER_SESSION_TIMEOUT_MS);
            props.setProperty(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, "org.apache.kafka.common.serialization.StringDeserializer");
            props.setProperty(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, "org.apache.kafka.common.serialization.StringDeserializer");
            log.info("ConsumerProps: ${props as JSON}")
            List<String> list = new ArrayList<String>();
            list.add(topic)
            KafkaConsumer<String, String> consumer = new KafkaConsumer<String, String>(props);
            consumer.subscribe(list)
            while (true) {
                def records = consumer.poll(Constants.CONSUMER_POLL_TIME_OUT);
                processKafkaMessage(records)
            }
        } catch (Exception e) {
            log.error("consumerInitBootstrapServers:" + e.getMessage())
        }
    }

    @Override
    void processKafkaMessage(Object records) throws Exception {
        List<String[]> data = new ArrayList<String[]>();
        records.eachWithIndex { record, i ->
            try {
                if (record.value()) {
                    log.info("consumerEncryptRecord:${record.value()} ")
                    def lineRecord = EncryptUtil.decrypt(record.value(), decryptKey)
                    log.info("lineRecord:${lineRecord} ")
                    data.add(lineRecord)
                    def jsonObj = new JsonSlurper().parseText(lineRecord)
                    def eventDate = "";
                    if (jsonObj.time) {
                        def dateStr = new DateTime(Long.valueOf(jsonObj.time)).toString("yyyy-MM-dd HH:mm:ss")
                        eventDate = DateTime.parse(dateStr, DateTimeFormat.forPattern("yyyy-MM-dd HH:mm:ss")).plusHours(8).plusSeconds(2).toString()
                    }
                    def tenantId
                    def serialNumber
                    if (jsonObj.cdmId) {
                        def couponSend = m2CouponSendService.checkTask(String.valueOf(jsonObj.cdmId), String.valueOf(jsonObj.copId))
                        tenantId = couponSend.tenantId
                        serialNumber = couponSend.serialNumber
                    }
                    log.info("resultCdmId:${jsonObj.cdmId} resultCopId:${jsonObj.copId} tenantId:${tenantId}")
                    def eventMap = ["externalIdGenerator": "md5", identityType: "c_cdmid", event: "c_membercoupon_result", identityValue: jsonObj.cdmId ? String.valueOf(jsonObj.cdmId) : "",
                                    date                 : eventDate, c_createDate: jsonObj.createDate ? jsonObj.createDate : "", c_copId: jsonObj.copId ? String.valueOf(jsonObj.copId) : "", c_voucherId: jsonObj.voucherId ? jsonObj.voucherId : "", c_eventType: jsonObj.eventType ? jsonObj.eventType : "",
                                    c_voucherCode        : jsonObj.voucherCode ? jsonObj.voucherCode : "", c_code: jsonObj.code ? jsonObj.code : "", c_msg: jsonObj.msg ? jsonObj.msg : "", c_result: jsonObj.result ? jsonObj.result : "", c_content: jsonObj.content ? jsonObj.content : "",
                                    c_voucherName        : jsonObj.voucherName ? jsonObj.voucherName : "", c_voucherSource: jsonObj.voucherSource ? jsonObj.voucherSource : "", c_voucherType: jsonObj.voucherType ? jsonObj.voucherType : "", c_condition: jsonObj.condition ? jsonObj.condition : "",
                                    c_applyBrandType     : jsonObj.applyBrandType ? jsonObj.applyBrandType : "", c_voucherTypeContent: jsonObj.voucherTypeContent ? jsonObj.voucherTypeContent : "", c_useTerms: jsonObj.useTerms ? jsonObj.useTerms : "", c_needBookDealer: jsonObj.needBookDealer ? jsonObj.needBookDealer : "",
                                    c_voucherNum         : jsonObj.voucherNum ? jsonObj.needBookDealer : "", c_voucherQtyActual: jsonObj.voucherQtyActual ? jsonObj.voucherQtyActual : "", c_startDate: jsonObj.startDate ? jsonObj.startDate : "", c_endDate: jsonObj.endDate ? jsonObj.endDate : "",campaign:jsonObj.campaignId ? jsonObj.campaignId : ""]
                    def eventResult = clApiService.pushCustomerEvent(tenantId, eventMap)
                    log.info("couponResultEventMap:${eventMap as JSON} couponResultEventResult:${eventResult as JSON}")
                    if (jsonObj.voucherCode) {
                        def codeArr = jsonObj.voucherCode.split(",")
                        codeArr.each {
                            m2CouponResultService.create(tenantId, serialNumber, jsonObj.copId ? jsonObj.copId : "", jsonObj.cdmId ? jsonObj.cdmId : "", "", jsonObj.voucherId ? jsonObj.voucherId : "", it)
                        }
                    } else {
                        log.info("noVoucherCode")
                        m2CouponResultService.create(tenantId, serialNumber, jsonObj.copId ? jsonObj.copId : "", jsonObj.cdmId ? jsonObj.cdmId : "", "", jsonObj.voucherId ? jsonObj.voucherId : "", "")
                    }
                }
            } catch (Exception e) {
                log.error("couponConsumer error: ${e.message}")
            }
        }
        def recordSize = records.size()
        def dataSize = data.size();
        log.info("couponConsumerRecordsSize:${recordSize} dataSize:${dataSize}")
    }

}
