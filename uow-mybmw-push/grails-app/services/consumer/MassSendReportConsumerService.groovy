package consumer

import app.AppNotificationMassSend
import com.convertlab.kafka.KafkaConsumerManager
import grails.converters.JSON
import grails.gorm.transactions.Transactional
import groovy.util.logging.Slf4j
import org.springframework.beans.factory.annotation.Value
import redis.clients.jedis.Jedis

/**
 * Created by cc on 2020/5/29.
 */
@Slf4j
class MassSendReportConsumerService extends KafkaConsumerManager {

    @Value('${kafka.massSendReport.numConsumers}')
    Integer numConsumers
    @Value('${kafka.massSendReport.groupId}')
    String groupId
    @Value('${kafka.massSendReport.topic}')
    String topic
    @Value('${kafkaServer.bootstrap.servers}')
    String bootstrapServers

    static report_fetching_key = "mybmwpush:report:fetching"

    def redisService

    @Override
    void processKafkaMessage(String key, Map message) {
        log.info("[MassSendReport] receive message: ${message as JSON}")
        def fetching = false
        redisService.withRedis { Jedis jedis ->
            fetching = jedis.setnx(report_fetching_key, '1') == 0
            if (!fetching) {
                jedis.expire(report_fetching_key, 7200)
            }
        }

        if (fetching) {
            log.info("[MassSendReport] report fetching, skip!")
            return
        }

        fetchMassSendReport()

        redisService.withRedis { Jedis jedis ->
            jedis.del(report_fetching_key)
        }
    }

    def fetchMassSendReport() {
        log.info("[MassSendReport] todo, skip!")
    }
}
