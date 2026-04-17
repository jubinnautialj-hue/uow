package uow.voc.dto;

import com.fasterxml.jackson.annotation.JsonFormat;

import javax.validation.constraints.NotBlank;
import java.time.LocalDateTime;

/**
 * @Author jitao
 * @create 2022/3/14 15:46
 */
public class SaveSurveyRequest {
    private String requestId;

    @NotBlank
    private String customerId;

    @NotBlank
    private String businessId;

    @NotBlank
    private String surveyId;

    private String lastName;
    private String title;

    private String dealerName;
    private String dealerCode;

    private String cdmId;
    private String copId;
    private String mobile;

    private LocalDateTime startDate;
    private String cmcCampaignId;
    private Integer pushTimes;

    private String groupId;
    private String segment;

    @Override
    public String toString() {

        String encodeMobile=mobile!=null&&mobile.length()>4?mobile.substring(0,mobile.length()-4)+"****":mobile;
        return "SaveSurveyRequest{" +
                "requestId='" + requestId + '\'' +
                ", customerId='" + customerId + '\'' +
                ", businessId='" + businessId + '\'' +
                ", surveyId='" + surveyId + '\'' +
                ", lastName='" + lastName + '\'' +
                ", title='" + title + '\'' +
                ", dealerName='" + dealerName + '\'' +
                ", dealerCode='" + dealerCode + '\'' +
                ", cdmId='" + cdmId + '\'' +
                ", copId='" + copId + '\'' +
                ", mobile='" + encodeMobile + '\'' +
                ", startDate=" + startDate +
                ", cmcCampaignId='" + cmcCampaignId + '\'' +
                ", pushTimes='" + pushTimes + '\'' +
                ", groupId='" + groupId + '\'' +
                ", segment='" + segment + '\'' +
                '}';
    }

    public String getCustomerId() {
        return customerId;
    }

    public void setCustomerId(String customerId) {
        this.customerId = customerId;
    }

    public String getRequestId() {
        return requestId;
    }

    public void setRequestId(String requestId) {
        this.requestId = requestId;
    }

    public String getBusinessId() {
        return businessId;
    }

    public void setBusinessId(String businessId) {
        this.businessId = businessId;
    }

    public String getSurveyId() {
        return surveyId;
    }

    public void setSurveyId(String surveyId) {
        this.surveyId = surveyId;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDealerName() {
        return dealerName;
    }

    public void setDealerName(String dealerName) {
        this.dealerName = dealerName;
    }

    public String getDealerCode() {
        return dealerCode;
    }

    public void setDealerCode(String dealerCode) {
        this.dealerCode = dealerCode;
    }

    public String getCdmId() {
        return cdmId;
    }

    public void setCdmId(String cdmId) {
        this.cdmId = cdmId;
    }

    public String getCopId() {
        return copId;
    }

    public void setCopId(String copId) {
        this.copId = copId;
    }

    public String getMobile() {
        return mobile;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
    }

    public LocalDateTime getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDateTime startDate) {
        this.startDate = startDate;
    }

    public String getCmcCampaignId() {
        return cmcCampaignId;
    }

    public void setCmcCampaignId(String cmcCampaignId) {
        this.cmcCampaignId = cmcCampaignId;
    }

    public Integer getPushTimes() {
        return pushTimes;
    }

    public void setPushTimes(Integer pushTimes) {
        this.pushTimes = pushTimes;
    }

    public String getGroupId() {
        return groupId;
    }

    public void setGroupId(String groupId) {
        this.groupId = groupId;
    }

    public String getSegment() {
        return segment;
    }

    public void setSegment(String segment) {
        this.segment = segment;
    }
}
