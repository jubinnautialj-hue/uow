import groovy.json.JsonSlurper
import groovy.util.logging.Slf4j
import org.joda.time.DateTime
import org.junit.Test
import org.springframework.http.HttpEntity
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpMethod
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.web.client.RestTemplate

import java.util.concurrent.ConcurrentHashMap

@Slf4j
class Test {

    @org.junit.Test
    void versions() {
        println "start ...."
        /*def msg="{\"id\":617,\"loginName\":\"user1634176645846\",\"img\":null,\"name\":\"苏腾跃\",\"email\":\"136738189@qq.com\",\"wxOpenId\":null,\"company\":\"冒烟测试\",\"showDemoProp\":false,\"expTemplateFlag\":false,\"phone\":null,\"dateCreated\":\"2021-10-14T01:57:26Z\",\"firstLogin\":false,\"isAdmin\":false,\"tenantAdmin\":false,\"permissions\":[\"/dist/index.html\",\"customerOperation.exportcleartext\",\"extension_banner.read\",\"extension_modal.read\",\"extension_screenad.read\",\"homepage.read\",\"appPush.create\",\"appPush.delete\",\"appPush.read\",\"appPush.send\",\"appPush.share\",\"appPush.write\",\"customer.read\",\"list.read\"],\"product\":\"dmhub\",\"emailVerified\":true,\"phoneVerified\":null,\"showOnboardPage\":false,\"eulaAccepted\":true,\"visitedSettingPage\":null,\"type\":\"test\",\"userType\":\"normal\",\"tenantId\":2,\"status\":\"forever\",\"daysEnd\":16,\"loyaltyEnabled\":false,\"appPushEnabled\":false,\"secondaryLanguage\":\"\",\"log\":\"not enable\"}";
        msg = msg.replaceAll("null","\"\"");
        println msg;
        def resData = new JsonSlurper().parseText(msg) as ConcurrentHashMap;
        println resData;
        println resData.containsKey("isAdmin")
        println resData.get("permissions")
        println resData.getClass();*/

    }

    def resp_put(String url,String reqStr,Map header){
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
        headers.setContentType(type)
        if(header == null){
            return null;
        }
        header.each {
            headers.add(it.key,it.value);
        }

        HttpEntity<String> requestEntity = new HttpEntity<>(reqStr, headers);
        ResponseEntity<String> resEntity = restTemplate.exchange(url.toString(), HttpMethod.PUT, requestEntity, String.class);
        return resEntity.getBody();
    }
    /*def versions(agentVersion) {
        def agentVersions = []

        agentVersion.find { it -> it?.name == "agentVersion" }?.options?.each { it ->
            agentVersions << it.key
        }
        return agentVersions.sort()
    }*/


    @org.junit.Test
    void test1() {
        def customerIds =""
        customerIds +="aaa"
        customerIds +="bbb"
        customerIds +="ccc"
        println customerIds;
    }
}
