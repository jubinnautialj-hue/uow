package consumer.cdp

import constants.RedisKeys
import grails.converters.JSON
import groovy.json.JsonSlurper
import org.springframework.beans.factory.annotation.Value

class UowCdmIdChangeService extends CdpKafkaConsumerManager {

    @Value('${cdpKafkaServer.bootstrap.servers}')
    String bootstrapServers

    @Value('${cdpKafka.uowCdmIdChange.topic}')
    String topic

    @Value('${cdpKafka.uowCdmIdChange.groupId}')
    String groupId

    @Value('${cdpKafka.uowCdmIdChange.numConsumers}')
    Integer numConsumers

    @Value('${kafkaServer.uowCdmIdChange.topic}')
    String uowCdmIdChangeTopic

    @Value('${kafkaServer.uowCdmIdDelete.topic}')
    String uowCdmIdDeleteTopic

    def kafkaProducerService

    def jedisService


    @Override
    void processKafkaMessage(Object records) {
        records.eachWithIndex { record, i ->
            if (record.value()) {
                try {
                    def message = new JsonSlurper().parseText(record.value()) as Map
                    log.info("[UowCdmIdChange] ${message as JSON}")

                    if (message.dataIdentify) {
                        if (message.dataIdentify == "startBoundry" && message.messageType == "cdm") {
                            jedisService.redisSetKeyAsNow(RedisKeys.IdIncrementalReceiptTime, 3 * 3600)
                        } else if (message.dataIdentify == "startBoundry" && message.messageType == "attri") {
                            jedisService.redisSetKeyAsNow(RedisKeys.AttrIncrementalReceiptTime, 3 * 3600)
                        } else if (message.dataIdentify == "endBoundry" && message.messageType == "cdm") {
                            jedisService.redisSetKeyAsNow(RedisKeys.IdIncrementalConsumptionTime, 3 * 3600)
                        } else if (message.dataIdentify == "endBoundry" && message.messageType == "attri") {
                            jedisService.redisSetKeyAsNow(RedisKeys.AttrIncrementalConsumptionTime, 3 * 3600)
                        }
                    }


                    if (message.profileType == "CUSTOMER") {
                        if (message.sourceType == "cdm") {
                            jedisService.redisIncrByKey(RedisKeys.IdIncrementalReceived)
                        } else if (message.sourceType == "attri") {
                            jedisService.redisIncrByKey(RedisKeys.AttrIncrementalReceived)
                        }
                        if (message.opType == "delete") {
                            log.info("[UowCdmIdChange] delete cid: ${message.cdmid}")
                            kafkaProducerService.send(uowCdmIdDeleteTopic, UUID.randomUUID(), [data: message.cdmid])
                        } else if (message.opType == "upsert" || message.opType == "") {
                            kafkaProducerService.send(uowCdmIdChangeTopic, UUID.randomUUID(), [data: message.cdmid, sourceType: message.sourceType])
                        }
                    }
                } catch (Exception e) {
                    log.error("[UowCdmIdChange] error ${record.value()}", e)
                }
            }
        }
    }
}
