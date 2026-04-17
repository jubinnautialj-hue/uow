package uow.email.adapter.service.consumer;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import uow.email.adapter.config.Constants;
import uow.email.adapter.domain.UeaTemplate;
import uow.email.adapter.dto.BatchSendRequest;
import uow.email.adapter.dto.ReportEvent;
import uow.email.adapter.service.ReportService;
import uow.email.adapter.service.TemplateService;
import uow.email.adapter.service.email.EmailService;
import uow.email.adapter.service.email.Mail;
import uow.email.adapter.service.email.SendContext;
import uow.email.adapter.service.email.SendResult;
import uow.email.adapter.util.*;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @Author jitao
 * @create 2021/12/22 12:01
 */

@Component
public class BatchSendConsumer extends AbstractConsumer {
    private final Logger logger = LoggerFactory.getLogger(this.getClass());
    private final ObjectMapper objectMapper;
    private final TemplateService templateService;
    private final EmailService emailService;
    private final ReportService reportService;

    public BatchSendConsumer(ObjectMapper objectMapper,
                             StringRedisTemplate redisTemplate,
                             TemplateService templateService,
                             EmailService emailService,
                             ReportService reportService) {
        super(redisTemplate);

        this.objectMapper = objectMapper;
        this.templateService = templateService;
        this.emailService = emailService;
        this.reportService = reportService;
    }

    @KafkaListener(topics = "${kafka.batchSend.topic}",
            groupId = "${kafka.batchSend.groupId}",
            concurrency = "${kafka.batchSend.concurrency}",
            properties = {"max.poll.records=${kafka.batchSend.maxPollRecords}"})
    public void onMessage(ConsumerRecord<String, String> consumerRecord) {
        logger.info("{} received record: partition={}, leaderEpoch={}, offset={}, {}={}, key={}, headers={}, valueSize={}",
                consumerRecord.topic(),
                consumerRecord.partition(),
                consumerRecord.leaderEpoch(),
                consumerRecord.offset(),
                consumerRecord.timestampType(),
                consumerRecord.timestamp(),
                consumerRecord.key(),
                consumerRecord.headers(),
                consumerRecord.serializedValueSize());

        if (!checkIdempotenceByConsumerRecord("BatchSendConsumer", consumerRecord)) {
            return;
        }

        Optional<BatchSendRequest> requestOpt = parse(consumerRecord.value());
        if (!requestOpt.isPresent()) {
            return;
        }

        BatchSendRequest request = requestOpt.get();
        // for logging
        MDC.put(Constants.X_REQUEST_ID, request.getRequestId());
        logger.info("BatchSendRequest: {}", request);

        int tenantId = request.getTenantId();

        // 检查 template 是否存在
        Optional<UeaTemplate> templateOpt = templateService.getFromCache(tenantId, request.getTemplateId());
        if (!templateOpt.isPresent()) {
            logger.warn("no template found with templateId: {}", request.getTemplateId());

            return;
        }

        UeaTemplate template = templateOpt.get();
        String fromEmail = String.format("%s@%s", template.getFromName(), request.getDomain());

        List<String> replyTo;
        if (StringUtils.isNullOrEmpty(template.getReplyTo())) {
            replyTo = Collections.emptyList();
        } else {
            String[] replyToArray = template.getReplyTo().split(",", -1);
            replyTo = Arrays.stream(replyToArray)
                    .map(String::trim)
                    .collect(Collectors.toList());
        }

        List<Mail> mails = request.getData().stream()
                .map(customer -> createMail(template, request.getBatchId(), customer))
                .filter(Optional::isPresent)
                .map(Optional::get)
                .collect(Collectors.toList());

        SendContext ctx = new SendContext(request.getCampaignUuid(),
                request.getBatchId(),
                template.getEmailType(),
                fromEmail,
                template.getAliasName(),
                replyTo,
                mails);
        SendResult result = emailService.send(ctx);

        logger.info("SendResult: {}", result);

        if (result == null) {
            return;
        }

        // report
        report(request.getBatchId(), result);

        // for logging
        MDC.remove(Constants.X_REQUEST_ID);
    }

