package uow.email.adapter.service.email;

import java.util.List;

public class SendContext {
    private final String campaignUuid;
    private final String batchId;
    private final String emailType;
    private final String fromEmail;
    private final String aliasName;
    private final List<String> replyTo;
    private final List<Mail> mails;

    public SendContext(String campaignUuid,
                       String batchId,
                       String emailType,
                       String fromEmail,
                       String aliasName,
                       List<String> replyTo,
                       List<Mail> mails) {
        this.campaignUuid = campaignUuid;
        this.batchId = batchId;
        this.emailType = emailType;
        this.fromEmail = fromEmail;
        this.aliasName = aliasName;
        this.replyTo = replyTo;
        this.mails = mails;
    }

    @Override
    public String toString() {
        return "SendContext{" +
                "campaignUuid='" + campaignUuid + '\'' +
                ", batchId='" + batchId + '\'' +
                ", emailType='" + emailType + '\'' +
                ", fromEmail='" + fromEmail + '\'' +
                ", aliasName='" + aliasName + '\'' +
                ", replyTo=" + replyTo +
                ", mails=" + mails +
                '}';
    }

    public String getCampaignUuid() {
        return campaignUuid;
    }

    public String getBatchId() {
        return batchId;
    }

    public String getEmailType() {
        return emailType;
    }

    public String getFromEmail() {
        return fromEmail;
    }

    public String getAliasName() {
        return aliasName;
    }

    public List<String> getReplyTo() {
        return replyTo;
    }

    public List<Mail> getMails() {
        return mails;
    }
}
