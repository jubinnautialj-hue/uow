package uow.voc.util.urt;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.http.client.HttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.impl.conn.PoolingHttpClientConnectionManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.ClientHttpRequestFactory;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import java.util.Map;
import java.util.Optional;

/**
 * @Author jitao
 * @create 2022/3/15 11:45
 */

@Component
public class UowRestTemplate {
    private final Logger logger = LoggerFactory.getLogger(this.getClass());
    private final ObjectMapper objectMapper;
    private final RestTemplate restTemplate;

    public UowRestTemplate(ObjectMapper objectMapper,
                           UowRestTemplateProperties properties) {
        this.objectMapper = objectMapper;
        this.restTemplate = new RestTemplate(createClientHttpRequestFactory(properties));
        restTemplate.setErrorHandler(new CustomResponseErrorHandler());

        logger.info("{}", properties);
    }

    /**
     * 发送 GET 请求，返回对象
     *
     * @param url          请求的URL
     * @param headers      请求头MultiValueMap
     * @param urlVariables query 参数
     * @param valueType    返回值数据类型的 Class<T>
     * @param <T>          返回值数据类型
     * @return 返回值，出错则返回 Optional.empty()
     */
    public <T> Optional<T> getForObject(String url, MultiValueMap<String, String> headers, Map<String, ?> urlVariables, Class<T> valueType) {
        return getForObject(url, headers, urlVariables, objectMapper.constructType(valueType));
    }

    /**
     * 发送 GET 请求，返回对象
     *
     * @param url          请求的URL
     * @param headers      请求头MultiValueMap
     * @param urlVariables query 参数
     * @param valueTypeRef 返回值数据类型的 TypeReference
     * @param <T>          返回值数据类型
     * @return 返回值，出错则返回 Optional.empty()
     */
    public <T> Optional<T> getForObject(String url, MultiValueMap<String, String> headers, Map<String, ?> urlVariables, TypeReference<T> valueTypeRef) {
        return getForObject(url, headers, urlVariables, objectMapper.constructType(valueTypeRef));
    }

    /**
     * 发送 GET 请求，返回对象
     *
     * @param url          请求的URL
     * @param headers      请求头MultiValueMap
     * @param urlVariables query 参数
     * @param valueType    返回值数据类型的 JavaType
     * @param <T>          返回值数据类型
     * @return 返回值，出错则返回 Optional.empty()
     */
    public <T> Optional<T> getForObject(String url, MultiValueMap<String, String> headers, Map<String, ?> urlVariables, JavaType valueType) {
        return requestForObject(url, HttpMethod.GET, headers, null, urlVariables, valueType);
    }

    /**
     * 发送 POST 请求，返回对象
     *
     * @param url          请求的URL
     * @param headers      请求头MultiValueMap
     * @param body         请求体，可以是 String，也可以是对象，对象会被转换为 JSON 字符串
     * @param urlVariables query 参数
     * @param valueType    返回值数据类型的 Class<T>
     * @param <T>          返回值数据类型
     * @return 返回值，出错则返回 Optional.empty()
     */
    public <T> Optional<T> postForObject(String url, MultiValueMap<String, String> headers, Object body, Map<String, ?> urlVariables, Class<T> valueType) {
        return postForObject(url, headers, body, urlVariables, objectMapper.constructType(valueType));
    }

    /**
     * 发送 POST 请求，返回对象
     *
     * @param url          请求的URL
     * @param headers      请求头MultiValueMap
     * @param body         请求体，可以是 String，也可以是对象，对象会被转换为 JSON 字符串
     * @param urlVariables query 参数
     * @param valueTypeRef 返回值数据类型的 TypeReference
     * @param <T>          返回值数据类型
     * @return 返回值，出错则返回 Optional.empty()
     */
    public <T> Optional<T> postForObject(String url, MultiValueMap<String, String> headers, Object body, Map<String, ?> urlVariables, TypeReference<T> valueTypeRef) {
        return postForObject(url, headers, body, urlVariables, objectMapper.constructType(valueTypeRef));
    }

