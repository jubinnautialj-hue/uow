package uow.email.adapter.config.sender;

import org.springframework.boot.autoconfigure.mail.MailProperties;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * @Author jitao
 * @create 2021/12/20 18:31
 */

@Component
@ConfigurationProperties(prefix = "mail")
public class MultiMailProperties {
    private MailProperties notify;
    private MailProperties market;

    public MailProperties getNotify() {
        return notify;
    }

    public void setNotify(MailProperties notify) {
        this.notify = notify;
    }

    public MailProperties getMarket() {
        return market;
    }

    public void setMarket(MailProperties market) {
        this.market = market;
    }
}
