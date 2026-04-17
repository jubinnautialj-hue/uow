package consumer.uow

import com.convertlab.kafka.KafkaConsumerManager
import com.convertlab.redis.LettuceRedisClient
import org.springframework.beans.factory.annotation.Value

class CdpIdentityLogConsumerService extends KafkaConsumerManager {

    @Value('${kafkaServer.bootstrap.servers}')
    String bootstrapServers

    @Value('${kafkaServer.cdpIdentityLog.topic}')
    String topic

    @Value('${kafkaServer.cdpIdentityLog.groupId}')
    String groupId

    @Value('${kafkaServer.cdpIdentityLog.numConsumers}')
    Integer numConsumers

    LettuceRedisClient idempotentRedis

    /**
     * cdmid,mobile,email,gcid,usid,copid,unionid
     * cb5786aa3f0700a1c19c8bddc5ebe70c@0,mobile_8615315932663
     * cb5786aa3f0700a1c19c8bddc5ebe70c@0,mobile_null
     * @param key
     * @param message
     */
    @Override
    void processKafkaMessage(String key, Map message) {
        message.get("identity").keySet().each { cdmid ->
            String[] identity = new String[7]
            identity[0] = cdmid
            message.get("identity").get(cdmid).each {
                if (it.idType == "mobilenumber") {
                    identity[1] = it.idValue
                } else if (it.idType == "email") {
                    identity[2] = it.idValue
                } else if (it.idType == "gcid") {
                    identity[3] = it.idValue
                } else if (it.idType == "usid") {
                    identity[4] = it.idValue
                } else if (it.idType == "copid") {
                    identity[5] = it.idValue
                } else if (it.idType == "unionid") {
                    identity[6] = it.idValue
                }
            }
            log.info("cdp_identity: ${message.type}: ${identity[0]}, mobile_${identity[1]}, email_${identity[2]}, gcid_${identity[3]}, usid_${identity[4]}, copid_${identity[5]}, unionid_${identity[6]}")
        }
    }
}
