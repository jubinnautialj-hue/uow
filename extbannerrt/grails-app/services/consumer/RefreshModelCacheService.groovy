package consumer

import com.convertlab.kafka.BroadcastKafkaConsumer
import grails.converters.JSON
import org.springframework.beans.factory.annotation.Value

class RefreshModelCacheService extends BroadcastKafkaConsumer {

    @Value('${kafkaServer.bootstrap.servers}')
    String bootstrapServers
    @Value('${kafka.refreshModelCache.topic}')
    String topic

    def modelService

    @Override
    void processKafkaMessage(String key, Map message) {
        log.info("received message from extbanner_refresh_model: ${message as JSON}.")

        modelService.invalidateCache(message.bannerKey)
    }

}
