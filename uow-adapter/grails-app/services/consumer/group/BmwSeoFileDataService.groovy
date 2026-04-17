package consumer.group

import com.convertlab.cd.kafka.KafkaConsumerManager
import grails.converters.JSON
import model.SEO
import org.springframework.beans.factory.annotation.Value

class BmwSeoFileDataService extends KafkaConsumerManager {

    @Value('${kafkaServer.bootstrap.servers}')
    String bootstrapServers

    @Value('${kafkaServer.bmw_seo.topic}')
    String topic

    @Value('${kafkaServer.bmw_seo.groupId}')
    String groupId

    @Value('${kafkaServer.bmw_seo.numConsumers}')
    Integer numConsumers

    @Value('${kafka.bmw_seo.listId01}')
    String seoListId01

    def redisService

    def dataConvertorService

    def clApiV2Service

    @Override
    void processKafkaMessage(String key, Map message) {
        def datas = message.datas
        if (datas instanceof Map) {
            datas = [message.datas]
        }
        def groupList = []
        def eventList = []

        try {
            datas.each { record ->
                if (record) {
                    SEO seo = dataConvertorService.toSEO(record)
                    if (seo) {
                        //收集批量添加分组信息
                        def groupMap = [type: "c_cdmid", value: seo.cdmid]
                        groupList.add(groupMap)
                        //收集批量添加事件信息
                        def externalId = seo.externalId
                        def eventDate = seo.invoicedate.toString()
                        def orderDate = seo.orderDate.toString()
                        def eventMap = [identityType : "c_cdmid", identityValue: seo.cdmid, externalId: externalId, date: eventDate,
                                        c_invoicedate: eventDate, c_ordertype: seo.orderType,
                                        c_dealer_name: seo.dealerName, c_dealer_full_name: seo.dealerFullName,
                                        c_dealerid   : seo.dealerId, c_vin_17: seo.vin17,
                                        c_mileage    : seo.mileage, c_order_date: orderDate]
                        eventList.add(eventMap)
                    } else {
                        log.error("seoRecord:${record} seoRecord-get-customer-id-fail")
                    }
                }
            }
            if (groupList.size() > 0) {
                //调用批量添加分组api
                def batchGroupMap = [[listId: seoListId01, customerIdentities: groupList]]
                clApiV2Service.bulkAdd(batchGroupMap)
                log.info("SeoBatchGroupMap:${batchGroupMap as JSON}")
            }
            if (eventList.size() > 0) {
                //调用批量添加事件api
                def batchEventMap = [events: eventList, commonProps: [event: "c_bmw_se_officer"]]
                def eventResult = clApiV2Service.batchCustomerEvents(batchEventMap)
                log.info("SeoEventMap:${batchEventMap as JSON} addToSeoEventResult:${eventResult as JSON}")
            }
        } catch (Exception e) {
            log.error("SeoCusumerException:${e.message}", e)
        }
    }
}
