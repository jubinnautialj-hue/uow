package consumer.group

import com.convertlab.cd.kafka.KafkaConsumerManager
import grails.converters.JSON
import model.TeleServiceThirty
import org.springframework.beans.factory.annotation.Value

class TeleServiceThirtyFileV2DataService extends KafkaConsumerManager {

    @Value('${kafkaServer.bootstrap.servers}')
    String bootstrapServers

    @Value('${kafkaServer.tele_service_thirty-v2.topic}')
    String topic

    @Value('${kafkaServer.tele_service_thirty-v2.groupId}')
    String groupId

    @Value('${kafkaServer.tele_service_thirty-v2.numConsumers}')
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
        def eventList = []
        try {
            datas.each { record ->
                if (record) {
                    TeleServiceThirty teleServiceThirty = dataConvertorService.toTeleServiceThirty(record)
                    if (teleServiceThirty && teleServiceThirty.cdmid) {

                        if (teleServiceThirty.startWarrantyDate) {
                            teleServiceThirty.daysBetweenADandSWD = (teleServiceThirty.alarmdate.getMillis() - teleServiceThirty.startWarrantyDate.getMillis()) / (1000 * 3600 * 24)
                            teleServiceThirty.daysBetweenADandSWDAddThirty = teleServiceThirty.daysBetweenADandSWD + 30
                        }
                        teleServiceThirty.alarmDateAddThirty = teleServiceThirty.alarmdate.plusDays(30)
                        //收集批量添加事件信息
                        def externalId = teleServiceThirty.externalid
                        def eventDate = teleServiceThirty.alarmdate.toString()
                        def date = teleServiceThirty.alarmDateAddThirty.toString()
                        def eventMap = [identityType             : "c_cdmid", identityValue: teleServiceThirty.cdmid, externalId: externalId, c_package: teleServiceThirty.packageType,
                                        date                     : date, c_engineOil: teleServiceThirty.engineOil, c_airFilterElement: teleServiceThirty.airFilterElement,
                                        c_brakeFluid             : teleServiceThirty.brakeFluid, c_frontBrake: teleServiceThirty.frontBrake, c_fuelFilter: teleServiceThirty.fuelFilter,
                                        c_microFilter            : teleServiceThirty.microFilter, c_rearBrake: teleServiceThirty.rearBrake, c_sparkPlugs: teleServiceThirty.sparkPlugs,
                                        c_vehicleCheck           : teleServiceThirty.vehicleCheck, c_segment: teleServiceThirty.segment, c_bsiCode: teleServiceThirty.bsiCode, c_brand: teleServiceThirty.brand,
                                        c_t1XSeries              : teleServiceThirty.t1XSeries, c_model: teleServiceThirty.model, c_vspCode: teleServiceThirty.vspCode, c_alarmText: teleServiceThirty.alarmText,
                                        c_oilFlag                : teleServiceThirty.oilFlag, c_bsiFlag: teleServiceThirty.bsiFlag, c_vin17: teleServiceThirty.vin17, c_handOverTime: teleServiceThirty.handOverTime.toString(),
                                        c_firstOilMaintenanceDate: teleServiceThirty.firstOilMaintenanceDate ? teleServiceThirty.firstOilMaintenanceDate.toString() : "", c_alarmDate: eventDate,
                                        c_startWarrantyDate      : teleServiceThirty.startWarrantyDate ? teleServiceThirty.startWarrantyDate.toString() : "", c_daysBetweenADandSWD: teleServiceThirty.daysBetweenADandSWD,
                                        c_isTransform            : teleServiceThirty.isTransform, c_daysBetweenADandSWDAddThirty: teleServiceThirty.daysBetweenADandSWDAddThirty,
                                        c_alarmDateAddThirty     : teleServiceThirty.alarmDateAddThirty ? teleServiceThirty.alarmDateAddThirty.toString() : ""]
                        eventList.add(eventMap)
                    } else {
                        log.error("teleServiceThirtyRecord:${record} teleServiceThirtyRecord-get-customer-id-fail")
                    }
                }
            }
            if (eventList.size() > 0) {
                //调用批量添加事件api
                def batchEventMap = [events: eventList, commonProps: [event: "c_teleservice"]]
                def eventResult = clApiV2Service.batchCustomerEvents(batchEventMap)
                log.info("teleServiceThirtyEventMap:${batchEventMap as JSON} addEventResult:${eventResult as JSON}")
            }
        } catch (Exception e) {
            log.error("teleServiceThirtyCustomerException:${e.message}", e)
        }
    }
}
