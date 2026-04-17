package uow.voc.dto;

import com.fasterxml.jackson.annotation.JsonFormat;

import javax.validation.constraints.NotBlank;
import java.time.LocalDateTime;

public class SscCustomerInfo {


    private String businessId;

    private String surveyId;

    private String lastName;
    private String title;

    private String dealerName;
    private String dealerCode;

    private String cdmId;
    private String copId;
    private String telephone;

    private String pushTimes;

    private String groupId;
    private String segment;

    @Override
    public String toString() {
        return "SscCustomerInfo{" +
                "businessId='" + businessId + '\'' +
                ", surveyId='" + surveyId + '\'' +
                ", lastName='" + lastName + '\'' +
                ", title='" + title + '\'' +
                ", dealerName='" + dealerName + '\'' +
                ", dealerCode='" + dealerCode + '\'' +
                ", cdmId='" + cdmId + '\'' +
                ", copId='" + copId + '\'' +
                ", telephone='" + telephone + '\'' +
                ", pushTimes='" + pushTimes + '\'' +
                ", groupId='" + groupId + '\'' +
                ", segment='" + segment + '\'' +
                '}';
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

    public String getTelephone() {
        return telephone;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    public String getPushTimes() {
        return pushTimes;
    }

    public void setPushTimes(String pushTimes) {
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
