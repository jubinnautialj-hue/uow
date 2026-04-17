package consumer;

import com.alibaba.fastjson.JSON;
import com.convertlab.constants.LogConstants;
import com.convertlab.kafka.*;
import com.convertlab.redis.LettuceRedisClient;
import com.convertlab.serializer.JacksonSerializer;
import com.convertlab.unit.EnableServiceUnit;
import com.convertlab.unit.SuMetaCache;
import com.google.common.util.concurrent.ThreadFactoryBuilder;
import org.apache.commons.lang3.StringUtils;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.common.TopicPartition;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.util.CollectionUtils;

import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

public abstract class ModalKafkaConsumerManager implements KafkaDispatcher {

    private static final Logger log = LoggerFactory.getLogger(ModalKafkaConsumerManager.class);

    protected abstract String getBootstrapServers();

    protected abstract String getTopic();

    protected abstract String getGroupId();

    protected abstract Integer getNumConsumers();

    @Value("${service.unit.key:}")
    protected String suKey;

    @Value("${kafka.disable:false}")
    protected boolean disableKafka;

    @Value("${service.unit.enable:true}")
    protected boolean suEnabled;

    @Value("${kafka.kerberos.enabled:false}")
    protected boolean kerberosEnabled;

    @Value("${kafka.login.method:}")
    protected String loginMethod;
    @Value("${kafka.login.config:}")
    protected String loginConfig;

    @Value("${kafka.topic.prefix:}")
    protected String topicPrefix;

    @Value("${kafka.prefix.groupId:}")
    protected String kafkaPrefixGroupId;

    private final List<ModalKafkaConsumerTemplate> consumers = new ArrayList<>();
    private final static int ONE_DAY_SECONDS = 24 * 3600;
    private boolean batchProcessing = false;
    private String maxPollRecords = "50";
    private Properties properties = null;
    private long pollTimeoutMs = 600;

    private ExecutorService executor;

    protected KafkaRecordParser recordParser;

    public LettuceRedisClient getIdempotentRedis() {
        return null;
    }

    protected ModalKafkaConsumerManager() {
        this.recordParser = new KafkaRecordParser(new JacksonSerializer<>());
    }
    protected ModalKafkaConsumerManager(boolean batchProcessing) {
        this(batchProcessing, 600);
    }
    protected ModalKafkaConsumerManager(boolean batchProcessing, long pollTimeoutMs) {
        this(batchProcessing, pollTimeoutMs, "100");
    }
    protected ModalKafkaConsumerManager(boolean batchProcessing, long pollTimeoutMs, String maxPollRecords) {
        this(batchProcessing, pollTimeoutMs, maxPollRecords, null);
    }
    protected ModalKafkaConsumerManager(boolean batchProcessing, long pollTimeoutMs, String maxPollRecords, Properties properties) {
        this.recordParser = new KafkaRecordParser(new JacksonSerializer<>());
        this.batchProcessing = batchProcessing;
        this.pollTimeoutMs = pollTimeoutMs;
        this.maxPollRecords = maxPollRecords;
        this.properties = properties;
    }

    protected void setConfig(KafkaConsumerManagerConfig config) {
        if (config == null) {
            return;
        }

        if (StringUtils.isNotBlank(config.getSuKey())) {
            suKey = config.getSuKey();
        }
        if (config.getDisableKafka() != null) {
            disableKafka = config.getDisableKafka();
        }
        if (config.getSuEnabled() != null) {
            suEnabled = config.getSuEnabled();
        }
        if (config.getKerberosEnabled() != null) {
            kerberosEnabled = config.getKerberosEnabled();
        }
        if (StringUtils.isNotBlank(config.getLoginMethod())) {
            loginMethod = config.getLoginMethod();
        }
        if (StringUtils.isNotBlank(config.getLoginConfig())) {
            loginConfig = config.getLoginConfig();
        }
        if (StringUtils.isNotBlank(config.getTopicPrefix())) {
            topicPrefix = config.getTopicPrefix();
        } else if (topicPrefix == null) {
            topicPrefix = "";
        }

        if (StringUtils.isNotBlank(config.getKafkaPrefixGroupId())) {
            kafkaPrefixGroupId = config.getKafkaPrefixGroupId();
        } else if (kafkaPrefixGroupId == null) {
            kafkaPrefixGroupId = "";
        }
    }


    protected Properties getProperties() {
        return properties;
    }

    protected void setProperties(Properties properties) {
        this.properties = properties;
    }

