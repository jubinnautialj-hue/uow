import groovy.json.JsonSlurper
import groovy.util.logging.Slf4j
import org.apache.http.HttpResponse
import org.apache.http.client.HttpClient
import org.apache.http.client.methods.HttpGet
import org.apache.http.impl.client.HttpClientBuilder
import org.junit.Test

@Slf4j
class CampaignTest {

    @Test
    void a() {
        String s = "{\n" +
                "  \"totalRecords\": 27519,\n" +
                "  \"rows\": [\n" +
                "    {\n" +
                "      \"goods.uuid\": \"1db40d17d7d5f9500b5d2358ca6d9cb9@420190427000000\",\n" +
                "      \"id\": \"1\"\n" +
                "    },\n" +
                "    {\n" +
                "      \"goods.uuid\": \"4117258554eba99275e7f42b42780958@420180725000000\",\n" +
                "      \"id\": \"2\"\n" +
                "    }\n" +
                "  ],\n" +
                "  \"records\": 465,\n" +
                "  \"tenantId\": 2,\n" +
                "  \"taskId\": \"c33c93f9e69c455e911e155d17832b30\",\n" +
                "  \"requestId\": \"b15e77ca349b41008f3336f2660f6556\",\n" +
                "  \"upstream\": \"spark_customer_extractor\"\n" +
                "}"
        def parser = new JsonSlurper()
        def replyList = parser.parseText(s) as Map
        def vins = replyList.rows.collect { it."goods.uuid" }

    }

    @Test
    void b() {
        def resp = image()
        println(resp)
    }

    def image() {
        def url = "https://uow-dev-cdn.lingyue-digital.com/image/12cd933703f74ac4a3b507057bf15ef5"

        log.info("Get image From url : $url")
        HttpClient httpClient = HttpClientBuilder.create().build()
        HttpGet httpGet = new HttpGet(url)
        HttpResponse resp = httpClient.execute(httpGet)
        def entity = resp.entity
        def ips
        def result
        try {
            if (resp.statusLine.statusCode == 200) {
                ips = entity.content
//                File fileImage = new File("/Users/Look/Working/BMW-UOW/uow-xcc-push/src/test/groovy", "12cd933703f74ac4a3b507057bf15ef5.jpg")
//                fileImage.append(ips.bytes)
                result = ips.bytes
            } else {
                log.warn("get image by failed ${resp.statusLine.statusCode}")
            }
        } catch (Exception e) {
            log.info("get image by common failed:${e.message}")
        } finally {
            if (ips) {
                ips.close()
            }
        }
        return result
    }
}
