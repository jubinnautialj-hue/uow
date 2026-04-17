package common;

import org.apache.commons.codec.binary.Base64;
import org.apache.http.HttpEntity;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.client.methods.HttpPut;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.io.IOException;
import java.nio.charset.Charset;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Map;
import java.util.TimeZone;

/**
 * 利用HttpClient进行post请求的工具类
 * @ClassName: HttpClientUtil
 *
 */
public class HttpClientUtil {

    private static final Logger log = LoggerFactory.getLogger(HttpClientUtil.class);


    //发送post请求 携带json数据的
    public static String doPostV2(String url, String data,String appId,String secretKey) throws Exception {


        String httpVerb = "post";
        String contentType = "application/json";
        String version = "v1";

        SimpleDateFormat utcFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'");
        utcFormat.setTimeZone(TimeZone.getTimeZone("UTC"));

        String currentDate = utcFormat.format(new Date());

        CloseableHttpClient httpClient = HttpClients.createDefault();
        HttpPost httpPost = new HttpPost(url);
        //2.1设置请求头 发送的是json数据格式
        httpPost.addHeader("Content-Type", "application/json");
        httpPost.setHeader("x-bmw-date", currentDate);
        httpPost.setHeader("x-bmw-signature-version", "v1");
        String sign =  getStringToSign(httpVerb, contentType, currentDate, version, secretKey);
        String token = doSignatureBase64(sign, secretKey);
        StringBuilder sb = new StringBuilder("bmw");
        sb.append(":");
        sb.append(appId);
        sb.append(":");
        sb.append(token);
        httpPost.setHeader("Authorization", sb.toString());

        StringEntity entity = new StringEntity(data.toString(), Charset.forName("UTF-8"));
        entity.setContentEncoding("UTF-8");  //设置编码格式
        entity.setContentType("application/json");
        httpPost.setEntity(entity);
        CloseableHttpResponse httpResponse = null;

        log.info("doPostV2 request: url={} ,data={},auth={} ,date={}",url, data, sb.toString(),currentDate);
        try {
            httpResponse = httpClient.execute(httpPost);
            HttpEntity httpEntity = httpResponse.getEntity();
            if(httpEntity != null){
                return EntityUtils.toString(httpEntity,"UTF-8");
            } else {
                log.error("doPostV2, httpEntity is null, url={}, data={}, auth={}", url, data, sb.toString());
                return null;
            }
        } catch (Exception e) {
            log.error("doPostV2, exception, url={}, data={}, auth={}, message={}", url, data, sb.toString(), e.getMessage(), e);

            return null;
        }
    }


    public static String putForObjectV2(String url, String data,String appId,String secretKey) throws Exception {
        String result = null;


        String httpVerb = "put";
        String contentType = "application/json";
        String version = "v1";

        SimpleDateFormat utcFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'");
        utcFormat.setTimeZone(TimeZone.getTimeZone("UTC"));

        String currentDate = utcFormat.format(new Date());
        String sign =  getStringToSign(httpVerb, contentType, currentDate, version, secretKey);
        String token = doSignatureBase64(sign, secretKey);
        StringBuilder sb = new StringBuilder("bmw");
        sb.append(":");
        sb.append(appId);
        sb.append(":");
        sb.append(token);
        try {
            CloseableHttpClient httpClient = HttpClients.createDefault();
            HttpPut httpPut = new HttpPut(url);
            httpPut.addHeader("Content-Type", "application/json");
            httpPut.setHeader("x-bmw-date", currentDate);
            httpPut.setHeader("x-bmw-signature-version", "v1");
            httpPut.setHeader("Authorization", sb.toString());
            StringEntity entity = new StringEntity(data.toString(), Charset.forName("UTF-8"));
            entity.setContentEncoding("UTF-8");  //设置编码格式
            entity.setContentType("application/json");
            httpPut.setEntity(entity);
            log.info("putForObjectV2 request: url={} ,data={},auth={} ,date={}",url, data, sb.toString(),currentDate);
            CloseableHttpResponse response = httpClient.execute(httpPut);
            HttpEntity httpEntity = response.getEntity();
            if(httpEntity != null){
                result = EntityUtils.toString(httpEntity,"UTF-8");
            } else {
                log.error("putForObjectV2, httpEntity is null, url={}, data={}, auth={}", url, data, sb.toString());
            }
            response.close();
            httpClient.close();
            return result;
        } catch (Exception e) {
            log.error("putForObjectV2, exception, url={}, data={}, auth={}, message={}", url, data, sb.toString(), e.getMessage(), e);
            return result;
        }
    }