    public void start() {
        if (disableKafka)
            return;

        ThreadFactory namedThreadFactory = new ThreadFactoryBuilder()
                .setNameFormat(getGroupId() + "-thread-%d").build();
        executor = Executors.newFixedThreadPool(getNumConsumers(), namedThreadFactory);

        String _groupId = resolveGroupId(getGroupId());
        String _topic = resolveTopic();

        clearIdempotentFlag(_topic);

        Properties _properties = resolveProperties(_groupId);

        for (int i = 1; i <= getNumConsumers(); i++) {
            log.info("==== start {}/{} consumer {} idempotent {} ====", _groupId, _topic, i, getIdempotentRedis() != null);
            ModalKafkaConsumerTemplate consumer = new ModalKafkaConsumerTemplate(this, _topic,
                    pollTimeoutMs, _properties);

            consumers.add(consumer);
            executor.submit(consumer);
        }
    }

    public void shutdown() {
        if (disableKafka)
            return;

        for (ModalKafkaConsumerTemplate consumer : consumers) {
            consumer.shutdown();
        }
        executor.shutdown();
        try {
            executor.awaitTermination(5000, TimeUnit.MILLISECONDS);
        } catch (InterruptedException e) {
            log.warn("=== error occurred during shut down kafka consumer ===", e);
        }
    }

    private String resolveGroupId(String groupId) {
        if(!StringUtils.isBlank(kafkaPrefixGroupId)){
            groupId = String.format("%s_%s", kafkaPrefixGroupId , groupId);
        }
        if (suEnabled && !StringUtils.isBlank(suKey)) {
            return String.format("%s_%s", groupId, suKey);
        } else {
            return groupId;
        }
    }

    private String resolveTopic() {
        if (suEnabled) {
            String[] topics = StringUtils.split(getTopic(), "|");
            for (int ii = 0; ii < topics.length; ii++) {
                topics[ii] = String.format("%s%s", topicPrefix, topics[ii]);
            }

            for (int ii = 0; ii < topics.length; ii++) {
                // SU的Topic名需要经过加工。
                String topic_ = topics[ii];
                if (SuMetaCache.getSuTopicNames().contains(topic_)) {
                    // 本服务是SU服务
                    if (!StringUtils.isBlank(suKey)) {

                        if (!EnableServiceUnit.isDefaultServiceUnit(suKey)) {
                            topics[ii] = String.format("%s_%s", topic_, suKey);
                        }

                        // 本服务是非SU服务
                    } else {
                        topics[ii] = String.format("^%s(_su\\d+)?", topic_);
                    }
                }
            }
            return StringUtils.join(topics, '|');
        } else {
            return String.format("%s%s", topicPrefix, getTopic());
        }
    }

    private Properties resolveProperties(String groupId) {
        Properties props = new Properties();
        props.setProperty(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, getBootstrapServers());
        props.setProperty(ConsumerConfig.GROUP_ID_CONFIG, groupId);
        props.setProperty(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, "org.apache.kafka.common.serialization.StringDeserializer");
        props.setProperty(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, "org.apache.kafka.common.serialization.StringDeserializer");
        props.setProperty(ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG, "true");
        props.setProperty(ConsumerConfig.MAX_POLL_INTERVAL_MS_CONFIG, "3000000");
        props.setProperty(ConsumerConfig.MAX_POLL_RECORDS_CONFIG, maxPollRecords);
        if (batchProcessing) {
            props.put(ConsumerConfig.FETCH_MIN_BYTES_CONFIG, 1000 * 1024);
            props.put(ConsumerConfig.FETCH_MAX_WAIT_MS_CONFIG, 5 * 1000);
        }
        if (kerberosEnabled) {
            props.put("security.protocol", "SASL_PLAINTEXT");
            props.put("sasl.kerberos.service.name", "kafka");
            props.put("sasl.mechanism", "GSSAPI");
        }
        if (StringUtils.isNotBlank(loginConfig)) {
            System.setProperty("java.security.auth.login.config", loginConfig);
            if (StringUtils.equalsIgnoreCase(loginMethod, "plain")) {
                props.setProperty("security.protocol", "SASL_PLAINTEXT");
                props.setProperty("sasl.mechanism", "PLAIN");
            }
        }

        if (properties != null) {
            properties.forEach((key, value) -> props.setProperty(String.valueOf(key), String.valueOf(value)));
        }
        return props;
    }

