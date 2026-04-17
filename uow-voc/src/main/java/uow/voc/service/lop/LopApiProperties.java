package uow.voc.service.lop;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * @Author jitao
 * @create 2022/3/15 18:07
 */

@Component
@ConfigurationProperties(prefix = "lop")
public class LopApiProperties {

    private String tokenUrl;
    private String apiUrl;
    private String appid;
    private String secretKey;

    @Override
    public String toString() {
        return "SscApiProperties{" +
                "tokenUrl='" + tokenUrl + '\'' +
                ", apiUrl='" + apiUrl + '\'' +
                ", appid='" + "APPID" + '\'' +
                ", secretKey='" + "SECRETKEY" + '\'' +
                '}';
    }

    public String getTokenUrl() {
        return tokenUrl;
    }

    public void setTokenUrl(String tokenUrl) {
        this.tokenUrl = tokenUrl;
    }

    public String getApiUrl() {
        return apiUrl;
    }

    public void setApiUrl(String apiUrl) {
        this.apiUrl = apiUrl;
    }

    public String getAppid() {
        return appid;
    }

    public void setAppid(String appid) {
        this.appid = appid;
    }

    public String getSecretKey() {
        return secretKey;
    }

    public void setSecretKey(String secretKey) {
        this.secretKey = secretKey;
    }
}
