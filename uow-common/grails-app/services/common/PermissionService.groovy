package common


import groovy.util.logging.Slf4j
import org.springframework.http.*
import org.springframework.web.client.RestTemplate

@Slf4j
class PermissionService {

    def serviceMethod() {

    }
    /*
       发送http get 请求
       url: 请求地址
       reqStr: 参数
       header: 请求头
    * */

    def resp(String url, String reqStr, Map header) {
        RestTemplate restTemplate = new RestTemplate();
        HttpHeaders headers = new HttpHeaders();
        if (header == null) {
            return null;
        }
        header.each {
            headers.add(it.key, it.value);
        }

        HttpEntity<String> requestEntity = new HttpEntity<>(reqStr, headers);
        ResponseEntity<String> resEntity = restTemplate.exchange(url.toString(), HttpMethod.GET, requestEntity, String.class);
        return resEntity.getBody();
    }
    /*
       发送http put 请求
       url: 请求地址
       reqStr: 参数
       header: 请求头
    * */

    def resp_put(String url, String reqStr, Map header) {
        /*

        *List<HttpMessageConverter<?>> messageConverters = restTemplate.getMessageConverters();
        for (int i = 0; i < messageConverters.size(); i++) {
            HttpMessageConverter<?> httpMessageConverter = messageConverters.get(i);
            if (httpMessageConverter.getClass().equals(StringHttpMessageConverter.class)) {
                messageConverters.set(i, new StringHttpMessageConverter(StandardCharsets.UTF_8));
            }
        }
        */

        MediaType type = MediaType.parseMediaType("application/json; charset=UTF-8");
        RestTemplate restTemplate = new RestTemplate();
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(type);
        if (header == null) {
            return null;
        }
        header.each {
            headers.add(it.key, it.value);
        }

        HttpEntity<String> requestEntity = new HttpEntity<>(reqStr, headers);
        ResponseEntity<String> resEntity = restTemplate.exchange(url.toString(), HttpMethod.PUT, requestEntity, String.class);
        return resEntity.getBody();
    }

    def resp_post(String url, String reqStr, Map header) {
        MediaType type = MediaType.parseMediaType("application/json; charset=UTF-8");
        RestTemplate restTemplate = new RestTemplate();
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(type);
        if (header == null) {
            return null;
        }
        header.each {
            headers.add(it.key, it.value);
        }

        HttpEntity<String> requestEntity = new HttpEntity<>(reqStr, headers);
        ResponseEntity<String> resEntity = restTemplate.exchange(url.toString(), HttpMethod.POST, requestEntity, String.class);
        return resEntity.getBody();
    }
    /*
       发送http get 请求
       url: 请求地址
       type: 返回指定类型的数据
    * */

    def <T> T resp(String url, Class<T> type) {
        RestTemplate restTemplate = new RestTemplate();
        T rep = restTemplate.getForObject(url, type);
        return rep;
    }
}
