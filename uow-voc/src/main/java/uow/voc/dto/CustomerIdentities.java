package uow.voc.dto;

import uow.voc.util.StringUtils;

/**
 * @Author jitao
 * @create 2022/3/14 16:46
 */
public class CustomerIdentities {
    private long customerId;
    private String cdmId;
    private String gcId;
    private String copId;

    public boolean hasCdmId() {
        return StringUtils.isNotNullOrEmpty(cdmId);
    }

    public boolean hasGcId() {
        return StringUtils.isNotNullOrEmpty(gcId);
    }

    public boolean hasCopId() {
        return StringUtils.isNotNullOrEmpty(copId);
    }

    public long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(long customerId) {
        this.customerId = customerId;
    }

    public String getCdmId() {
        return cdmId;
    }

    public void setCdmId(String cdmId) {
        this.cdmId = cdmId;
    }

    public String getGcId() {
        return gcId;
    }

    public void setGcId(String gcId) {
        this.gcId = gcId;
    }

    public String getCopId() {
        return copId;
    }

    public void setCopId(String copId) {
        this.copId = copId;
    }
}
