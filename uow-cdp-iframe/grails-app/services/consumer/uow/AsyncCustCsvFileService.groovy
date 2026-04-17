package consumer.uow

import com.convertlab.kafka.KafkaConsumerManager
import com.convertlab.redis.LettuceRedisClient
import org.joda.time.DateTime
import org.springframework.beans.factory.annotation.Value

class AsyncCustCsvFileService extends KafkaConsumerManager {

    @Value('${kafkaServer.bootstrap.servers}')
    String bootstrapServers

    @Value('${kafkaServer.uowAsyncCsvFileCM.topic}')
    String topic
    @Value('${kafkaServer.uowAsyncCsvFileCM.groupId}')
    String groupId

    @Value('${kafkaServer.uowAsyncCsvFileCM.numConsumers}')
    Integer numConsumers

    LettuceRedisClient idempotentRedis

    def fileWriteService

    /*
        客户数据写入csv文件,搜索kafkaServer.asyncCsvFileCM.topic 查看发送的topic
    * */

    @Override
    void processKafkaMessage(String key, Map message) {
        log.info("cust_list<String[]>(${message.data.size()}): ${message.data},segmentId: ${message.segmentId},pathname: ${message.pathname}")
        def pathname = message.pathname
        String fileName = "goods_uuid_mapping.csv";
        fileWriteService.writeCsv(message.data, pathname, fileName)
    }
}
