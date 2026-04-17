package uow.voc.domain;

import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;
import uow.voc.config.TableNames;

@Table(TableNames.KR_BLACKLIST)
public class KrBlacklist extends BaseEntity {

    @Column("cdm_id")
    private String cdmId;

    @Column("dealer_id")
    private String dealerId;

    @Column("pday")
    private Integer pday;

    @Column("valid")
    private int valid;

    public KrBlacklist() {
    }

    public KrBlacklist(int tenantId, String cdmId, String dealerId) {
        this.setTenantId(tenantId);
        this.setCdmId(cdmId);
        this.setDealerId(dealerId);
        this.setPday(pday);
        this.setValid(valid);
    }

    @Override
    public String toString() {
        return super.toString() + "KrBlacklist{" +
                "cdmId='" + cdmId + '\'' +
                ", dealerId='" + dealerId + '\'' +
                ", pday=" + pday +
                ", valid=" + valid +
                '}';
    }

    public String getCdmId() {
        return cdmId;
    }

    public void setCdmId(String cdmId) {
        this.cdmId = cdmId;
    }

    public String getDealerId() {
        return dealerId;
    }

    public void setDealerId(String dealerId) {
        this.dealerId = dealerId;
    }

    public Integer getPday() {
        return pday;
    }

    public void setPday(Integer pday) {
        this.pday = pday;
    }

    public int getValid() {
        return valid;
    }

    public void setValid(int valid) {
        this.valid = valid;
    }
}
