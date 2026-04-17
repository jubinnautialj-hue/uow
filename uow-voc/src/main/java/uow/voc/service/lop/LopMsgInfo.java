package uow.voc.service.lop;

/**
 * @Author jitao
 * @create 2022/3/15 20:14
 */

public class LopMsgInfo {
    private String businessId;
    private String surveyId;
    private String title;
    private String name;
    private Integer gender;
    private String mobilePhone;
    private String dealerId;
    private String dealerName;
    private String carLastVisit;
    private String brand;
    private String series;
    private String modelName;
    private Integer pushTimes;
    private String cmcCampiagnId;
    private String transferTime;



    @Override
    public String toString() {
        return "SurveyInfo{" +
                "businessId='" + businessId + '\'' +
                ", surveyId='" + surveyId + '\'' +
                ", title='" + title + '\'' +
                ", name='" + "NAME" + '\'' +
                ", gender='" + gender + '\'' +
                ", mobilePhone='" + "TELEPHONE" + '\'' +
                ", dealerName='" + dealerName + '\'' +
                ", dealerId='" + dealerId + '\'' +
                ", carLastVisit='" + carLastVisit + '\'' +
                ", brand='" + brand + '\'' +
                ", series='" + series + '\'' +
                ", modelName='" + modelName + '\'' +
                ", transferTime='" + transferTime + '\'' +
                ", cmcCampiagnId='" + cmcCampiagnId + '\'' +
                ", pushTimes='" + pushTimes + '\'' +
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

    public Integer getPushTimes() {
        return pushTimes;
    }

    public void setPushTimes(Integer pushTimes) {
        this.pushTimes = pushTimes;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getGender() {
        return gender;
    }

    public void setGender(Integer gender) {
        this.gender = gender;
    }

    public String getMobilePhone() {
        return mobilePhone;
    }

    public void setMobilePhone(String mobilePhone) {
        this.mobilePhone = mobilePhone;
    }

    public String getDealerId() {
        return dealerId;
    }

    public void setDealerId(String dealerId) {
        this.dealerId = dealerId;
    }

    public String getCarLastVisit() {
        return carLastVisit;
    }

    public void setCarLastVisit(String carLastVisit) {
        this.carLastVisit = carLastVisit;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public String getSeries() {
        return series;
    }

    public void setSeries(String series) {
        this.series = series;
    }

    public String getModelName() {
        return modelName;
    }

    public void setModelName(String modelName) {
        this.modelName = modelName;
    }

    public String getCmcCampiagnId() {
        return cmcCampiagnId;
    }

    public void setCmcCampiagnId(String cmcCampiagnId) {
        this.cmcCampiagnId = cmcCampiagnId;
    }

    public String getTransferTime() {
        return transferTime;
    }

    public void setTransferTime(String transferTime) {
        this.transferTime = transferTime;
    }
}
