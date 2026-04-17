package uow.email.adapter.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.commons.lang3.NotImplementedException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;
import org.springframework.util.concurrent.ListenableFuture;
import org.springframework.util.concurrent.ListenableFutureCallback;
import uow.email.adapter.dto.BatchSendRequest;
import uow.email.adapter.util.ListUtils;

import java.util.List;
import java.util.Map;

@Service
public class SendService {
    private final Logger logger = LoggerFactory.getLogger(this.getClass());
    private final ObjectMapper objectMapper;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final String batchSendTopic;
    private final int batchSize;

    public SendService(ObjectMapper objectMapper,
                       KafkaTemplate<String, String> kafkaTemplate,
                       @Value("${kafka.batchSend.topic}") String batchSendTopic,
                       @Value("${ea.batchSize:0}") int batchSize) {
        this.objectMapper = objectMapper;
        this.kafkaTemplate = kafkaTemplate;
        this.batchSendTopic = batchSendTopic;
        this.batchSize = batchSize;
    }

    public void send() {
        throw new NotImplementedException();
    }

    public void batch(BatchSendRequest request) {
        if (batchSize > 0) { // 拆包放入kafka
            ListUtils.batch(request.getData(), batchSize, l -> sendToKafka(request, l));
        } else {
            sendToKafka(request, request.getData());
        }
    }

    private void sendToKafka(BatchSendRequest all, List<Map<String, Object>> sub) {
        BatchSendRequest request = all.shallowClone();
        request.setData(sub);

        String data;
        try {
            data = objectMapper.writeValueAsString(request);
        } catch (JsonProcessingException e) {
            logger.warn("JsonProcessingException", e);

            return;
        }

        logger.info("sendToKafka, batchId={}, data.size={}", request.getBatchId(), request.getData().size());

        ListenableFuture<SendResult<String, String>> future = kafkaTemplate.send(batchSendTopic, String.valueOf(System.currentTimeMillis()), data);

        future.addCallback(new ListenableFutureCallback<SendResult<String, String>>() {
            @Override
            public void onSuccess(SendResult<String, String> result) {
                logger.info("Send to topic {} success. requestId={}, batchId={}, data.size={}",
                        batchSendTopic,
                        request.getRequestId(),
                        request.getBatchId(),
                        request.getData().size());
            }

            @Override
            public void onFailure(Throwable e) {
                logger.warn("Send to topic {} failed. requestId={}, batchId={}, data.size={}",
                        batchSendTopic,
                        request.getRequestId(),
                        request.getBatchId(),
                        request.getData().size(),
                        e);
            }
        });
    }
}
