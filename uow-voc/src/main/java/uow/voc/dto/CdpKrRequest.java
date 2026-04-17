//package uow.voc.dto;
//
//import javax.validation.constraints.NotBlank;
//
///**
// * cdp kafka接收KR事件消息实体
// * @Author jitao
// * @create 2022/3/14 15:46
// */
//public class CdpKrRequest {
//
//    private String requestId;
//
//    @NotBlank
//    private String customerId;
//
//    //cdp定义消息体
//    @NotBlank
//    private String messagetype;
//
//    @NotBlank
//    private String id;
//
//    //cdmId
//    @NotBlank
//    private String oneid;
//    private String oneidtype;
//    //placeid，即delearId
//    @NotBlank
//    private String placeid;
//
//
//
//    private String brand;
//    @NotBlank
//    private String series;
//    private String modelName;
//
//    @NotBlank
//    private String name;
//    @NotBlank
//    private String title;
//    @NotBlank
//    private String gender;
//    @NotBlank
//    private String mobile;
//
//    @NotBlank
//    private String surveyId;
//
//    private String cmcCampaignId;
//
//    private String transferTime;
//
//    private Integer pushTimes;
//
//    @Override
//    public String toString() {
//
//        String encodeMobile=mobile!=null&&mobile.length()>4?mobile.substring(0,mobile.length()-4)+"****":mobile;
//        String encodeName=name!=null&&name.length()>=2?name.substring(0,1)+"**":name;
//        return "SaveSurveyRequest{" +
//                "requestId='" + requestId + '\'' +
//                ", customerId='" + customerId + '\'' +
//                ", businessId='" + businessId + '\'' +
//                ", surveyId='" + surveyId + '\'' +
//                ", dealerName='" + dealerName + '\'' +
//                ", dealerCode='" + dealerCode + '\'' +
//                ", carLastVisit='" + carLastVisit + '\'' +
//                ", brand='" + brand + '\'' +
//                ", series='" + series + '\'' +
//                ", modelName='" + modelName + '\'' +
//                ", name='" + encodeName + '\'' +
//                ", title='" + title + '\'' +
//                ", gender='" + gender + '\'' +
//                ", mobile='" + encodeMobile + '\'' +
//                ", cmcCampaignId='" + cmcCampaignId + '\'' +
//                ", transferTime=" + transferTime +
//                ", pushTimes=" + pushTimes +
//                '}';
//    }
//
//    public String getCustomerId() {
//        return customerId;
//    }
//
//    public void setCustomerId(String customerId) {
//        this.customerId = customerId;
//    }
//
//    public String getRequestId() {
//        return requestId;
//    }
//
//    public void setRequestId(String requestId) {
//        this.requestId = requestId;
//    }
//
//    public String getBusinessId() {
//        return businessId;
//    }
//
//    public void setBusinessId(String businessId) {
//        this.businessId = businessId;
//    }
//
//    public String getSurveyId() {
//        return surveyId;
//    }
//
//    public void setSurveyId(String surveyId) {
//        this.surveyId = surveyId;
//    }
//
//    public String getTitle() {
//        return title;
//    }
//
//    public void setTitle(String title) {
//        this.title = title;
//    }
//
//    public String getDealerName() {
//        return dealerName;
//    }
//
//    public void setDealerName(String dealerName) {
//        this.dealerName = dealerName;
//    }
//
//
//    public String getBrand() {
//        return brand;
//    }
//
//    public void setBrand(String brand) {
//        this.brand = brand;
//    }
//
//    public String getSeries() {
//        return series;
//    }
//
//    public void setSeries(String series) {
//        this.series = series;
//    }
//
//    public String getModelName() {
//        return modelName;
//    }
//
//    public void setModelName(String modelName) {
//        this.modelName = modelName;
//    }
//
//    public String getName() {
//        return name;
//    }
//
//    public void setName(String name) {
//        this.name = name;
//    }
//
//    public String getGender() {
//        return gender;
//    }
//
//    public void setGender(String gender) {
//        this.gender = gender;
//    }
//
//    public String getMobile() {
//        return mobile;
//    }
//
//    public void setMobile(String mobile) {
//        this.mobile = mobile;
//    }
//
//    public String getCmcCampaignId() {
//        return cmcCampaignId;
//    }
//
//    public void setCmcCampaignId(String cmcCampaignId) {
//        this.cmcCampaignId = cmcCampaignId;
//    }
//
//    public String getDealerCode() {
//        return dealerCode;
//    }
//
//    public void setDealerCode(String dealerCode) {
//        this.dealerCode = dealerCode;
//    }
//
//    public Integer getPushTimes() {
//        return pushTimes;
//    }
//
//    public void setPushTimes(Integer pushTimes) {
//        this.pushTimes = pushTimes;
//    }
//
//    public String getCarLastVisit() {
//        return carLastVisit;
//    }
//
//    public void setCarLastVisit(String carLastVisit) {
//        this.carLastVisit = carLastVisit;
//    }
//
//    public String getTransferTime() {
//        return transferTime;
//    }
//
//    public void setTransferTime(String transferTime) {
//        this.transferTime = transferTime;
//    }
//}
