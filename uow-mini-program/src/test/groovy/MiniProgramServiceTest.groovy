import com.convertlab.cd.http.HttpClient
import org.joda.time.DateTime

class MiniProgramServiceTest {
    /**
     * uow/561b3ed3b57349c2ebd3fe60d9613024
     * @param args
     */
    static void main(String[] args) {
        try {
            def token = this.getToken()
//            def token = "eyJhbGciOiJIUzUxMiJ9.eyJzdWIiOiJ1b3dpbnQiLCJleHAiOjE2MDMxNjU0NzAsImlhdCI6MTYwMzE1ODI3MH0.m_f1fm0pRnd16jwiPx56uGj7NQ3_bV1uHCjnqP33cL8CbZ0Ga8kYDcy2WovZEZeno9yoq4y-M7NYws3kYHZLIA"
            this.sendNotification(token)
        } catch (Exception e) {
            println "HttpClientEnhancer $e"
        }
    }

    static void sendNotification(String token) {
        try {
            def url = "https://bmw-nacos-waf-int.wedochina.cn"

            def payload = [
                    "title"    : "测试推送消息",
                    "memo"     : "推送消息内容",
                    "receiver" : "oiNZm0rp7k78LGG67Kyz7mGaxslI",
                    "path"     : "",
                    "sender"   : 0,
                    "status"   : 0,
                    "type"     : 3,
                    "createdOn": new DateTime().toString("yyyy-MM-dd HH:mm:ss")]

            def headers = [Authorization: "Bearer " + token]

            def resp = HttpClient.postForObject("$url/api/osc/wxmp-service-int/rest/api/msg/addMessage", payload, headers)

            println "headers: $headers"
            println "payload: $payload"
            println "notification resp: $resp"
        } catch (Exception e) {
            println "HttpClientEnhancer $e"
        }
    }

    private static getToken() {
        def url = "https://bmw-nacos-waf-int.wedochina.cn"
        def userName = "uowint"
        def password = ""
        def payload = [userName: userName, password: password]

        def resp = HttpClient.postForObject("${url}/api/osc/auth-service-int/authorize/login", payload)
        println "payload: $payload"
        println "get token resp: $resp"
        return resp?.data ?: ""
    }

}
