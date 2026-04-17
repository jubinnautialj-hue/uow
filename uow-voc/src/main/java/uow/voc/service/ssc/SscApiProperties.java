package uow.voc.service.ssc;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * @Author jitao
 * @create 2022/3/15 18:07
 */

@Component
@ConfigurationProperties(prefix = "ssc")
public class SscApiProperties {
    private String tokenHost;
    private String apiHost;
    private String apiKey;
    private String apiSecret;
    private String bcCode;
    private String encryptKey;

    @Override
    public String toString() {
        return "SscApiProperties{" +
                "tokenHost='" + tokenHost + '\'' +
                ", apiHost='" + apiHost + '\'' +
                ", apiKey='" + "APIKEY" + '\'' +
                ", apiSecret='" + "APISECRET" + '\'' +
                ", bcCode='" + "BCCODE" + '\'' +
                ", encryptKey='" + "ENCRYPTKEY" + '\'' +
                '}';
    }

    public String getTokenHost() {
        return tokenHost;
    }

    public void setTokenHost(String tokenHost) {
        this.tokenHost = tokenHost;
    }

    public String getApiHost() {
        return apiHost;
    }

    public void setApiHost(String apiHost) {
        this.apiHost = apiHost;
    }

    public String getApiKey() {
        return apiKey;
    }

    public void setApiKey(String apiKey) {
        this.apiKey = apiKey;
    }

    public String getApiSecret() {
        return apiSecret;
    }

    public void setApiSecret(String apiSecret) {
        this.apiSecret = apiSecret;
    }

    public String getBcCode() {
        return bcCode;
    }

    public void setBcCode(String bcCode) {
        this.bcCode = bcCode;
    }

    public String getEncryptKey() {
        return encryptKey;
    }

    public void setEncryptKey(String encryptKey) {
        this.encryptKey = encryptKey;
    }
}
