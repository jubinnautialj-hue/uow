package uow.voc.dto;

import javax.validation.constraints.NotBlank;
import java.time.LocalDateTime;

/**
 * @Author jitao
 * @create 2022/3/14 15:46
 */
public class KrWebhookRequest {
    private String requestId;


    private String cdmId;
    @NotBlank
    private String customerId;

    private String dealerName;

    private String campaign;

    private String tenantId;

    private String brand;

    private String retailId;

    private String placeId;

    private LocalDateTime appSendTime;

    private String qClassId;


    @Override
    public String toString() {

        return "KrWebhookRequest{" +
                "requestId='" + requestId + '\'' +
                ", customerId='" + customerId + '\'' +
                ", cdmId='" + cdmId + '\'' +
                ", dealerName='" + dealerName + '\'' +
                ", campaign='" + campaign + '\'' +
                ", tenantId='" + tenantId + '\'' +
                ", brand='" + brand + '\'' +
                ", retailId='" + retailId + '\'' +
                ", placeId='" + placeId + '\'' +
                ", appSendTime='" + appSendTime + '\'' +
                ", qClassId='" + qClassId + '\'' +
                '}';
    }

    public String getRequestId() {
        return requestId;
    }

    public void setRequestId(String requestId) {
        this.requestId = requestId;
    }

    public String getCdmId() {
        return cdmId;
    }

    public void setCdmId(String cdmId) {
        this.cdmId = cdmId;
    }

    public String getCustomerId() {
        return customerId;
    }

    public void setCustomerId(String customerId) {
        this.customerId = customerId;
    }

    public String getCampaign() {
        return campaign;
    }

    public void setCampaign(String campaign) {
        this.campaign = campaign;
    }

    public String getTenantId() {
        return tenantId;
    }

    public void setTenantId(String tenantId) {
        this.tenantId = tenantId;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public String getRetailId() {
        return retailId;
    }

    public void setRetailId(String retailId) {
        this.retailId = retailId;
    }

    public String getPlaceId() {
        return placeId;
    }

    public void setPlaceId(String placeId) {
        this.placeId = placeId;
    }

    public LocalDateTime getAppSendTime() {
        return appSendTime;
    }

    public void setAppSendTime(LocalDateTime appSendTime) {
        this.appSendTime = appSendTime;
    }

    public String getqClassId() {
        return qClassId;
    }

    public void setqClassId(String qClassId) {
        this.qClassId = qClassId;
    }

    public String getDealerName() {
        return dealerName;
    }

    public void setDealerName(String dealerName) {
        this.dealerName = dealerName;
    }
}
