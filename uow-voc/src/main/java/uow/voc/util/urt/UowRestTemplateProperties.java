package uow.voc.util.urt;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * @Author jitao
 * @create 2022/3/15 15:22
 */

@Component
@ConfigurationProperties(prefix = "uow-rest-template")
public class UowRestTemplateProperties {
    private Integer connectTimeoutMs = 10000;
    private Integer connectionRequestTimeoutMs = 10000;
    private Integer readTimeoutMs = 60000;
    private PoolConfig pool = new PoolConfig();

    @Override
    public String toString() {
        return "UowRestTemplateProperties{" +
                "connectTimeoutMs=" + connectTimeoutMs +
                ", connectionRequestTimeoutMs=" + connectionRequestTimeoutMs +
                ", readTimeoutMs=" + readTimeoutMs +
                ", pool=" + pool +
                '}';
    }

    public Integer getConnectTimeoutMs() {
        return connectTimeoutMs;
    }

    public void setConnectTimeoutMs(Integer connectTimeoutMs) {
        this.connectTimeoutMs = connectTimeoutMs;
    }

    public Integer getConnectionRequestTimeoutMs() {
        return connectionRequestTimeoutMs;
    }

    public void setConnectionRequestTimeoutMs(Integer connectionRequestTimeoutMs) {
        this.connectionRequestTimeoutMs = connectionRequestTimeoutMs;
    }

    public Integer getReadTimeoutMs() {
        return readTimeoutMs;
    }

    public void setReadTimeoutMs(Integer readTimeoutMs) {
        this.readTimeoutMs = readTimeoutMs;
    }

    public PoolConfig getPool() {
        return pool;
    }

    public void setPool(PoolConfig pool) {
        this.pool = pool;
    }

    public static class PoolConfig {
        private Integer maxTotal = 200;
        private Integer defaultMaxPerRoute = 20;
        private Integer validateAfterInactivityMs = 10000;

        @Override
        public String toString() {
            return "PoolConfig{" +
                    "maxTotal=" + maxTotal +
                    ", defaultMaxPerRoute=" + defaultMaxPerRoute +
                    ", validateAfterInactivityMs=" + validateAfterInactivityMs +
                    '}';
        }

        public Integer getMaxTotal() {
            return maxTotal;
        }

        public void setMaxTotal(Integer maxTotal) {
            this.maxTotal = maxTotal;
        }

        public Integer getDefaultMaxPerRoute() {
            return defaultMaxPerRoute;
        }

        public void setDefaultMaxPerRoute(Integer defaultMaxPerRoute) {
            this.defaultMaxPerRoute = defaultMaxPerRoute;
        }

        public Integer getValidateAfterInactivityMs() {
            return validateAfterInactivityMs;
        }

        public void setValidateAfterInactivityMs(Integer validateAfterInactivityMs) {
            this.validateAfterInactivityMs = validateAfterInactivityMs;
        }
    }
}
