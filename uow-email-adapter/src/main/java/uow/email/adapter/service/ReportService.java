package uow.email.adapter.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;
import org.springframework.util.concurrent.ListenableFuture;
import org.springframework.util.concurrent.ListenableFutureCallback;
import uow.email.adapter.dto.ReportEvent;

import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * @Author jitao
 * @create 2021/12/21 16:28
 */

@Service
public class ReportService {
    private final Logger logger = LoggerFactory.getLogger(this.getClass());
    private final ObjectMapper objectMapper;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final String dmhubReceiveReportTopic;

    public ReportService(ObjectMapper objectMapper,
                         KafkaTemplate<String, String> kafkaTemplate,
                         @Value("${kafka.dmhubReceiveReport.topic}") String dmhubReceiveReportTopic) {
        this.objectMapper = objectMapper;
        this.kafkaTemplate = kafkaTemplate;
        this.dmhubReceiveReportTopic = dmhubReceiveReportTopic;
    }

    public void sendReportsToKafka(List<ReportEvent> reports) {
        Map<String, Object> message = Collections.singletonMap("reports", reports);
        String data;
        try {
            data = objectMapper.writeValueAsString(message);
        } catch (JsonProcessingException e) {
            logger.warn("JsonProcessingException", e);

            return;
        }

        logger.info("sendReportsToKafka, reportsSize={}, reports={}", reports.size(), reports);

        ListenableFuture<SendResult<String, String>> future = kafkaTemplate.send(dmhubReceiveReportTopic, String.valueOf(System.currentTimeMillis()), data);

        future.addCallback(new ListenableFutureCallback<SendResult<String, String>>() {
            @Override
            public void onSuccess(SendResult<String, String> result) {
                logger.info("Send to topic {} success. reportsSize={}, reports={}",
                        dmhubReceiveReportTopic,
                        reports.size(),
                        reports);
            }

            @Override
            public void onFailure(Throwable e) {
                logger.warn("Send to topic {} failed. reportsSize={}, reports={}",
                        dmhubReceiveReportTopic,
                        reports.size(),
                        reports,
                        e);
            }
        });
    }
}
