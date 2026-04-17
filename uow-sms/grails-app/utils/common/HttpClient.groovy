package common

import groovy.json.JsonSlurper
import org.apache.http.NameValuePair
import org.apache.http.client.entity.UrlEncodedFormEntity
import org.apache.http.client.methods.CloseableHttpResponse
import org.apache.http.client.methods.HttpPost
import org.apache.http.impl.client.HttpClients
import org.apache.http.impl.conn.PoolingHttpClientConnectionManager
import org.apache.http.message.BasicNameValuePair
import org.apache.http.util.EntityUtils

import java.nio.charset.Charset
import java.util.regex.Matcher
import java.util.regex.Pattern

/*form-data*/

class HttpClient {

    private static def client

    static {
        def cm = new PoolingHttpClientConnectionManager()
        cm.setMaxTotal(200)
        cm.setDefaultMaxPerRoute(20)

        client = HttpClients.custom().setConnectionManager(cm).build()
    }


    static def post(url, Map data) {
        HttpPost httpPost = new HttpPost(url)

        def list = new ArrayList<NameValuePair>()

        data.each { key, value ->
            list << new BasicNameValuePair(key as String, value as String)
        }

        httpPost.setEntity(new UrlEncodedFormEntity(list, Charset.forName("GB2312")))
        CloseableHttpResponse response = client.execute(httpPost)
        return new String(EntityUtils.toString(response.getEntity(),"GB2312"))
    }


    /**
     * 联调短信通道发送短信返回结果转Map
     * @param res
     * @return
     */
    static Map stringToMap(String res){
        def map =[:]
        String reg = "([^=&]+)=([^=&]*)";
        Pattern p = Pattern.compile(reg);
        Matcher m = p.matcher(res);
        while(m.find()){
            map.put(m.group(1),m.group(2))
        }
        return map
    }


    /**
     * 联调短信通道回执短信返回结果转Map
     * @param res
     * @return
     */
    static def stringToMapForReport(String res){
        def list =[]
        if(res.contains(",")&&res.contains(";")){
            def sp = res.split(";")
            sp.each {
                def sp2 = it.split(",")
                def map =[serialNumber:sp2[0],mobile:sp2[1],sendStatus:sp2[2]]
                list.add(map)
            }
        }
        return list
    }

    public static void main(String[] args) {
        String mixtureStr = "00000000000000000001,18615673311,0;00000000000000000001,18615673312,0;00000000000000000001,18615673313,0;";
        String[] mixtureArray = mixtureStr.split(",|;");
        for (String item : mixtureArray) {
            System.out.println("mixture item = "+item);
        }
    }
}
