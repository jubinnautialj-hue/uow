package uow.voc.service.ssc;

/**
 * @Author jitao
 * @create 2022/3/15 20:14
 */

public class SurveyInfo {
    private String businessId;
    private String surveyId;
    private String lastName;
    private String title;
    private String dealerName;
    private String dealerCode;
    private String cdmId;
    private String copId;
    private String telephone;
    private String startDate;
    private String cmcCampaignId;
    private Integer pushTimes;

    private String groupId;
    private String segment;

    private String endDate;
    @Override
    public String toString() {
        return "SurveyInfo{" +
                "businessId='" + businessId + '\'' +
                ", surveyId='" + surveyId + '\'' +
                ", lastName='" + lastName + '\'' +
                ", title='" + title + '\'' +
                ", dealerName='" + dealerName + '\'' +
                ", dealerCode='" + dealerCode + '\'' +
                ", cdmId='" + cdmId + '\'' +
                ", copId='" + copId + '\'' +
                ", telephone='" + "TELEPHONE" + '\'' +
                ", startDate='" + startDate + '\'' +
                ", cmcCampaignId='" + cmcCampaignId + '\'' +
                ", pushTimes='" + pushTimes + '\'' +
                ", groupId='" + groupId + '\'' +
                ", segment='" + segment + '\'' +
                ", endDate='" + endDate + '\'' +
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

    public String getStartDate() {
        return startDate;
    }

    public void setStartDate(String startDate) {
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

    public String getEndDate() {
        return endDate;
    }

    public void setEndDate(String endDate) {
        this.endDate = endDate;
    }
}
