package uow.email.adapter.service.email.smtp;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.mail.MailAuthenticationException;
import org.springframework.mail.MailException;
import org.springframework.mail.MailSendException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import uow.email.adapter.service.email.EmailService;
import uow.email.adapter.service.email.Mail;
import uow.email.adapter.service.email.SendContext;
import uow.email.adapter.service.email.SendResult;
import uow.email.adapter.util.StringUtils;
import uow.email.adapter.util.TimeUtils;

import javax.mail.Address;
import javax.mail.Message;
import javax.mail.MessagingException;
import javax.mail.internet.AddressException;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;
import java.io.UnsupportedEncodingException;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class SmtpEmailService implements EmailService {
    private static final String EASEYE_UNIQUE_MSG_ID_HEADER = "X-Easeye-UniqueMsgID";
    private static final String EASEYE_API_HEADER = "X-Easeye-API";
    private static final String API_HEADER = "{\"category\": \"%s\",\"campaign\": \"%s\",\"send_options\": {\"track_open\": 1,\"track_click\": 1,\"track_subscription\": 1},\"priority\": \"%s\"}";
    private final Logger logger = LoggerFactory.getLogger(this.getClass());
    private final JavaMailSender notifyJavaMailSender;
    private final JavaMailSender marketJavaMailSender;

    public SmtpEmailService(JavaMailSender notifyJavaMailSender,
                            JavaMailSender marketJavaMailSender) {
        this.notifyJavaMailSender = notifyJavaMailSender;
        this.marketJavaMailSender = marketJavaMailSender;
    }

    @Override
    public SendResult send(SendContext ctx) {
        logger.info("ctx: {}", ctx);

        JavaMailSender javaMailSender = "notify".equals(ctx.getEmailType()) ? notifyJavaMailSender : marketJavaMailSender;

        List<Mail> sentMails = new ArrayList<>();
        List<Mail> invalidMails = new ArrayList<>();
        List<MimeMessage> mimeMessages = new ArrayList<>(ctx.getMails().size());

        for (Mail mail : ctx.getMails()) {
            Optional<MimeMessage> opt = createMimeMessage(javaMailSender, ctx, mail);

            if (opt.isPresent()) {
                mimeMessages.add(opt.get());
                sentMails.add(mail);
            } else {
                invalidMails.add(mail);
            }
        }

        MimeMessage[] mimeMessageArray = mimeMessages.toArray(new MimeMessage[0]);

        try {
            Instant startInstant = Instant.now();
            javaMailSender.send(mimeMessageArray);
            logger.info("javaMailSender.send, size={}, time={} ms",
                    mimeMessageArray.length,
                    TimeUtils.getElapseMillis(startInstant));
        } catch (MailException e) {
            if (e instanceof MailSendException) { // 个别发送失败
                logger.info("MailSendException: {}", e.getMessage());

                MailSendException mse = (MailSendException) e;

                // 收集失败id
                Set<String> invalidIds = mse.getFailedMessages().keySet().stream()
                        .map(obj -> {
                            MimeMessage mm = (MimeMessage) obj;

                            try {
                                String[] headers = mm.getHeader(EASEYE_UNIQUE_MSG_ID_HEADER);
                                if (headers.length >= 1) {
                                    return headers[0];
                                }
                            } catch (MessagingException ex) {
                                logger.warn("MessagingException: {}", ex.getMessage());
                            }

                            return null;
                        })
                        .filter(Objects::nonNull)
                        .collect(Collectors.toSet());

                logger.info("invalidIds: {}", invalidIds);

                // 将发送失败的邮件从 sentMails 移到 invalidMails
                Iterator<Mail> it = sentMails.iterator();
                while (it.hasNext()) {
                    Mail m = it.next();
                    if (invalidIds.contains(m.getUniqueId())) {
                        invalidMails.add(m);
                        it.remove();
                    }
                }
            } else if (e instanceof MailAuthenticationException) { // 认证错误，所有邮件算发送失败
                logger.warn("MailAuthenticationException: {}", e.getMessage());

                sentMails = Collections.emptyList();
                invalidMails = ctx.getMails();
            }
        }

        SendResult result = new SendResult(sentMails, invalidMails);

        logger.info("result: {}", result);

        return result;
    }

    private Optional<MimeMessage> createMimeMessage(JavaMailSender javaMailSender, SendContext ctx, Mail mail) {
        MimeMessage mimeMessage = javaMailSender.createMimeMessage();
        try {
            mimeMessage.setHeader(EASEYE_UNIQUE_MSG_ID_HEADER, mail.getUniqueId());
            mimeMessage.setHeader(EASEYE_API_HEADER, apiHeader(ctx));
            Optional<Address> optFrom = toAddress(ctx.getFromEmail(), ctx.getAliasName());
            if (!optFrom.isPresent()) {
                return Optional.empty();
            }
            mimeMessage.setFrom(optFrom.get());
            mimeMessage.setRecipient(Message.RecipientType.TO, new InternetAddress(mail.getToEmail()));
            mimeMessage.setSubject(mail.getSubject(), StandardCharsets.UTF_8.name());
            mimeMessage.setContent(mail.getContent(), "text/html;charset=UTF-8");

            if (!ctx.getReplyTo().isEmpty()) {
                Address[] addresses = ctx.getReplyTo().stream()
                        .map(r -> toAddress(r, null))
                        .filter(Optional::isPresent)
                        .map(Optional::get)
                        .toArray(Address[]::new);

                if (addresses.length > 0) {
                    mimeMessage.setReplyTo(addresses);
                }
            }

            mimeMessage.saveChanges();
        } catch (MessagingException e) {
            logger.warn("Exception occurred when createMimeMessage: {}", e.getMessage());

            return Optional.empty();
        }

        return Optional.of(mimeMessage);
    }

    private String apiHeader(SendContext ctx) {
        return String.format(API_HEADER, ctx.getEmailType(), ctx.getCampaignUuid(), "notify".equals(ctx.getEmailType()) ? "high" : "low");
    }

    private Optional<Address> toAddress(String email, String personal) {
        try {
            if (StringUtils.isNotNullOrEmpty(personal)) {
                return Optional.of(new InternetAddress(email, personal, StandardCharsets.UTF_8.name()));
            } else {
                return Optional.of(new InternetAddress(email));
            }
        } catch (UnsupportedEncodingException | AddressException e) {
            logger.warn("Exception occurred when convert address: email={}, message={}", email, e.getMessage());

            return Optional.empty();
        }
    }
}
