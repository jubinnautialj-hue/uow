package consumer.group

import com.convertlab.cd.kafka.KafkaConsumerManager
import grails.converters.JSON
import model.TeleService
import org.springframework.beans.factory.annotation.Value

class TeleServiceFileV2DataService extends KafkaConsumerManager {

    @Value('${kafkaServer.bootstrap.servers}')
    String bootstrapServers

    @Value('${kafkaServer.tele_service-v2.topic}')
    String topic

    @Value('${kafkaServer.tele_service-v2.groupId}')
    String groupId

    @Value('${kafkaServer.tele_service-v2.numConsumers}')
    Integer numConsumers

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
                    TeleService teleService = dataConvertorService.toTeleService(record)
                    if (teleService && teleService.cdmid) {
                        //收集批量添加分组信息
                        def groupMap = [customerIdentities: [[type: "c_cdmid", value: teleService.cdmid]], listId: teleService.listId]
                        groupList.add(groupMap)

                        if (teleService.startWarrantyDate) {
                            teleService.daysBetweenADandSWD = (teleService.alarmdate.getMillis() - teleService.startWarrantyDate.getMillis()) / (1000 * 3600 * 24)
                        }

                        //收集批量添加事件信息
                        def externalId = teleService.externalid
                        def eventDate = teleService.alarmdate.toString()
                        def eventMap = [identityType             : "c_cdmid", identityValue: teleService.cdmid, externalId: externalId, c_package: teleService.packageType,
                                        date                     : eventDate, c_engineOil: teleService.engineOil, c_airFilterElement: teleService.airFilterElement,
                                        c_brakeFluid             : teleService.brakeFluid, c_frontBrake: teleService.frontBrake, c_fuelFilter: teleService.fuelFilter,
                                        c_microFilter            : teleService.microFilter, c_rearBrake: teleService.rearBrake, c_sparkPlugs: teleService.sparkPlugs,
                                        c_vehicleCheck           : teleService.vehicleCheck, c_segment: teleService.segment, c_bsiCode: teleService.bsiCode, c_brand: teleService.brand,
                                        c_t1XSeries              : teleService.t1XSeries, c_model: teleService.model, c_vspCode: teleService.vspCode, c_alarmText: teleService.alarmText,
                                        c_oilFlag                : teleService.oilFlag, c_bsiFlag: teleService.bsiFlag, c_vin17: teleService.vin17, c_handOverTime: teleService.handOverTime.toString(),
                                        c_firstOilMaintenanceDate: teleService.firstOilMaintenanceDate ? teleService.firstOilMaintenanceDate.toString() : "", c_alarmDate: eventDate,
                                        c_startWarrantyDate      : teleService.startWarrantyDate ? teleService.startWarrantyDate.toString() : "", c_daysBetweenADandSWD: teleService.daysBetweenADandSWD]
                        eventList.add(eventMap)
                    } else {
                        log.error("teleServiceRecord:${record} teleServiceRecord-get-customer-id-fail")
                    }
                }
            }
            if (groupList.size() > 0) {
                //调用批量添加分组api
                clApiV2Service.bulkAdd(groupList)
                log.info("teleServiceBatchGroupMap:${groupList as JSON}")
            }
            if (eventList.size() > 0) {
                //调用批量添加事件api
                def batchEventMap = [events: eventList, commonProps: [event: "c_teleservice"]]
                def eventResult = clApiV2Service.batchCustomerEvents(batchEventMap)
                log.info("teleServiceEventMap:${batchEventMap as JSON} addToSeoEventResult:${eventResult as JSON}")
            }
        } catch (Exception e) {
            log.error("teleServiceCusumerException:${e.message}", e)
        }
    }
}
