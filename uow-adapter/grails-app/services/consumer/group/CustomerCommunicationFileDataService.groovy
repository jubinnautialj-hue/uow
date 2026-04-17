package consumer.group

import com.convertlab.cd.kafka.KafkaConsumerManager
import model.CustomerCommunication
import org.joda.time.DateTime
import org.joda.time.format.DateTimeFormat
import org.springframework.beans.factory.annotation.Value

class CustomerCommunicationFileDataService extends KafkaConsumerManager {

    @Value('${kafkaServer.bootstrap.servers}')
    String bootstrapServers

    @Value('${kafkaServer.customer_communication.topic}')
    String topic

    @Value('${kafkaServer.customer_communication.groupId}')
    String groupId

    @Value('${kafkaServer.customer_communication.numConsumers}')
    Integer numConsumers

    @Value('${convertlab.tenantId}')
    def tenantId

    @Value('${kafka.customer_communication.listId}')
    String communicationList

    def redisService

    def dataConvertorService

    def clApiV2Service

    def kafkaProducerService

    @Override
    void processKafkaMessage(String key, Map message) {
        def datas = message.datas
        if (datas instanceof Map) {
            datas = [message.datas]
        }
        def groupList = []
        datas.each { record ->
            if (record) {
                CustomerCommunication communication = dataConvertorService.toCustomerCommunication(record)
                if (communication) {
                    def groupMap = [type: "c_cdmid", value: communication.cdmId]
                    groupList.add(groupMap)
                    //收集批量添加事件信息
                    def externalId = communication.cdmId + communication.usid + communication.gcid + communication.unionid + communication.groupid
                    def eventDate = DateTime.parse(communication.campaignDate, DateTimeFormat.forPattern("yyyyMMdd")).toString()
                    def eventMap = [identityType: "c_cdmid", identityValue: communication.cdmId, externalId: externalId, event: "c_1to1cust_communication",
                                    date        : eventDate, c_usid: communication.usid, c_gcid: communication.gcid, tenantId: tenantId,
                                    c_unionId   : communication.unionid, c_campaignName: communication.campaignName,
                                    c_groupId   : communication.groupid, c_campaignMonth: communication.campaignMonth, c_eventdate: eventDate]
                    try {
                        kafkaProducerService.send("customer_event_from_collectorsession", UUID.randomUUID(), eventMap)
                    } catch (Exception e) {
                        log.error("send customer_event_from_collectorsession: ${e.message}", e)
                    }
                } else {
                    log.warn("communication ignore:${record}")
                }
            }
        }
        if (groupList.size() > 0) {
            //调用批量添加分组api
            try {
                def batchGroupMap = [[listId: communicationList, customerIdentities: groupList]]
                clApiV2Service.bulkAdd(batchGroupMap)
                log.info("CommunicationBatchGroupMap:${batchGroupMap}")
            } catch (Exception e) {
                log.error("CommunicationBulkAdd error:${e.message}", e)
            }
        }
    }
}