    public static String getStringToSign(String httpVerb, String contentType, String date, String version, String secretKey) {
//        StringToSign = postapplication/json20210719T05:40:01.755Zv132
        StringBuffer sb = new StringBuffer();
        sb.append(httpVerb);
        sb.append(contentType);
        sb.append(date);
        sb.append(version);
        sb.append(secretKey.length());
        return sb.toString();
    }


    public static String doSignatureBase64(String message, String secret) throws Exception {
        final String algorithm = "HmacSHA256";
        Mac hmacSha256;
        String digestBase64 = null;
        try {
            hmacSha256 = javax.crypto.Mac.getInstance(algorithm);
            byte[] keyBytes = secret.getBytes("UTF-8");
            byte[] messageBytes = message.getBytes("UTF-8");
            hmacSha256.init(new SecretKeySpec(keyBytes, 0, keyBytes.length, algorithm));
            byte[] digestBytes = hmacSha256.doFinal(messageBytes);
            digestBase64 = new String(Base64.encodeBase64(digestBytes), "UTF-8");
        } catch (Exception e) {
            log.error("签名错误", e);
        }
        return digestBase64;
    }

    //发送post请求 携带json数据的
    public static String doPost(String url, String data,String auth) {
        CloseableHttpClient httpClient = HttpClients.createDefault();
        HttpPost httpPost = new HttpPost(url);
        //2.1设置请求头 发送的是json数据格式
        httpPost.setHeader("Accept", "application/json");
        httpPost.addHeader("Content-Type", "application/json;charset=UTF-8");
        httpPost.setHeader("Connection", "Keep-Alive");
        httpPost.setHeader("User-Agent", "JPush-API-Java-Client");
        httpPost.setHeader("Authorization", auth);
        httpPost.setHeader("OauthKey", auth);

        StringEntity entity = new StringEntity(data.toString(), Charset.forName("UTF-8"));
        entity.setContentEncoding("UTF-8");  //设置编码格式
        entity.setContentType("application/json");
        httpPost.setEntity(entity);
        CloseableHttpResponse httpResponse = null;
        try {
            httpResponse = httpClient.execute(httpPost);
            HttpEntity httpEntity = httpResponse.getEntity();
            if(httpEntity != null){
                return EntityUtils.toString(httpEntity,"UTF-8");
            } else {
                log.error("doPost, httpEntity is null, url={}, data={}, auth={}", url, data, auth);

                return null;
            }
        } catch (Exception e) {
            log.error("doPost, exception, url={}, data={}, auth={}, message={}", url, data, auth, e.getMessage(), e);

            return null;
        }
    }

    //发送post请求 携带json数据的
    public static String doPost(String url, String data, Map<String,String> header) {
        CloseableHttpClient httpClient = HttpClients.createDefault();
        HttpPost httpPost = new HttpPost(url);
        for (Map.Entry<String, String> entry:header.entrySet()){
            httpPost.setHeader(entry.getKey(),entry.getValue());
        }
        StringEntity entity = new StringEntity(data.toString(), Charset.forName("UTF-8"));
        entity.setContentEncoding("UTF-8");  //设置编码格式
        entity.setContentType("application/json");
        httpPost.setEntity(entity);
        CloseableHttpResponse httpResponse = null;
        try {
            httpResponse = httpClient.execute(httpPost);
            HttpEntity httpEntity = httpResponse.getEntity();
            if(httpEntity != null){
                return EntityUtils.toString(httpEntity,"UTF-8");
            } else {
                log.error("doPost, httpEntity is null, url={}, data={}, auth={}", url, data);

                return null;
            }
        } catch (Exception e) {
            log.error("doPost, exception, url={}, data={}, auth={}, message={}", url, data, e.getMessage(), e);

            return null;
        }
    }

    public static String putForObject(String url, String data,String auth) {
        String result = null;
        try {
            CloseableHttpClient httpClient = HttpClients.createDefault();
            HttpPut httpPut = new HttpPut(url);
            httpPut.addHeader("Content-Type", "application/json;charset=UTF-8");
            httpPut.setHeader("Accept", "application/json");
            httpPut.setHeader("Authorization", auth);
            StringEntity entity = new StringEntity(data.toString(), Charset.forName("UTF-8"));
            entity.setContentEncoding("UTF-8");  //设置编码格式
            entity.setContentType("application/json");
            httpPut.setEntity(entity);
            CloseableHttpResponse response = httpClient.execute(httpPut);
            HttpEntity httpEntity = response.getEntity();
            if(httpEntity != null){
                result = EntityUtils.toString(httpEntity,"UTF-8");
            } else {
                log.error("putForObject, httpEntity is null, url={}, data={}, auth={}", url, data, auth);
            }
            response.close();
            httpClient.close();
            return result;
        } catch (Exception e) {
            log.error("doPost, exception, url={}, data={}, auth={}, message={}", url, data, auth, e.getMessage(), e);

            return result;
        }
    }
}