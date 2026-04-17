package uow

import com.convertlab.cd.kafka.KafkaConsumerManager
import grails.converters.JSON
import org.joda.time.DateTime
import org.joda.time.format.DateTimeFormat
import org.springframework.beans.factory.annotation.Value

class IntegralDataService extends KafkaConsumerManager {

    @Value('${kafkaServer.bootstrap.servers}')
    String bootstrapServers

    @Value('${kafkaServer.integral.topic}')
    String topic

    @Value('${kafkaServer.integral.groupId}')
    String groupId

    @Value('${kafkaServer.integral.numConsumers}')
    Integer numConsumers

    def redisService
    def clApiService
    def m2KafkaProducerService
    @Override
    void processKafkaMessage(String key, Map message) {
        def datas = message.datas
        /*if (datas instanceof Map) {
            datas = [message.datas]
        }*/
        def  dateStr=DateTime.now().toString("yyyy-MM-dd HH:mm:ss");
        def  eventDate=DateTime.parse(dateStr, DateTimeFormat.forPattern("yyyy-MM-dd HH:mm:ss")).toString()
        def  eventMap=["externalIdGenerator":"md5",identityType:"c_cdmid",event:"c_memberjoy_send",identityValue:String.valueOf(datas.cdmId),
                       date:eventDate,c_copId:String.valueOf(datas.copId),c_eventGroup:datas.eventGroup,c_eventType:datas.eventType,
                       c_eventCondi:datas.eventCondi,c_eventDate:eventDate]
        def eventResult = clApiService.pushCustomerEvent(eventMap)
        log.info(" integralSendEventMap:${eventMap as JSON} integralSendEventResult:${eventResult as JSON}")
        m2KafkaProducerService.send(UUID.randomUUID(),datas)
    }
}
