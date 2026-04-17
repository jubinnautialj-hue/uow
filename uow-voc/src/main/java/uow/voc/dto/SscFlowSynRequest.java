package uow.voc.dto;

import com.fasterxml.jackson.annotation.JsonFormat;

import javax.validation.constraints.NotBlank;
import java.time.LocalDateTime;


public class SscFlowSynRequest {
    private String requestId;

    @NotBlank
    private String customerId;

    private String tenantId;


    private String flowId;

    private SscCustomerInfo insertParam;

    private String validTime;

    private String campaignOfFlow;

    private String campaignOfAction;

    private LocalDateTime startDate;


    @Override
    public String toString() {
        return "SscFlowSynRequest{" +
                "requestId='" + requestId + '\'' +
                ", customerId='" + customerId + '\'' +
                ", tenantId='" + tenantId + '\'' +
                ", flowId='" + flowId + '\'' +
                ", insertParam=" + insertParam +
                ", validTime='" + validTime + '\'' +
                ", campaignOfFlow='" + campaignOfFlow + '\'' +
                ", campaignOfAction='" + campaignOfAction + '\'' +
                ", startDate=" + startDate +
                '}';
    }

    public String getRequestId() {
        return requestId;
    }

    public void setRequestId(String requestId) {
        this.requestId = requestId;
    }

    public String getCustomerId() {
        return customerId;
    }

    public void setCustomerId(String customerId) {
        this.customerId = customerId;
    }

    public String getTenantId() {
        return tenantId;
    }

    public void setTenantId(String tenantId) {
        this.tenantId = tenantId;
    }

    public String getFlowId() {
        return flowId;
    }

    public void setFlowId(String flowId) {
        this.flowId = flowId;
    }

    public SscCustomerInfo getInsertParam() {
        return insertParam;
    }

    public void setInsertParam(SscCustomerInfo insertParam) {
        this.insertParam = insertParam;
    }

    public String getValidTime() {
        return validTime;
    }

    public void setValidTime(String validTime) {
        this.validTime = validTime;
    }

    public LocalDateTime getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDateTime startDate) {
        this.startDate = startDate;
    }

    public String getCampaignOfFlow() {
        return campaignOfFlow;
    }

    public void setCampaignOfFlow(String campaignOfFlow) {
        this.campaignOfFlow = campaignOfFlow;
    }

    public String getCampaignOfAction() {
        return campaignOfAction;
    }

    public void setCampaignOfAction(String campaignOfAction) {
        this.campaignOfAction = campaignOfAction;
    }
}
