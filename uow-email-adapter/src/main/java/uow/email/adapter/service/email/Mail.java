package uow.email.adapter.service.email;

import uow.email.adapter.util.HashUtils;

/**
 * @Author jitao
 * @create 2022/1/3 10:57
 */
public class Mail {
    private final String uniqueId;
    private final String toEmail;
    private final String subject;
    private final String content;

    public Mail(String uniqueId, String toEmail, String subject, String content) {
        this.uniqueId = uniqueId;
        this.toEmail = toEmail;
        this.subject = subject;
        this.content = content;
    }

    @Override
    public String toString() {
        return "Mail{" +
                "uniqueId='" + uniqueId + '\'' +
                ", toEmail='" + HashUtils.md5(toEmail) + '\'' +
                '}';
    }

    public String getUniqueId() {
        return uniqueId;
    }

    public String getToEmail() {
        return toEmail;
    }

    public String getSubject() {
        return subject;
    }

    public String getContent() {
        return content;
    }
}
