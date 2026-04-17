package consumer.uow

import com.convertlab.kafka.KafkaConsumerManager
import com.convertlab.redis.LettuceRedisClient
import org.joda.time.DateTime
import org.springframework.beans.factory.annotation.Value

class AsyncCsvFileService extends KafkaConsumerManager {

    @Value('${kafkaServer.bootstrap.servers}')
    String bootstrapServers

    @Value('${kafkaServer.asyncCsvFile.topic}')
    String topic
    @Value('${kafkaServer.asyncCsvFile.groupId}')
    String groupId

    @Value('${kafkaServer.asyncCsvFile.numConsumers}')
    Integer numConsumers

    @Value('${rootDirectory.asyncVehicle}')
    String csvFilePath

    LettuceRedisClient idempotentRedis

    def fileWriteService

    /*
        车辆数据写入csv文件,搜索kafkaServer.asyncCsvFile.topic 查看发送的topic
    * */

    @Override
    void processKafkaMessage(String key, Map message) {
        log.info("list<String[]>(${message.data.size()}): ${message.data},segmentId: ${message.segmentId},pathname: ${message.pathname}")
        def pathname = message.pathname
        String fileName = "goods_uuid_mapping.csv";
        fileWriteService.writeCsv(message.data, pathname, fileName)
    }
}
