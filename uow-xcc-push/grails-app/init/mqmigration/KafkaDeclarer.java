package mqmigration;

import com.convertlab.cd.redis.RedisService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.kafka.clients.admin.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.io.InputStream;
import java.util.*;
import java.util.concurrent.ExecutionException;
import java.util.stream.Collectors;

/**
 * Created by cc on 2020/5/20.
 */
@Component
public class KafkaDeclarer {

    private final Logger log = LoggerFactory.getLogger(KafkaDeclarer.class);

    @Value("${kafkaServer.bootstrap.servers:127.0.0.1:9092}")
    String kafkaServers;

    @Value("${kafkaServer.defaultReplications:1}")
    Short defaultReplications;

    @Value("${kafkaServer.topicDeclarationFile:/kafka/topics.json}")
    String kafkaTopicDeclarationFile;

    @Autowired
    Environment env;

    @Autowired
    RedisService redisService;

    @Autowired
    SchemaValidator<KafkaTopic> topicValidator;

    @PostConstruct
    public void run() throws Exception {
        log.info("=== KafkaDeclarer started");

        ObjectMapper objectMapper = new ObjectMapper();

        KafkaTopic[] topics;
        try (
                InputStream stream = getClass().getResourceAsStream(kafkaTopicDeclarationFile);
        ) {
            topics = objectMapper.readValue(stream, KafkaTopic[].class);
        }

        topicValidator.validate(topics);

        log.info("all topics: {}", Arrays.stream(topics).map(KafkaTopic::getName).collect(Collectors.toList()));

        Properties props = new Properties();
        props.put(AdminClientConfig.BOOTSTRAP_SERVERS_CONFIG, kafkaServers);

        try (AdminClient client = AdminClient.create(props)) {
            ListTopicsOptions options = new ListTopicsOptions();
            options.listInternal(false);

            ListTopicsResult existingTopics = client.listTopics(options);
            Set<String> existingTopicNames = existingTopics.names().get();

            Set<String> topicNameSet = new HashSet<>();

            for (KafkaTopic topic : topics) {
                createOrChangeTopics(client, existingTopicNames, topic.getName(), topic);
                topicNameSet.add(topic.getName());
            }

            redisService.withRedis(jedis -> {
                jedis.del("created_by_mqmigration");
                jedis.sadd("created_by_mqmigration", topicNameSet.toArray(new String[0]));
            });
        }

        log.info("=== KafkaDeclarer finished");
    }

    /**
     * 创建或者修改Topic。
     *
     * @param client             AdminClient
     * @param existingTopicNames 已经存在的Kafka
     * @param topicName          Topic名
     * @param topic              Topic信息
     */
    private void createOrChangeTopics(AdminClient client, Set<String> existingTopicNames, String topicName, KafkaTopic topic) throws ExecutionException, InterruptedException {
        // Broker中Topic已经存在。
        if (existingTopicNames.contains(topicName)) {
            log.info("topic with name({}) already exists.", topicName);
            changePartitions(client, topicName, topic);

            // Broker中Topic不存在。
        } else {
            int partitions = topic.getPartitions();
            NewTopic newTopic = new NewTopic(
                    topicName,
                    partitions,
                    topic.getReplications() != null ? topic.getReplications() : defaultReplications);

            CreateTopicsResult ret = client.createTopics(Collections.singletonList(newTopic));
            ret.all().get();
        }
    }

    /**
     * 从Broker中获得指定Topic的partition信息，与topics.json中不一致时修改配置。
     *
     * @param client    AdminClient
     * @param topicName Topic名
     * @param topic     Topic信息
     */
    private void changePartitions(AdminClient client, String topicName, KafkaTopic topic) throws ExecutionException, InterruptedException {
        DescribeTopicsResult ret = client.describeTopics(Collections.singletonList(topicName));
        Map<String, TopicDescription> topicDescriptionMap = ret.all().get();

        TopicDescription topicDescription = topicDescriptionMap.get(topicName);
        int partitionCount = topicDescription.partitions().size();

        log.info("partitions of topic {}: on broker = {}, on mqmigration = {}", topicName, partitionCount, topic.getPartitions());

        // mqmigration中设置的partitions值比broker中的实际值小，无法减少partitions数。
        if (topic.getPartitions() < partitionCount) {
            log.warn("specified partition count({}) of topic({}) is less than setting value({}), can not alter partition.", topic.getPartitions(), topicName, partitionCount);
        } else if (topic.getPartitions() > partitionCount) {

            Map<String, NewPartitions> newPartitions = new HashMap<>();
            newPartitions.put(topicName, NewPartitions.increaseTo(topic.getPartitions()));
            client.createPartitions(newPartitions);

            log.info("partitions of topic {} has been changed, {} -> {}.", topicName, partitionCount, topic.getPartitions());
        }
    }

}
