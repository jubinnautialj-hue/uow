package uow.email.adapter.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import uow.email.adapter.config.Constants;
import uow.email.adapter.dto.ReportEvent;
import uow.email.adapter.dto.WebhookEvent;
import uow.email.adapter.util.ListUtils;
import uow.email.adapter.util.NumberUtils;
import uow.email.adapter.util.StringUtils;
import uow.email.adapter.util.TimeUtils;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @Author jitao
 * @create 2021/12/21 14:04
 */

@Service
public class WebhookService {
    private final Logger logger = LoggerFactory.getLogger(this.getClass());
    private final Map<Integer, String> reasonMessages = new HashMap<>();
    private final ReportService reportService;

    {
        reasonMessages.put(100, "硬退：本次投递过程中投递失败，原因是因为该地址是无效地址");
        reasonMessages.put(101, "软退：本次投递过程中投递失败，原因是接收方服务器无法链接成功或者拒信（邮箱已满，或者设置了黑名单，或者判定为垃圾邮件");
        reasonMessages.put(110, "硬退过滤：历史上判定为无效地址而过滤");
        reasonMessages.put(111, "发送策略过滤：比如使用了新版活跃度策略，按照策略要求被过滤的用户");
        reasonMessages.put(112, "过期：在有效期内未能投递完毕");
        reasonMessages.put(114, "缺少必要数据过滤：比如模板中存在临时标签，但却没有将某个/某些联系人对应的标签值传过来，这些人就不会发送");
        reasonMessages.put(210, "退订过滤：历史上判定为退订用户而过滤");
    }

    public WebhookService(ReportService reportService) {
        this.reportService = reportService;
    }

    public void process(List<WebhookEvent> webhookEvents) {
        List<ReportEvent> reports = webhookEvents.stream()
                .map(this::convertToEvent)
                .filter(Optional::isPresent)
                .map(Optional::get)
                .collect(Collectors.toList());

        ListUtils.batch(reports, 100, reportService::sendReportsToKafka);

        logger.info("WebhookEvents processed: {}", webhookEvents.size());
    }

    private Optional<ReportEvent> convertToEvent(WebhookEvent webhookEvent) {
        if (StringUtils.isNullOrEmpty(webhookEvent.getUniqueMsgID())
                || !webhookEvent.getUniqueMsgID().startsWith(Constants.UNIQUE_MSG_ID_PREFIX)) {
            logger.info("Not a uea UniqueMsgID. webhookEvent={}", webhookEvent);

            return Optional.empty();
        }

        String eventType;
        switch (webhookEvent.getEventCode()) {
            case Dropped:
            case Bounced:
                eventType = "email_invalid";
                break;
            case Delivered:
                eventType = "email_delivered";
                break;
            case Opened:
                eventType = "email_opened";
                break;
            case Clicked:
                eventType = "click_link_in_email";
                break;
            case Unsubscribed:
            case SpamReport:
            default:
                eventType = null;
        }

        if (eventType == null) {
            return Optional.empty();
        }

        ReportEvent event = new ReportEvent();
        // event
        event.setEvent(eventType);

        // audienceId, reveiver
        if (StringUtils.isNotNullOrEmpty(webhookEvent.getEmail())) {
            event.setAudienceId(webhookEvent.getEmail());
            event.setReceiver(webhookEvent.getEmail());
        }

        // batchId
        try {
            String batchId = webhookEvent.getUniqueMsgID().substring(Constants.UNIQUE_MSG_ID_PREFIX_LENGTH, webhookEvent.getUniqueMsgID().lastIndexOf("-"));
            event.setBatchId(batchId);
        } catch (IndexOutOfBoundsException e) {
            logger.warn("Invalid UniqueMsgID: {}", webhookEvent.getUniqueMsgID());

            return Optional.empty();
        }

        // receiveDate
        if (StringUtils.isNotNullOrEmpty(webhookEvent.getTriggeredDateTime())) {
            String epochMilliStr = webhookEvent.getTriggeredDateTime()
                    .replace("/Date(", "")
                    .replace("+0800)/", "");

            long epochMilli = NumberUtils.toLong(epochMilliStr, 0);
            if (epochMilli == 0) { // 如果数据错误，用当前时间
                epochMilli = Instant.now().getEpochSecond() * 1000;
            }

            String receiveDate = TimeUtils.simpleStr(LocalDateTime.ofInstant(Instant.ofEpochMilli(epochMilli), TimeUtils.CST));

            logger.info("TriggeredDateTime: {}, receiveDate: {}", webhookEvent.getTriggeredDateTime(), receiveDate);

            event.setReceiveDate(receiveDate);
        }

        // errorCode, errorMessage
        if (webhookEvent.getReason() >= 100) {
            event.setErrorCode(String.valueOf(webhookEvent.getReason()));
            String errorMessage = reasonMessages.getOrDefault(webhookEvent.getReason(), null);

            if (StringUtils.isNotNullOrEmpty(webhookEvent.getFailedCause())) {
                try {
                    errorMessage = new String(Base64.getDecoder().decode(webhookEvent.getFailedCause()), StandardCharsets.UTF_8);
                } catch (IllegalArgumentException ignored) {
                }
            }

            event.setErrorMessage(errorMessage);
        }

        return Optional.of(event);
    }
}
