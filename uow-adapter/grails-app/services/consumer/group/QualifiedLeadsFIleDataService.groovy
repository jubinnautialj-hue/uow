package consumer.group

import com.convertlab.cd.kafka.KafkaConsumerManager
import model.QualifiedLeads
import org.springframework.beans.factory.annotation.Value

class QualifiedLeadsFIleDataService extends KafkaConsumerManager {
    @Value('${kafkaServer.bootstrap.servers}')
    String bootstrapServers

    @Value('${kafkaServer.qualified_leads.topic}')
    String topic

    @Value('${kafkaServer.qualified_leads.groupId}')
    String groupId

    @Value('${kafkaServer.qualified_leads.numConsumers}')
    Integer numConsumers

    @Value('${kafkaServer.event_map.topic}')
    String eventMapTopic

    def redisService

    def dataConvertorService

    def kafkaProducerService

    @Override
    void processKafkaMessage(String key, Map message) {
        def dates = message.datas
        if (dates instanceof Map) {
            dates = [message.datas]
        }
        try {
            dates.each { record ->
                if (record) {
                    QualifiedLeads leads = dataConvertorService.toQualifiedLeads(record)
                    if (leads) {
                        //收集批量添加事件信息
                        def externalId = leads.cdmId + leads.c_cl_campaign + leads.c_systemId
                        def eventDate = leads.c_timestamp.toString()
                        def eventMap = [identityType        : "c_cdmid", identityValue: leads.cdmId, externalId: externalId, date: eventDate, event: "c_qualified_leads",
                                        c_campaignName      : leads.c_campaignName, c_qualification: leads.c_qualification, c_status01: leads.c_status01, c_status02: leads.c_status02,
                                        c_reason            : leads.c_reason, c_rejection: leads.c_rejection, c_internationalDealerNumber: leads.c_internationalDealerNumber,
                                        c_dealerName        : leads.c_dealerName, c_salesRegion: leads.c_salesRegion, c_brand: leads.c_brand, c_series_Product_Line: leads.c_series_Product_Line,
                                        c_constructionSeries: leads.c_constructionSeries, c_comments: leads.c_comments, c_activity: leads.c_activity, c_channel: leads.c_channel,
                                        c_source            : leads.c_source, c_type: leads.c_type, c_systemId: leads.c_systemId, c_origin: leads.c_origin, c_cl_campaign: leads.c_cl_campaign,
                                        c_timestamp         : leads.c_timestamp.toString(), c_created: leads.c_created.toString(), c_createdDate: leads.c_createdDate.toString()]
                        log.info("QualifiedLeads eventMap: ${eventMap.event} ${eventMap}")
                        kafkaProducerService.send(eventMapTopic, UUID.randomUUID(), [datas: eventMap])
                    } else {
                        log.error("UoQualifiedLeadsRecord:${record} getCustomerIdFail")
                    }
                }
            }
        } catch (Exception e) {
            log.error("QualifiedLeadsConsumerException:${e.message}", e)
        }
    }
}
