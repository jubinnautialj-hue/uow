package uow.email.adapter.config.sender;

import org.springframework.boot.autoconfigure.mail.MailProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;

import java.util.Map;
import java.util.Properties;

/**
 * @Author jitao
 * @create 2021/12/20 18:20
 */

@Configuration
public class MailSenderConfig {
    private final MultiMailProperties multiMailProperties;

    public MailSenderConfig(MultiMailProperties multiMailProperties) {
        this.multiMailProperties = multiMailProperties;
    }

    @Bean
    public JavaMailSender notifyJavaMailSender() {
        JavaMailSenderImpl sender = new JavaMailSenderImpl();
        applyProperties(multiMailProperties.getNotify(), sender);

        return sender;
    }

    @Bean
    public JavaMailSender marketJavaMailSender() {
        JavaMailSenderImpl sender = new JavaMailSenderImpl();
        applyProperties(multiMailProperties.getMarket(), sender);

        return sender;
    }

    private void applyProperties(MailProperties properties, JavaMailSenderImpl sender) {
        sender.setHost(properties.getHost());
        if (properties.getPort() != null) {
            sender.setPort(properties.getPort());
        }
        sender.setUsername(properties.getUsername());
        sender.setPassword(properties.getPassword());
        sender.setProtocol(properties.getProtocol());
        if (properties.getDefaultEncoding() != null) {
            sender.setDefaultEncoding(properties.getDefaultEncoding().name());
        }
        if (!properties.getProperties().isEmpty()) {
            sender.setJavaMailProperties(asProperties(properties.getProperties()));
        }
    }

    private Properties asProperties(Map<String, String> source) {
        Properties properties = new Properties();
        properties.putAll(source);

        return properties;
    }
}
