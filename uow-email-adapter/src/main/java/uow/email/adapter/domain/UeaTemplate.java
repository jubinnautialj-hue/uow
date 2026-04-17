package uow.email.adapter.domain;

import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;
import uow.email.adapter.config.TableNames;

@Table(TableNames.TEMPLATE)
public class UeaTemplate extends UeaEntity {

    @Column("template_id")
    private Long templateId;

    @Column("subject")
    private String subject;

    @Column("template_content")
    private String templateContent;

    @Column("email_type")
    private String emailType;

    @Column("from_name")
    private String fromName;

    @Column("alias_name")
    private String aliasName;

    @Column("reply_to")
    private String replyTo;

    @Override
    public String toString() {
        return "EaTemplate{" +
                "templateId=" + templateId +
                ", subject='" + subject + '\'' +
                ", templateContent='" + templateContent + '\'' +
                ", emailType='" + emailType + '\'' +
                ", fromName='" + fromName + '\'' +
                ", aliasName='" + aliasName + '\'' +
                ", replyTo='" + replyTo + '\'' +
                "} " + super.toString();
    }

    public Long getTemplateId() {
        return templateId;
    }

    public void setTemplateId(Long templateId) {
        this.templateId = templateId;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public String getTemplateContent() {
        return templateContent;
    }

    public void setTemplateContent(String templateContent) {
        this.templateContent = templateContent;
    }

    public String getEmailType() {
        return emailType;
    }

    public void setEmailType(String emailType) {
        this.emailType = emailType;
    }

    public String getFromName() {
        return fromName;
    }

    public void setFromName(String fromName) {
        this.fromName = fromName;
    }

    public String getAliasName() {
        return aliasName;
    }

    public void setAliasName(String aliasName) {
        this.aliasName = aliasName;
    }

    public String getReplyTo() {
        return replyTo;
    }

    public void setReplyTo(String replyTo) {
        this.replyTo = replyTo;
    }
}
