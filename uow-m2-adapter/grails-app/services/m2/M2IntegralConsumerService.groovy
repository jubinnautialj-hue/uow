package m2

import common.TimeUtils
import constants.Constants
import groovy.json.JsonSlurper
import org.apache.kafka.clients.CommonClientConfigs
import org.apache.kafka.clients.consumer.ConsumerConfig
import org.apache.kafka.clients.consumer.KafkaConsumer
import org.apache.kafka.common.config.SaslConfigs
import org.apache.kafka.common.config.SslConfigs
import org.joda.time.DateTime
import org.joda.time.format.DateTimeFormat
import org.springframework.beans.factory.annotation.Value
import grails.converters.JSON

import java.text.SimpleDateFormat

/**
 * Anniversary
 */
class M2IntegralConsumerService extends CdpKafkaConsumerManager {
    @Value('${m2KafkaServer.bootstrap.readServers}')
    String bootstrapServers

    @Value('${m2KafkaServer.bootstrap.truststoreJks}')
    String jks

    @Value('${m2KafkaServer.membership_credit_result.topic}')
    String topic

    @Value('${m2KafkaServer.membership_credit_result.groupId}')
    String groupId

    def clApiService
    @Override
    void init() {
        try {
            log.info("consumerInitBootstrapServers:${bootstrapServers}  groupId:${groupId}  topic:${topic} jks:${jks}")
            Properties props = new Properties();
            props.setProperty("bootstrap.servers", bootstrapServers);
            props.setProperty("group.id", groupId);
            props.setProperty("enable.auto.commit", Constants.CONSUMER_ENABLE_AUTO_COMMIT);
            props.setProperty("auto.commit.interval.ms", Constants.CONSUMER_AUTO_COMMIT_INTERVAL_MS);
            props.setProperty("auto.offset.reset", "earliest");
            props.setProperty("session.timeout.ms", Constants.CONSUMER_SESSION_TIMEOUT_MS);
            props.setProperty(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, "org.apache.kafka.common.serialization.StringDeserializer");
            props.setProperty(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, "org.apache.kafka.common.serialization.StringDeserializer");

     /*       props.setProperty("sasl.jaas.config","org.apache.kafka.common.security.plain.PlainLoginModule required serviceName=\"kafka\" username=\""+saslUserName+"\" password=\""+saslPwd+"\";");
            props.setProperty(SslConfigs.SSL_TRUSTSTORE_LOCATION_CONFIG, jks);
            props.setProperty(SslConfigs.SSL_TRUSTSTORE_PASSWORD_CONFIG, "KafkaOnsClient");
            props.setProperty("security.protocol", "SASL_SSL");
            props.setProperty("sasl.mechanism", "PLAIN");
            props.setProperty("ssl.endpoint.identification.algorithm", "");
            log.info("consumerProps: ${props as JSON}")*/
/*
            //设置SSL根证书的路径，请记得将XXX修改为自己的路径
            //与sasl路径类似，该文件也不能被打包到jar中
            props.setProperty(SslConfigs.SSL_TRUSTSTORE_LOCATION_CONFIG,  jks);
            //根证书store的密码，保持不变
            props.setProperty(SslConfigs.SSL_TRUSTSTORE_PASSWORD_CONFIG, "KafkaOnsClient");
            //接入协议，目前支持使用SASL_SSL协议接入
            props.setProperty(CommonClientConfigs.SECURITY_PROTOCOL_CONFIG, "SASL_SSL");
            //SASL鉴权方式，保持不变
            props.setProperty(SaslConfigs.SASL_MECHANISM, "PLAIN");
            //设置单次拉取的量，走公网访问时，该参数会有较大影响
            props.setProperty(ConsumerConfig.MAX_PARTITION_FETCH_BYTES_CONFIG, 32000);
            props.setProperty(ConsumerConfig.FETCH_MAX_BYTES_CONFIG, 32000);
            //每次poll的最大数量
            //注意该值不要改得太大，如果poll太多数据，而不能在下次poll之前消费完，则会触发一次负载均衡，产生卡顿
            props.setProperty(ConsumerConfig.MAX_POLL_RECORDS_CONFIG, 30);
            //hostname校验改成空
            props.setProperty(SslConfigs.SSL_ENDPOINT_IDENTIFICATION_ALGORITHM_CONFIG, "");*/
            List<String> list = new ArrayList<String>();
            list.add(topic)
            KafkaConsumer<String, String> consumer = new KafkaConsumer<String, String>(props);
            consumer.subscribe(list)
            /*consumer.assign(Arrays.asList(new TopicPartition(annTopic, 0)));
                //不改变当前offset，指定从这个topic和partition的开始位置获取。
                 consumer.seekToBeginning(Arrays.asList(new TopicPartition(annTopic, 0)));*/
            while (true) {
                def records = consumer.poll(Constants.CONSUMER_POLL_TIME_OUT);
                processKafkaMessage(records)

            }
        } catch (Exception e) {
            log.error("consumerException:" + e.getMessage())
        }
    }

    @Override
    void processKafkaMessage(Object records) throws Exception {
        List<String[]> data = new ArrayList<String[]>();
        records.eachWithIndex { record, i ->
            if (record.value()) {
                data.add(record.value())
                def  lineRecord=record.value()
                log.info("lineRecord:${lineRecord} ")
                def parser = new JsonSlurper()
                def jsonObj = parser.parseText(lineRecord)
                def eventDate="";
                if(jsonObj.eventDate){
                    SimpleDateFormat format =  new SimpleDateFormat("yyyy-MM-dd HH:mm:ss"); //设置格式
                    String timeText=format.format(jsonObj.eventDate);
                    eventDate=DateTime.parse(timeText, DateTimeFormat.forPattern("yyyy-MM-dd HH:mm:ss")).plusHours(-8).plusSeconds(2).toString()
                }
                def  eventMap=["externalIdGenerator":"md5",identityType:"c_cdmid",event:"c_memberjoy_result",identityValue:String.valueOf(jsonObj.cdmId),
                               date:eventDate,c_copId:String.valueOf(jsonObj.copId),c_eventGroup:jsonObj.eventGroup,c_eventType:jsonObj.eventType,
                               c_eventCondi:jsonObj.eventCondi,c_code:jsonObj.code,c_msg:jsonObj.msg,c_result:jsonObj.result,c_startValue:jsonObj.startValue,c_endValue:jsonObj.endValue,c_changeValue:jsonObj.changeValue]
                def eventResult = clApiService.pushCustomerEvent(eventMap)
                log.info(" integralResultEventMap:${eventMap as JSON} integralResultEventResult:${eventResult as JSON}")
            }
        }
        def recordSize = records.size()
        def dataSize = data.size();
        log.info("recordsSize:${recordSize} dataSize:${dataSize}")
    }

}
