package consumer.uow

import com.convertlab.kafka.KafkaConsumerManager
import com.convertlab.redis.LettuceRedisClient
import grails.converters.JSON
import org.joda.time.DateTime
import org.springframework.beans.factory.annotation.Value

class UowEventNotificationService extends KafkaConsumerManager {

    @Value('${kafkaServer.bootstrap.servers}')
    String bootstrapServers

    @Value('${kafkaServer.eventNotification.topic}')
    String topic
    @Value('${kafkaServer.eventNotification.groupId}')
    String groupId

    @Value('${kafkaServer.eventNotification.numConsumers}')
    Integer numConsumers

    LettuceRedisClient idempotentRedis

    def uowApiService

    @Override
    void processKafkaMessage(String key, Map message) {
        log.info("[UowEventNotificationService] msg: ${message as JSON}")
        if (!message.oneid) {
            log.warn("[UowEventNotificationService] oneid is null :${message as JSON}")
            return
        }

        def eventDate = new DateTime(Long.valueOf(message.event_ts) * 1000).toString()
        def eventMap
        if (message.eventtype == "handover") {
            def cancelDate
            if (message.context.cancel_date) {
                cancelDate = new DateTime(Long.valueOf(message.context.cancel_date) * 1000).toString()
            }
            //交车
            eventMap = [identityType    : "c_cdmid", identityValue: message.oneid, event: "c_hand_overV2", date: eventDate, externalId: message.id,
                        c_brand         : message.context.brand, c_series: message.context.series, c_eseries: message.context.eseries,
                        c_model         : message.context.model, c_variant: message.context.variant, c_dealer_name: message.dealer_name,
                        c_dealer_name   : message.context.dealer_name, c_trade_type: message.context.trade_type, c_vin_17: message.objectid,
                        c_is_valid      : message.context.is_valid, c_dealer_region: message.context.dealer_region, c_dealer_province: message.context.dealer_province,
                        c_dealer_city   : message.context.dealer_city, c_placeid: message.placeid, c_retail_id: message.id, c_dtype_newcar: message.context.dtype_newcar,
                        c_hand_over_time: eventDate, c_cancel_date: cancelDate, c_invoice_no: message.context.invoice_no, c_prospect_flag: message.context.prospect_flag,
                        c_pay_mode      : message.context.pay_mode, c_model_name: message.context.model_name, c_k_r_block: message.context.k_r_block]
        } else if (message.eventtype == "test_drive") {
            //试驾
            eventMap = [identityType       : "c_cdmid", identityValue: message.oneid, event: "c_test_drivingV2",
                        date               : eventDate, externalId: message.id, c_placeid: message.placeid, c_dealer_name: message.context.dealer_name,
                        c_test_drive_status: message.context.test_drive_status, c_test_drive_brand: message.context.test_drive_brand,
                        c_test_drive_series: message.context.test_drive_series, c_test_drive_eseries: message.context.test_drive_eseries,
                        c_dealer_region    : message.context.dealer_region, c_dealer_province: message.context.dealer_province,
                        c_dealer_city      : message.context.dealer_city, c_test_drive_time: eventDate, c_retail_id: message.id,
                        c_test_drive_model : message.context.test_drive_model, c_driving_mileage: message.context.driving_mileage,
                        c_driving_time     : message.context.driving_time]
        } else if (message.eventtype == "aftersale") {
            def orderDate = new DateTime(Long.valueOf(message.context.order_date) * 1000).toString()
            //售后服务
            eventMap = [identityType       : "c_cdmid", identityValue: message.oneid, event: "c_after_salesV2", date: orderDate, externalId: message.id,
                        c_brand            : message.context.brand, c_series: message.context.series, c_eseries: message.context.eseries, c_model: message.context.model,
                        c_variant          : message.context.variant, c_vin_17: message.objectid, c_placeid: message.placeid, c_dealer_name: message.context.dealer_name,
                        c_is_srp           : message.context.is_srp, c_mileage: message.context.mileage, c_dealer_region: message.context.dealer_region,
                        c_dealer_province  : message.context.dealer_province, c_dealer_city: message.context.dealer_city, c_invoice_dealler_id: message.context.invoice_dealler_id,
                        c_order_date       : orderDate, c_invoice_date: eventDate, c_retail_id: message.id, c_invoice_type: message.context.invoice_type,
                        c_total_value_gross: message.context.total_value_gross, c_total_value_net: message.context.total_value_net, c_order_no: message.context.order_no,
                        c_order_type       : message.context.order_type, c_sales_post_code: message.context.sales_post_code, c_payment_type: message.context.payment_type,
                        c_delay_reason     : message.context.delay_reason, c_sa_account: message.context.sa_account, c_is_pdi: message.context.is_pdi, c_sales_post_type: message.context.sales_post_type,
                        c_competitive_cars : message.context.competitive_cars, c_k_r_block: message.context.k_r_block, c_mileage_new: message.context.mileage, c_model_name: message.context.model_name,
                        c_src_sys_user_id  : message.context.src_sys_user_id, c_total_value_gross_new: message.context.total_value_gross, c_total_value_net_new: message.context.total_value_net]
            invoiceComplete(message, eventDate, orderDate)
        }
        def resp = uowApiService.customerEvents(eventMap)
        log.info("[UowEventNotificationService] eventMap: ${eventMap as JSON}, resp:${resp as JSON}")
    }

    def invoiceComplete(message, eventDate, orderDate) {
        def eventMap = [identityType       : "c_cdmid", identityValue: message.oneid, event: "c_invoice_completeV2", date: eventDate, externalId: message.id,
                        c_brand            : message.context.brand, c_series: message.context.series, c_eseries: message.context.eseries, c_model: message.context.model,
                        c_variant          : message.context.variant, c_vin_17: message.objectid, c_placeid: message.placeid, c_dealer_name: message.context.dealer_name,
                        c_is_srp           : message.context.is_srp, c_mileage: message.context.mileage, c_dealer_region: message.context.dealer_region,
                        c_dealer_province  : message.context.dealer_province, c_dealer_city: message.context.dealer_city, c_invoice_dealler_id: message.context.invoice_dealler_id,
                        c_order_date       : orderDate, c_invoice_date: eventDate, c_retail_id: message.id, c_invoice_type: message.context.invoice_type,
                        c_total_value_gross: message.context.total_value_gross, c_total_value_net: message.context.total_value_net, c_order_no: message.context.order_no,
                        c_order_type       : message.context.order_type, c_sales_post_code: message.context.sales_post_code, c_payment_type: message.context.payment_type,
                        c_delay_reason     : message.context.delay_reason, c_sa_account: message.context.sa_account, c_is_pdi: message.context.is_pdi, c_sales_post_type: message.context.sales_post_type,
                        c_competitive_cars : message.context.competitive_cars, c_k_r_block: message.context.k_r_block, c_mileage_new: message.context.mileage, c_model_name: message.context.model_name,
                        c_src_sys_user_id  : message.context.src_sys_user_id, c_total_value_gross_new: message.context.total_value_gross, c_total_value_net_new: message.context.total_value_net]
        def resp = uowApiService.customerEvents(eventMap)
        log.info("[UowEventNotificationService] eventMap: ${eventMap as JSON}, resp:${resp as JSON}")
    }
}
