import com.convertlab.cd.http.HttpClient
import groovy.json.JsonSlurper
import groovy.util.logging.Slf4j
import org.apache.http.conn.ssl.NoopHostnameVerifier
import org.apache.http.conn.ssl.SSLConnectionSocketFactory
import org.apache.http.conn.ssl.TrustStrategy
import org.apache.http.entity.ContentType
import org.apache.http.entity.mime.MultipartEntityBuilder
import org.apache.http.impl.client.CloseableHttpClient
import org.apache.http.impl.client.HttpClients
import org.apache.http.ssl.SSLContextBuilder
import org.joda.time.DateTime
import org.junit.Test

import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec
import javax.net.ssl.HostnameVerifier
import javax.net.ssl.SSLContext
import java.nio.charset.StandardCharsets
import org.apache.http.client.methods.HttpPost

import java.security.KeyManagementException
import java.security.KeyStoreException
import java.security.NoSuchAlgorithmException

@Slf4j
class HeaderTest {

    @Test
    void getHeader() {
        devHeader()
//        prodHeader()
    }

    def devHeader() {
        def accessId = "ly3dba75f7c7504a"
        def user = "U0005567"
        def accessKey = "8b41138b91db4b2f8dd3a2316852ce03"
        def timestamp = new DateTime().millis
        def sign = hmacSHA256("accessId=${accessId}&userId=${user}&time=${timestamp}&accessKey=${accessKey}", accessKey)
        def header = [accessId: accessId, userId: user, time: timestamp.toString(), sign: sign]
        println header
    }

    def prodHeader() {
        def accessId = "ly5aef9ba852ad42"
        def user = "uf200709"
        def accessKey = "98aaf985ceaa4efab2f1c2b5a720f082"
        def timestamp = new DateTime().millis
        def sign = hmacSHA256("accessId=${accessId}&userId=${user}&time=${timestamp}&accessKey=${accessKey}", accessKey)
        def header = [accessId: accessId, userId: user, time: timestamp.toString(), sign: sign]
        println header
    }

    String hmacSHA256(String data, String key) throws Exception {
        Mac sha256_HMAC = Mac.getInstance("HmacSHA256");
        SecretKeySpec secret_key = new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
        sha256_HMAC.init(secret_key);
        byte[] array = sha256_HMAC.doFinal(data.getBytes(StandardCharsets.UTF_8));
        StringBuilder sb = new StringBuilder();
        for (byte item : array) {
            sb.append(Integer.toHexString((item & 0xFF) | 0x100).substring(1, 3));
        }
        return sb.toString().toUpperCase();
    }

    @Test
    void uploadImage() {
        def imageName = "e8f1604102254352a59302e610ce0a76"
        def imageRestUrl = "http://localhost:18023/campaigns/api/v2/image-infos"
        byte[] imageBytes = []
        def ips
        def result
        try {
            def httpClient = createSSLClientDefault()
            HttpPost httpPost = new HttpPost(imageRestUrl)
            MultipartEntityBuilder meb = MultipartEntityBuilder.create()
            meb.addBinaryBody("imageFile", imageBytes, ContentType.MULTIPART_FORM_DATA, imageName)
            org.apache.http.HttpEntity httpEntity = meb.build()

            httpPost.setEntity(httpEntity)

            log.info("upload image ${imageName} ${httpPost.getAllHeaders()}")
            log.info("upload image ${imageName} ${imageRestUrl}")

            def resp = httpClient.execute(httpPost)

            if (resp.statusLine.statusCode == 200) {
                ips = resp.entity.content
                result = new JsonSlurper().parse(ips)
            } else {
                log.info("upload image ${imageName} ${imageRestUrl} failed ${resp.statusLine.statusCode}")
            }

        } catch (Exception e) {
            log.error("upload image ${imageName} failed:${e.message}", e)
        } finally {
            if (ips) {
                ips.close()
            }
        }
        println result
    }

    def CloseableHttpClient createSSLClientDefault() {
        try {
            SSLContext sslContext = new SSLContextBuilder().loadTrustMaterial(null, new TrustStrategy() {
                // 信任所有
                public boolean isTrusted(java.security.cert.X509Certificate[] arg0, String arg1)
                        throws java.security.cert.CertificateException {

                    return true;
                }
            }).build();
            HostnameVerifier hostnameVerifier = NoopHostnameVerifier.INSTANCE;
            SSLConnectionSocketFactory sslsf = new SSLConnectionSocketFactory(sslContext, hostnameVerifier);
            return HttpClients.custom().setSSLSocketFactory(sslsf).build();
        } catch (KeyManagementException e) {
            e.printStackTrace();
        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
        } catch (KeyStoreException e) {
            e.printStackTrace();
        }
        return HttpClients.createDefault();
    }

    @Test
    void statistics() {

        def header = [Authorization: "asad"]
        def statisticsRestUrl = "http://localhost:18023/statistics/api/v1/activities/conversion-rates"
        def object = HttpClient.getForObject(statisticsRestUrl + "/" + 875, header)
        println object
    }
}
