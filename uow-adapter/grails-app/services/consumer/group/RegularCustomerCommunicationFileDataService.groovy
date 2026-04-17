package consumer.group

import com.convertlab.cd.kafka.KafkaConsumerManager
import grails.converters.JSON
import model.RegularCustomerCommunication
import org.joda.time.DateTime
import org.joda.time.format.DateTimeFormat
import org.springframework.beans.factory.annotation.Value

class RegularCustomerCommunicationFileDataService extends KafkaConsumerManager {

    @Value('${kafkaServer.bootstrap.servers}')
    String bootstrapServers

    @Value('${kafkaServer.regular_customer_communication.topic}')
    String topic

    @Value('${kafkaServer.regular_customer_communication.groupId}')
    String groupId

    @Value('${kafkaServer.regular_customer_communication.numConsumers}')
    Integer numConsumers

    @Value('${convertlab.tenantId}')
    def tenantId

    @Value('${kafka.customer_communication.listId}')
    String communicationList

    def redisService

    def dataConvertorService

    def kafkaProducerService

    def clApiV2Service

    @Override
    void processKafkaMessage(String key, Map message) {
        def datas = message.datas
        if (datas instanceof Map) {
            datas = [message.datas]
        }
        def groupList = []
        datas.each { record ->
            if (record) {
                RegularCustomerCommunication regularCommunication = dataConvertorService.toRegularCustomerCommunication(record)
                if (regularCommunication) {
                    def groupMap = [type: "c_cdmid", value: regularCommunication.cdmId]
                    groupList.add(groupMap)

                    //收集批量添加事件信息
                    def externalId = regularCommunication.cdmId + regularCommunication.usid + regularCommunication.gcid + regularCommunication.unionid + regularCommunication.groupid
                    def eventDate = DateTime.parse(regularCommunication.campaignDate, DateTimeFormat.forPattern("yyyyMMdd")).toString()
                    def eventMap = [identityType: "c_cdmid", identityValue: regularCommunication.cdmId, externalId: externalId, event: "c_1to1cust_communication",
                                    date        : eventDate, c_usid: regularCommunication.usid, c_gcid: regularCommunication.gcid, tenantId: tenantId,
                                    c_unionId   : regularCommunication.unionid, c_campaignName: regularCommunication.campaignName,
                                    c_groupId   : regularCommunication.groupid, c_campaignMonth: regularCommunication.campaignMonth, c_eventdate: eventDate]
                    try {
                        kafkaProducerService.send("customer_event_from_collectorsession", UUID.randomUUID(), eventMap)
                    } catch (Exception e) {
                        log.error("send customer_event_from_collectorsession: ${e.message}", e)
                    }
                } else {
                    log.warn("cdmid ignore:${record}")
                }
            }
        }
        if (groupList.size() > 0) {
            //调用批量添加分组api
            try {
                def batchGroupMap = [[listId: communicationList, customerIdentities: groupList]]
                clApiV2Service.bulkAdd(batchGroupMap)
                log.info("RegularCommunicationBatchGroupMap:${batchGroupMap as JSON}")
            } catch (Exception e) {
                log.error("RegularCommunicationBulkAdd error:${e.message}", e)
            }
        }
    }
}