    /**
     * Called by ModalKafkaConsumerTemplate, can be overrided by subclasses
     * @param records
     */
    @Override
    public void dispatch(ConsumerRecords<String, String> records) {
        records = this.idempotent(records);
        List<MessageRecord> messages = recordParser.parse(records);
        log.info("dispatch messages length:"+ messages.size() + ". msg:"+JSON.toJSONString(messages));
        if (batchProcessing) {
            this.processBatchMessages(messages);
        } else {
            messages.forEach(this::processSingleMessage);
        }
    }

    public void processKafkaMessage(String key, Map message) {
        // the default implementation do nothing
    }

    protected void processSingleMessage(MessageRecord record) {
        String oldUpstream = MDC.get(LogConstants.X_UPSTREAM);
        String oldRequestId = MDC.get(LogConstants.X_REQUEST_ID);
        String oldTenantId = MDC.get(LogConstants.X_TENANT_ID);
        String oldUserId = MDC.get(LogConstants.X_USER_ID);
        String oldUserName = MDC.get(LogConstants.X_USER_NAME);
        String oldUserDept = MDC.get(LogConstants.X_USER_DEPT);

        try {
            if (record.getValue() == null) {
                return;
            }

            Map message = record.getValue();

            MDC.put(LogConstants.X_UPSTREAM, String.valueOf(message.get("upstream")));
            MDC.put(LogConstants.X_TENANT_ID, String.valueOf(message.get("tenantId")));
            MDC.put(LogConstants.X_REQUEST_ID, message.get("requestId") != null ?
                    String.valueOf(message.get("requestId")) :
                    String.valueOf(System.nanoTime()));
            MDC.put(LogConstants.X_USER_ID, String.valueOf(message.get(LogConstants.X_USER_ID)));
            MDC.put(LogConstants.X_USER_NAME, String.valueOf(message.get(LogConstants.X_USER_NAME)));
            MDC.put(LogConstants.X_USER_DEPT, String.valueOf(message.get(LogConstants.X_USER_DEPT)));

            this.processKafkaMessage(record.getKey(), message);
        } catch (Exception e) {
            log.error("=== error occurred during processing kafka message", e);
        } finally {
            MDC.put(LogConstants.X_UPSTREAM, oldUpstream);
            MDC.put(LogConstants.X_REQUEST_ID, oldRequestId);
            MDC.put(LogConstants.X_TENANT_ID, oldTenantId);
            MDC.put(LogConstants.X_USER_ID, oldUserId);
            MDC.put(LogConstants.X_USER_NAME, oldUserName);
            MDC.put(LogConstants.X_USER_DEPT, oldUserDept);
        }
    }

    @SuppressWarnings("unchecked")
    protected void processBatchMessages(List<MessageRecord> records) {
        /*Map<String, List> shuffle = new HashMap<>();

        String oldTenantId = MDC.get(LogConstants.X_TENANT_ID);
        String oldUpstream = MDC.get(LogConstants.X_UPSTREAM);
        String oldRequestId = MDC.get(LogConstants.X_REQUEST_ID);
        String oldUserId = MDC.get(LogConstants.X_USER_ID);
        String oldUserName = MDC.get(LogConstants.X_USER_NAME);
        String oldUserDept = MDC.get(LogConstants.X_USER_DEPT);

        try {
            Object tenantId = null;
            Set<String> requestIds = new LinkedHashSet<>();

            for (MessageRecord record : records) {
                if (record.getValue() == null) {
                    continue;
                }

                Map message = record.getValue();

                if (tenantId == null) {
                    tenantId = message.get("tenantId");
                    MDC.put(LogConstants.X_TENANT_ID, String.valueOf(tenantId));
                    MDC.put(LogConstants.X_UPSTREAM, String.valueOf(message.get("upstream")));
                    MDC.put(LogConstants.X_USER_ID, String.valueOf(message.get(LogConstants.X_USER_ID)));
                    MDC.put(LogConstants.X_USER_NAME, String.valueOf(message.get(LogConstants.X_USER_NAME)));
                    MDC.put(LogConstants.X_USER_DEPT, String.valueOf(message.get(LogConstants.X_USER_DEPT)));
                }

                Object requestId = message.get("requestId");
                if (requestId != null && requestIds.size() < 5) {
                    requestIds.addAll(Arrays.asList(StringUtils.split(String.valueOf(requestId), ",")));
                }

                shuffle.computeIfAbsent(record.getKey(), k -> new ArrayList());

                shuffle.get(record.getKey()).add(message);
            }

            if (!CollectionUtils.isEmpty(shuffle)) {

                if (requestIds.isEmpty()) {
                    requestIds.add(String.valueOf(System.nanoTime()));
                }

                String x_request_id = String.join(",", requestIds);
                MDC.put(LogConstants.X_REQUEST_ID, x_request_id);

                this.processKafkaMessage(null, shuffle);
            }

        } catch (Exception e) {
            log.error("=== error occurred during processing kafka message", e);
        } finally {
            MDC.put(LogConstants.X_UPSTREAM, oldUpstream);
            MDC.put(LogConstants.X_TENANT_ID, oldTenantId);
            MDC.put(LogConstants.X_REQUEST_ID, oldRequestId);
            MDC.put(LogConstants.X_USER_ID, oldUserId);
            MDC.put(LogConstants.X_USER_NAME, oldUserName);
            MDC.put(LogConstants.X_USER_DEPT, oldUserDept);
        }*/
    }

