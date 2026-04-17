package uow.email.adapter.dto;

import uow.email.adapter.util.HashUtils;
import uow.email.adapter.util.StringUtils;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Positive;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @Author jitao
 * @create 2021/12/22 11:53
 */
public class BatchSendRequest {
    private String requestId;

    @NotNull
    @Positive
    private Integer tenantId;

    private String campaignUuid;

    @NotNull
    @Positive
    private Long templateId;

    @NotBlank
    private String batchId;

    private String audienceIdType;
    private String domain;
    private List<Map<String, Object>> data;

    public BatchSendRequest shallowClone() {
        BatchSendRequest clone = new BatchSendRequest();
        clone.requestId = requestId;
        clone.tenantId = tenantId;
        clone.campaignUuid = campaignUuid;
        clone.templateId = templateId;
        clone.batchId = batchId;
        clone.audienceIdType = audienceIdType;
        clone.domain = domain;

        return clone;
    }

    @Override
    public String toString() {
        List<Map<String, Object>> customers = data.stream()
                .map(d -> {
                    Map<String, Object> newMap = new HashMap<>();
                    // 将 email 字段加密打印
                    newMap.put("_audienceId", HashUtils.md5(StringUtils.toString(d.getOrDefault("_audienceId", null), true)));
                    // 加入 id 字段，如有
                    if (d.containsKey("id")) {
                        newMap.put("id", d.get("id"));
                    }

                    return newMap;
                })
                .collect(Collectors.toList());

        return "BatchSendRequest{" +
                "requestId=" + requestId +
                ", tenantId='" + tenantId + '\'' +
                ", campaignUuid='" + campaignUuid + '\'' +
                ", templateId=" + templateId +
                ", batchId='" + batchId + '\'' +
                ", audienceIdType='" + audienceIdType + '\'' +
                ", domain='" + domain + '\'' +
                ", data=" + data +
                '}';
    }

    public String getRequestId() {
        return requestId;
    }

    public void setRequestId(String requestId) {
        this.requestId = requestId;
    }

    public Integer getTenantId() {
        return tenantId;
    }

    public void setTenantId(Integer tenantId) {
        this.tenantId = tenantId;
    }

    public String getCampaignUuid() {
        return campaignUuid;
    }

    public void setCampaignUuid(String campaignUuid) {
        this.campaignUuid = campaignUuid;
    }

    public Long getTemplateId() {
        return templateId;
    }

    public void setTemplateId(Long templateId) {
        this.templateId = templateId;
    }

    public String getBatchId() {
        return batchId;
    }

    public void setBatchId(String batchId) {
        this.batchId = batchId;
    }

    public String getAudienceIdType() {
        return audienceIdType;
    }

    public void setAudienceIdType(String audienceIdType) {
        this.audienceIdType = audienceIdType;
    }

    public String getDomain() {
        return domain;
    }

    public void setDomain(String domain) {
        this.domain = domain;
    }

    public List<Map<String, Object>> getData() {
        return data;
    }

    public void setData(List<Map<String, Object>> data) {
        this.data = data;
    }
}