    private Optional<Mail> createMail(UeaTemplate template, String batchId, Map<String, Object> customer) {
        String uniqueId = String.format("%s%s-%s", Constants.UNIQUE_MSG_ID_PREFIX, batchId, IdUtils.uuid());

        String toEmail = StringUtils.toString(customer.getOrDefault("_audienceId", null), false);
        if (StringUtils.isNullOrEmpty(toEmail)) {
            return Optional.empty();
        }

        Map<String, Object> newModel = processModel(customer);
        Optional<String> subjectOpt = TemplateUtils.render(template.getSubject(), newModel);
        Optional<String> contentOpt = TemplateUtils.render(template.getTemplateContent(), newModel);

        if (!subjectOpt.isPresent() || !contentOpt.isPresent()) {
            return Optional.empty();
        }

        return Optional.of(new Mail(uniqueId, toEmail, subjectOpt.get(), contentOpt.get()));
    }

    private void report(String batchId, SendResult result) {
        if (!result.getSentMails().isEmpty()) {
            List<ReportEvent> reports = result.getSentMails().stream()
                    .map(m -> convertToEvent("email_requested", batchId, m))
                    .filter(Optional::isPresent)
                    .map(Optional::get)
                    .collect(Collectors.toList());

            reportService.sendReportsToKafka(reports);
        }

        if (!result.getInvalidMails().isEmpty()) {
            List<ReportEvent> reports = result.getInvalidMails().stream()
                    .map(m -> convertToEvent("email_invalid", batchId, m))
                    .filter(Optional::isPresent)
                    .map(Optional::get)
                    .collect(Collectors.toList());

            reportService.sendReportsToKafka(reports);
        }
    }

    private Optional<ReportEvent> convertToEvent(String eventType, String batchId, Mail mail) {
        ReportEvent event = new ReportEvent();
        event.setEvent(eventType);
        event.setAudienceId(mail.getToEmail());
        event.setBatchId(batchId);
        event.setReceiver(mail.getToEmail());
        event.setReceiveDate(TimeUtils.simpleStr(LocalDateTime.now()));
        event.setErrorMessage(getEventDefaultMessage(eventType));

        return Optional.of(event);
    }

    private String getEventDefaultMessage(String eventType) {
        if ("email_requested".equals(eventType)) {
            return "已发送";
        } else if ("email_invalid".equals(eventType)) {
            return "发送失败";
        } else {
            return "未知";
        }
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> processModel(Map<String, Object> model) {
        if (model == null || model.isEmpty()) {
            return model;
        }

        Map<String, Object> newMap = new HashMap<>();
        // 一些兼容性处理，预置可能为空又被引用的对象
        newMap.put("attr", new HashMap<String, Object>());
        newMap.put("event", new HashMap<String, Object>());

        model.forEach((rootKey, value) -> {
            int index = rootKey.indexOf(".");
            if (index < 0) {
                newMap.put(rootKey, NumberUtils.strNumber(value));

                return;
            }

            if (index == 0) {
                logger.warn("Bad model key: {}", rootKey);

                return;
            }

            Map<String, Object> curMap = newMap;
            String curKey = rootKey;

            while (index > 0) {
                String key = curKey.substring(0, index);
                Object obj = curMap.getOrDefault(key, null);
                Map<String, Object> map;
                if (obj == null) {
                    map = new HashMap<>();
                    curMap.put(key, map);
                } else {
                    map = (Map<String, Object>) obj;
                }

                curMap = map;
                curKey = curKey.substring(index + 1);
                index = curKey.indexOf(".");
            }

            curMap.put(curKey, NumberUtils.strNumber(value));
        });

        return newMap;
    }

    private Optional<BatchSendRequest> parse(String message) {
        try {
            return Optional.of(objectMapper.readValue(message, BatchSendRequest.class));
        } catch (JsonProcessingException e) {
            logger.warn("JsonProcessingException: ", e);

            return Optional.empty();
        }
    }
}
