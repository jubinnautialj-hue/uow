package uow.voc.dto;

import org.hibernate.validator.constraints.Range;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * @author zc
 */
public class ProtectedListRequest {

    @NotBlank
    private String type;
    private String activityType;
    private String brand;
    private String name;
    @NotNull
    @Range(message = "请输入正整数")
    private Integer page;
    @NotNull
    @Range(message = "请输入正整数")
    private Integer rows;

    @Override
    public String toString() {
        return "ProtectedListRequest{" +
                "type='" + type + '\'' +
                ", activityType='" + activityType + '\'' +
                ", brand='" + brand + '\'' +
                ", name='" + name + '\'' +
                ", page=" + page +
                ", rows=" + rows +
                '}';
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getActivityType() {
        return activityType;
    }

    public void setActivityType(String activityType) {
        this.activityType = activityType;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getPage() {
        return page;
    }

    public void setPage(Integer page) {
        this.page = page;
    }

    public Integer getRows() {
        return rows;
    }

    public void setRows(Integer rows) {
        this.rows = rows;
    }
}
