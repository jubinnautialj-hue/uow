package consumer.group

import com.convertlab.cd.kafka.KafkaConsumerManager
import model.SpringCampaign
import org.springframework.beans.factory.annotation.Value

class AfsSpringCampaignFileDataService extends KafkaConsumerManager {

    @Value('${kafkaServer.bootstrap.servers}')
    String bootstrapServers

    @Value('${kafkaServer.spring_campaign.topic}')
    String topic

    @Value('${kafkaServer.spring_campaign.groupId}')
    String groupId

    @Value('${kafkaServer.spring_campaign.numConsumers}')
    Integer numConsumers

    def redisService

    def dataConvertorService

    def clApiService

    @Override
    void processKafkaMessage(String key, Map message) {
        def datas = message.datas
        if (datas instanceof Map) {
            datas = [message.datas]
        }
        try {
            datas.each { record ->
                if (record) {
                    log.info("uowSpringCampaignCusumerData:${record}")
                    SpringCampaign springCampaign = dataConvertorService.toSpringCampaign(record)
                    if (springCampaign.customerId) {
                        def customer = [:]
                        def attr = [:]
                        if (springCampaign.time) {
                            attr.attr31 = springCampaign.time.toString()
                        }
                        if (springCampaign.cvr) {
                            attr.attr32 = springCampaign.cvr
                        }
                        customer.attr = attr
                        log.info("uowSpringCustomers:${customer}")
                        clApiService.updateCustomerInfo(springCampaign.customerId, customer)
                    } else {
                        log.error("UowSpringCampaignRecord:${record} GetCustomerIdFail")
                    }
                }
            }
        } catch (Exception e) {
            log.error("SpringCusumerException:${e.message}", e)
        }
    }
}
