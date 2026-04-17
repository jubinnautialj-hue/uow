package uow.voc.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * @Author jitao
 * @create 2022/6/9 20:13
 */
public class CdpKrEvent {
    public static final String MESSAGE_TYPE_DATA = "data";
    public static final String MESSAGE_TYPE_CONTROL = "control";

    @JsonProperty("messagetype")
    private String messageType;

    @JsonProperty("eventtype")
    private String eventType;

    private Integer pday;
    private Map<String, Object> context = Collections.emptyMap();

    // data only
    private String id;

    @JsonProperty("oneid")
    private String oneId;

    @JsonProperty("oneidtype")
    private String oneIdType;

    @JsonProperty("userid")
    private String userId;

    @JsonProperty("useridtype")
    private String userIdType;

    @JsonProperty("objectid")
    private String objectId;

    @JsonProperty("objecttype")
    private String objectType;

    @JsonProperty("placeid")
    private String placeId;

    @JsonProperty("placetype")
    private String placeType;

    private Map<String, Object> extent = Collections.emptyMap();

    private List<String> label;

    @JsonProperty("event_ts")
    private Long eventTs;

    @JsonProperty("publish_ts")
    private Long publishTs;

    @JsonProperty("collect_ts")
    private Long collectTs;

    private String publisher;
    private String version;
    private String source;

    // control only
    private String status;

    @Override
    public String toString() {
        return "CdpKrEvent{" +
                "messageType='" + messageType + '\'' +
                ", eventType='" + eventType + '\'' +
                ", pday=" + pday +
                ", context=" + context +
                ", id='" + id + '\'' +
                ", oneId='" + oneId + '\'' +
                ", oneIdType='" + oneIdType + '\'' +
                ", userId='" + userId + '\'' +
                ", userIdType='" + userIdType + '\'' +
                ", objectId='" + objectId + '\'' +
                ", objectType='" + objectType + '\'' +
                ", placeId='" + placeId + '\'' +
                ", placeType='" + placeType + '\'' +
                ", extent=" + extent +
                ", label=" + label +
                ", eventTs=" + eventTs +
                ", publishTs=" + publishTs +
                ", collectTs=" + collectTs +
                ", publisher='" + publisher + '\'' +
                ", version='" + version + '\'' +
                ", source='" + source + '\'' +
                ", status='" + status + '\'' +
                '}';
    }

    public String getMessageType() {
        return messageType;
    }

    public void setMessageType(String messageType) {
        this.messageType = messageType;
    }

    public String getEventType() {
        return eventType;
    }

    public void setEventType(String eventType) {
        this.eventType = eventType;
    }

    public Integer getPday() {
        return pday;
    }

    public void setPday(Integer pday) {
        this.pday = pday;
    }

    public Map<String, Object> getContext() {
        return context;
    }

    public void setContext(Map<String, Object> context) {
        this.context = context;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getOneId() {
        return oneId;
    }

    public void setOneId(String oneId) {
        this.oneId = oneId;
    }

    public String getOneIdType() {
        return oneIdType;
    }

    public void setOneIdType(String oneIdType) {
        this.oneIdType = oneIdType;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getUserIdType() {
        return userIdType;
    }

    public void setUserIdType(String userIdType) {
        this.userIdType = userIdType;
    }

    public String getObjectId() {
        return objectId;
    }

    public void setObjectId(String objectId) {
        this.objectId = objectId;
    }

    public String getObjectType() {
        return objectType;
    }

    public void setObjectType(String objectType) {
        this.objectType = objectType;
    }

    public String getPlaceId() {
        return placeId;
    }

    public void setPlaceId(String placeId) {
        this.placeId = placeId;
    }

    public String getPlaceType() {
        return placeType;
    }

    public void setPlaceType(String placeType) {
        this.placeType = placeType;
    }

    public Map<String, Object> getExtent() {
        return extent;
    }

    public void setExtent(Map<String, Object> extent) {
        this.extent = extent;
    }

    public List<String> getLabel() {
        return label;
    }

    public void setLabel(List<String> label) {
        this.label = label;
    }

    public Long getEventTs() {
        return eventTs;
    }

    public void setEventTs(Long eventTs) {
        this.eventTs = eventTs;
    }

    public Long getPublishTs() {
        return publishTs;
    }

    public void setPublishTs(Long publishTs) {
        this.publishTs = publishTs;
    }

    public Long getCollectTs() {
        return collectTs;
    }

    public void setCollectTs(Long collectTs) {
        this.collectTs = collectTs;
    }

    public String getPublisher() {
        return publisher;
    }

    public void setPublisher(String publisher) {
        this.publisher = publisher;
    }

    public String getVersion() {
        return version;
    }

    public void setVersion(String version) {
        this.version = version;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
