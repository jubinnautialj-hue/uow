package uow.email.adapter.dto;

import uow.email.adapter.util.HashUtils;

/**
 * @Author jitao
 * @create 2022/1/3 12:16
 */
public class ReportEvent {
    private String event;
    private String audienceId;
    private String batchId;
    private String receiver;
    private String receiveDate;
    private String errorCode;
    private String errorMessage;

    @Override
    public String toString() {
        return "ReportEvent{" +
                "event='" + event + '\'' +
                ", audienceId='" + HashUtils.md5(audienceId) + '\'' +
                ", batchId='" + batchId + '\'' +
                ", receiver='" + HashUtils.md5(receiver) + '\'' +
                ", receiveDate='" + receiveDate + '\'' +
                ", errorCode='" + errorCode + '\'' +
                ", errorMessage='" + errorMessage + '\'' +
                '}';
    }

    public String getEvent() {
        return event;
    }

    public void setEvent(String event) {
        this.event = event;
    }

    public String getAudienceId() {
        return audienceId;
    }

    public void setAudienceId(String audienceId) {
        this.audienceId = audienceId;
    }

    public String getBatchId() {
        return batchId;
    }

    public void setBatchId(String batchId) {
        this.batchId = batchId;
    }

    public String getReceiver() {
        return receiver;
    }

    public void setReceiver(String receiver) {
        this.receiver = receiver;
    }

    public String getReceiveDate() {
        return receiveDate;
    }

    public void setReceiveDate(String receiveDate) {
        this.receiveDate = receiveDate;
    }

    public String getErrorCode() {
        return errorCode;
    }

    public void setErrorCode(String errorCode) {
        this.errorCode = errorCode;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }
}
