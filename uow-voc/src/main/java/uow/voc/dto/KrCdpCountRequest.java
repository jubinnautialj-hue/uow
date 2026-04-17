package uow.voc.dto;

import javax.validation.constraints.NotBlank;

/**
 * @Author jitao
 * @create 2022/3/14 15:46
 */
public class KrCdpCountRequest {

    @NotBlank
    private Integer count;

    public Integer getCount() {
        return count;
    }

    public void setCount(Integer count) {
        this.count = count;
    }

    @Override
    public String toString() {
        return "KrCdpCountRequest{" +
                "count=" + count +
                '}';
    }
}
