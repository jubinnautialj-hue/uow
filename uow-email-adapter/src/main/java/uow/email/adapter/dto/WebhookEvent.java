package uow.email.adapter.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import uow.email.adapter.util.HashUtils;

/**
 * @Author jitao
 * @create 2021/12/21 11:40
 */
public class WebhookEvent {
    /**
     * 邮件任务的提交类型
     * <p>
     * 1：列表方式提交的邮件
     * 3：事务类SMTP邮件
     * 5：营销类SMTP邮件
     */
    @JsonProperty("EventType")
    private int eventType = 0;

    /**
     * 状态事件标示,代表此事件是什么类型的事件
     */
    @JsonProperty("EventCode")
    private EventCode eventCode;

    /**
     * 发送人Email
     */
    @JsonProperty("SenderEmail")
    private String senderEmail;

    /**
     * 接收方Email
     */
    @JsonProperty("Email")
    private String email;

    /**
     * 本次邮件发送行为的唯一标示
     * 规则：batchId-uuidWithoutDash
     */
    @JsonProperty("UniqueMsgID")
    private String uniqueMsgID;

    /**
     * 邮件列表的名称
     */
    @JsonProperty("SentMailListName")
    private String sentMailListName;

    /**
     * 状态产生的时间,格式为UTC时区1970年1月1日到现在的毫秒数+时区
     * 样例:\/Date(1367040000000+0800)\/
     */
    @JsonProperty("TriggeredDateTime")
    private String triggeredDateTime;

    /**
     * 过滤或者投递失败的原因
     */
    @JsonProperty("Reason")
    private int reason = 0;

    /**
     * 事件发生的源IP
     */
    @JsonProperty("IP")
    private String ip;

    /**
     * 触发该事件的浏览器或者客户端标识（UserAgent）
     */
    @JsonProperty("UA")
    private String ua;

    /**
     * 该事件的相关链接
     */
    @JsonProperty("LINK")
    private String link;

    /**
     * 投递失败的原因，需要进行base64解码
     */
    @JsonProperty("FailedCause")
    private String failedCause;

    /**
     * 该邮件的提交时间,格式为UTC时区1970年1月1日到现在的毫秒数+时区
     * 样例:\/Date(1367040000000+0800)\/
     */
    @JsonProperty("SubmitDateTime")
    private String submitDateTime;

    /**
     * 接收该信件的邮件服务器
     */
    @JsonProperty("ReceiveServer")
    private String receiveServer;

    /**
     * 平台类型
     */
    @JsonProperty("Platform")
    private String platform;

    /**
     * 浏览器类型
     */
    @JsonProperty("BrowserType")
    private String browserType;

    /**
     * 投递成功的时间,格式为UTC时区1970年1月1日到现在的毫秒数+时区
     * 样例:\/Date(1367040000000+0800)\/
     */
    @JsonProperty("DeliveredTime")
    private String deliveredTime;

    /**
     * 点击事件中，该链接对应的Title属性，方便区分链接地址相同，但链接不同的情况
     */
    @JsonProperty("Title")
    private String title;

    @Override
    public String toString() {
        return "WebhookEvent{" +
                "eventType=" + eventType +
                ", eventCode=" + eventCode +
                ", senderEmail='" + senderEmail + '\'' +
                ", email='" + HashUtils.md5(email) + '\'' +
                ", uniqueMsgID='" + uniqueMsgID + '\'' +
                ", sentMailListName='" + sentMailListName + '\'' +
                ", triggeredDateTime='" + triggeredDateTime + '\'' +
                ", reason=" + reason +
                ", ip='" + ip + '\'' +
                ", ua='" + ua + '\'' +
                ", link='" + link + '\'' +
                ", failedCause='" + failedCause + '\'' +
                ", submitDateTime='" + submitDateTime + '\'' +
                ", receiveServer='" + receiveServer + '\'' +
                ", platform='" + platform + '\'' +
                ", browserType='" + browserType + '\'' +
                ", deliveredTime='" + deliveredTime + '\'' +
                ", title='" + title + '\'' +
                '}';
    }

    public int getEventType() {
        return eventType;
    }

    public void setEventType(int eventType) {
        this.eventType = eventType;
    }

    public EventCode getEventCode() {
        return eventCode;
    }

    public void setEventCode(EventCode eventCode) {
        this.eventCode = eventCode;
    }

    public String getSenderEmail() {
        return senderEmail;
    }

    public void setSenderEmail(String senderEmail) {
        this.senderEmail = senderEmail;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getUniqueMsgID() {
        return uniqueMsgID;
    }

    public void setUniqueMsgID(String uniqueMsgID) {
        this.uniqueMsgID = uniqueMsgID;
    }

    public String getSentMailListName() {
        return sentMailListName;
    }

    public void setSentMailListName(String sentMailListName) {
        this.sentMailListName = sentMailListName;
    }

    public String getTriggeredDateTime() {
        return triggeredDateTime;
    }

    public void setTriggeredDateTime(String triggeredDateTime) {
        this.triggeredDateTime = triggeredDateTime;
    }

    public int getReason() {
        return reason;
    }

    public void setReason(int reason) {
        this.reason = reason;
    }

    public String getIp() {
        return ip;
    }

    public void setIp(String ip) {
        this.ip = ip;
    }

    public String getUa() {
        return ua;
    }

    public void setUa(String ua) {
        this.ua = ua;
    }

    public String getLink() {
        return link;
    }

    public void setLink(String link) {
        this.link = link;
    }

    public String getFailedCause() {
        return failedCause;
    }

    public void setFailedCause(String failedCause) {
        this.failedCause = failedCause;
    }

    public String getSubmitDateTime() {
        return submitDateTime;
    }

    public void setSubmitDateTime(String submitDateTime) {
        this.submitDateTime = submitDateTime;
    }

    public String getReceiveServer() {
        return receiveServer;
    }

    public void setReceiveServer(String receiveServer) {
        this.receiveServer = receiveServer;
    }

    public String getPlatform() {
        return platform;
    }

    public void setPlatform(String platform) {
        this.platform = platform;
    }

    public String getBrowserType() {
        return browserType;
    }

    public void setBrowserType(String browserType) {
        this.browserType = browserType;
    }

    public String getDeliveredTime() {
        return deliveredTime;
    }

    public void setDeliveredTime(String deliveredTime) {
        this.deliveredTime = deliveredTime;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public enum EventCode {

        /**
         * 由于各种原因（具体请参考#Reason中说明），导致该邮件压根儿没有发送；
         * 对应dmhub事件：email_invalid
         */
        Dropped,

        /**
         * 由于各种原因（具体请参考#Reason中说明），导致该邮件发送失败；
         * 对应dmhub事件：email_invalid
         */
        Bounced,

        /**
         * 已送达,邮件已投递到联系人邮箱。
         * 对应dmhub事件：email_delivered
         */
        Delivered,

        /**
         * 联系人打开了邮件;每次打开都会产生一个此类状态事件
         * 对应dmhub事件：email_opened
         */
        Opened,

        /**
         * 联系人点击了邮件内的某个链接(开启链接跟踪才会产生此数据);每次点击都会产生一个此类状态消息。
         * 对应dmhub事件：click_link_in_email
         */
        Clicked,

        /**
         * 联系人退订，不再接收营销邮件
         * 无法对应dmhub事件
         */
        Unsubscribed,

        /**
         * 垃圾邮件投诉,联系人向ESP举报此邮件是垃圾邮件。
         * 无法对应dmhub事件
         */
        SpamReport
    }
}