    /**
     * 发送 POST 请求，返回对象
     *
     * @param url          请求的URL
     * @param headers      请求头MultiValueMap
     * @param body         请求体，可以是 String，也可以是对象，对象会被转换为 JSON 字符串
     * @param urlVariables query 参数
     * @param valueType    返回值数据类型的 JavaType
     * @param <T>          返回值数据类型
     * @return 返回值，出错则返回 Optional.empty()
     */
    public <T> Optional<T> postForObject(String url, MultiValueMap<String, String> headers, Object body, Map<String, ?> urlVariables, JavaType valueType) {
        String bodyStr;
        if (body == null) {
            bodyStr = null;
        } else if (body instanceof String) {
            bodyStr = (String) body;
        } else {
            try {
                bodyStr = objectMapper.writeValueAsString(body);
            } catch (JsonProcessingException e) {
                logger.warn("postForObject, JsonProcessingException", e);

                return Optional.empty();
            }
        }

        return requestForObject(url, HttpMethod.POST, headers, bodyStr, urlVariables, valueType);
    }

    //------------------------------ private methods ------------------------------

    private <T> Optional<T> requestForObject(String url, HttpMethod method, MultiValueMap<String, String> headers, String body, Map<String, ?> urlVariables, JavaType valueType) {
        HttpEntity<String> httpEntity = new HttpEntity<>(body, headers);
        try {
            ResponseEntity<String> responseEntity = restTemplate.exchange(url, method, httpEntity, String.class, urlVariables);
            HttpStatus httpStatus = responseEntity.getStatusCode();
            if (httpStatus.isError()) {
                logger.error("requestForObject, url={}, method={}, headers={}, body={}, urlVariables={}, responseStatus={}, responseHeaders={}, responseBody={}",
                        url, method.name(), headers, body, urlVariables,
                        httpStatus.value(), responseEntity.getHeaders(), responseEntity.getBody());

                return Optional.empty();
            }

            if (responseEntity.hasBody()) {
                try {
                    return Optional.of(objectMapper.readValue(responseEntity.getBody(), valueType));
                } catch (JsonProcessingException e) {
                    logger.error("requestForObject, {}, url={}, method={}, headers={}, body={}, urlVariables={}, responseCode={}, responseHeaders={}, responseBody={}, exception={}", e.getClass().getCanonicalName(),
                            url, method.name(), headers, body, urlVariables,
                            responseEntity.getStatusCodeValue(), responseEntity.getHeaders(), responseEntity.getBody(),
                            e.getMessage(), e);
                }
            }

            return Optional.empty();
        } catch (Exception e) {
            logger.error("requestForObject, {}, url={}, method={}, headers={}, body={}, urlVariables={}, exception={}",
                    e.getClass().getCanonicalName(), url, method.name(), headers, body, urlVariables, e.getMessage(), e);

            return Optional.empty();
        }
    }

    private ClientHttpRequestFactory createClientHttpRequestFactory(UowRestTemplateProperties properties) {
        HttpComponentsClientHttpRequestFactory factory = new HttpComponentsClientHttpRequestFactory(createHttpClient(properties));
        factory.setConnectTimeout(properties.getConnectTimeoutMs());
        factory.setConnectionRequestTimeout(properties.getConnectionRequestTimeoutMs());
        factory.setReadTimeout(properties.getReadTimeoutMs());

        return factory;
    }

    private HttpClient createHttpClient(UowRestTemplateProperties properties) {
        UowRestTemplateProperties.PoolConfig poolConfig = properties.getPool();

        PoolingHttpClientConnectionManager phccm = new PoolingHttpClientConnectionManager();
        phccm.setMaxTotal(poolConfig.getMaxTotal());
        phccm.setDefaultMaxPerRoute(poolConfig.getDefaultMaxPerRoute());
        phccm.setValidateAfterInactivity(poolConfig.getValidateAfterInactivityMs());

        return HttpClients.custom()
                .setConnectionManager(phccm)
                .build();
    }
}