    public final ConsumerRecords<String, String> idempotent(ConsumerRecords<String, String> consumerRecords) {
        LettuceRedisClient redisClient = getIdempotentRedis();
        if (redisClient == null) {
            return consumerRecords;
        }

        Set<String> topics = consumerRecords
                .partitions()
                .stream()
                .map(TopicPartition::topic)
                .collect(Collectors.toSet());

        Map<String, Map<String, String>> topicsOffsetInfo = getTopicsOffsetInfo(redisClient, topics);
        Map<TopicPartition, List<ConsumerRecord<String, String>>> allNewRecords = new HashMap<>();
        Map<String, Map<String, String>> changedTopicsOffsetInfo = new HashMap<>();

        consumerRecords.partitions().forEach(partition -> {
            String topic = partition.topic();
            String partitionIndex = String.valueOf(partition.partition());
            String offset = topicsOffsetInfo.get(topic).get(partitionIndex);
            List<ConsumerRecord<String, String>> partitionRecords = consumerRecords.records(partition);

            List<ConsumerRecord<String, String>> newRecords = partitionRecords.stream()
                    .filter(record -> offset == null || record.offset() > Long.valueOf(offset))
                    .collect(Collectors.toList());

            if (!newRecords.isEmpty()) {
                allNewRecords.put(partition, newRecords);
                Map<String, String> changedOffsetInfo = changedTopicsOffsetInfo.computeIfAbsent(topic, k -> new HashMap<>());
                changedOffsetInfo.put(partitionIndex, String.valueOf(newRecords.get(newRecords.size() - 1).offset()));
            }

            if (newRecords.size() != partitionRecords.size()) {
                log.warn("=== rebalance occurred on topic {} groupId {} partition {} offset in redis {} but first offset in records {} ===",
                        topic, getGroupId(), partitionIndex, offset, partitionRecords.get(0).offset());
            }

        });
        if (!allNewRecords.isEmpty()) {
            updateTopicsOffsetInfo(redisClient, changedTopicsOffsetInfo);
        }
        return new ConsumerRecords<>(allNewRecords);
    }


    @SuppressWarnings("unchecked")
    private void updateTopicsOffsetInfo(LettuceRedisClient redisClient, Map<String, Map<String, String>> changedTopicsOffsetInfo) {
        redisClient.withConnection(redis ->
                changedTopicsOffsetInfo.forEach((topic, offsetInfo) -> {
                    String key = getRedisKey(topic);
                    redis.sync().hmset(key, offsetInfo);
                    redis.sync().expire(key, ONE_DAY_SECONDS);
                })
        );
    }

    @SuppressWarnings("unchecked")
    private Map<String, Map<String, String>> getTopicsOffsetInfo(LettuceRedisClient redisClient, Set<String> topics) {
        Map<String, Map<String, String>> topicsOffsetInfo = new HashMap<>();
        redisClient.withConnection(redis ->
                topics.forEach(topic -> {
                    Map<String, String> offsetInfo = (Map<String, String>) redis.sync().hgetall(getRedisKey(topic));
                    topicsOffsetInfo.put(topic, offsetInfo);
                })
        );

        return topicsOffsetInfo;
    }

    private String getRedisKey(String topic) {
        return "offset_info_" + topic + "_" + getGroupId();
    }

    private void clearIdempotentFlag(String topics) {
        if (getIdempotentRedis() != null) {
            getIdempotentRedis().withConnection(redis ->
                    Arrays.stream(StringUtils.split(topics, "|")).forEach(topic -> {
                        String key = getRedisKey(topic);
                        redis.sync().del(key);
                    })

            );
        }
    }
}
