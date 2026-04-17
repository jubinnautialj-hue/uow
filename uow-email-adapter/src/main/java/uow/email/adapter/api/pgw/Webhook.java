package uow.email.adapter.api.pgw;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import uow.email.adapter.dto.WebhookEvent;
import uow.email.adapter.service.WebhookService;

import java.util.List;

/**
 * @Author jitao
 * @create 2021/12/20 17:21
 */

@RestController(Webhook.PATH)
public class Webhook {
    static final String PATH = "/pgw/webhook";
    private final Logger logger = LoggerFactory.getLogger(this.getClass());
    private final WebhookService webhookService;

    public Webhook(WebhookService webhookService) {
        this.webhookService = webhookService;
    }

    @PostMapping(PATH)
    public String process(@RequestBody List<WebhookEvent> webhookEvents) {
        logger.info("Received webhook: {}", webhookEvents);

        webhookService.process(webhookEvents);

        return "ok";
    }
}
