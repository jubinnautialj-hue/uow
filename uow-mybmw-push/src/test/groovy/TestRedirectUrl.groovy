import app.AppNotificationTemplate
import grails.converters.JSON
import groovy.json.JsonSlurper
import groovy.util.logging.Slf4j
import org.junit.Test

import java.util.concurrent.ConcurrentHashMap

@Slf4j
class TestRedirectUrl {

    @Test
    void versions() {

        println "...................start";

//        def data= ["trackSource":null,"name":"testurl为空","pluginInfo":["pushType":"2","campaignType":"common","agentType":"0","agentVersionRequired":">=","agentVersion":"1.5.0","voc":false,"deepLink":"www.baidu.com"],"extras":null,"templateId":478,"type":"notification","title":"testurl为空标题","isNotification":false,"channelId":16,"content":"testurl为空消息"];
       /*def pluginInfoStr="{\"pushType\":\"2\",\"campaignType\":\"common\",\"agentType\":\"0\",\"agentVersionRequired\":\">=\",\"agentVersion\":\"1.5.0\",\"voc\":false,\"deepLink\":\"www.baidu.com\"}";
       def pluginInfoMap= new JsonSlurper().parseText(pluginInfoStr) as ConcurrentHashMap;
        //文件操作
        def baseDir=new File("E:",File.separator) //File.separator是斜线
        //写入操作  注意不是追加是覆盖写入
        File file = new File(baseDir,"test_redirecturl.txt");

        Runnable run={
            for (i in 1..<10000) {
                def deepLink = pluginInfoMap?.get("deepLink", "")
                if(deepLink){
//                    println "deepLink is: ${data?.pluginInfo?.deepLink}"
//                    file << "\ndeepLink is: ${data?.pluginInfo?.deepLink}";
                    file << "\ndeepLink is: ${deepLink}";
                }else{
//                    println "deepLink is empty: ${data?.pluginInfo?.deepLink}";
//                    file << "\ndeepLink is empty: ${data?.pluginInfo?.deepLink}";
                    file << "\ndeepLink is empty: ${deepLink}";
                }
            }
        }
        for (x in 1..300){
            new Thread(run).start();
            println "创建线程:"+x;
        }*/
        def aa = 'https%3A%2F%2Fh5-mybmw-int.bmw-emall.cn%2Fmybmwh5%2F%23%2FvocFaqPage%3FsurveyId%3D1501821241021956096%26businessId%3D${event.c_hand_overV2.attr14!""}';
        (aa =~ /\$\{([^\}]*)\}/).each { match ->
            String variable = match[1].toString()
            String key = variable.substring(0, variable.indexOf("!"))
            println key
            /*if (member.get(key)) {
                deepLink += link + it.substring(9) + "=" + member.get(key)
                link = "&"
            }else{
                if(variable){
                    String defaultValue=variable.substring(variable.indexOf('!') + 2, variable.length() - 1)?:"";
                    deepLink += link + it.substring(9) + "=" + defaultValue;
                    link = "&";
                }
            }*/
        }
        println "...................end";
    }

    void testThread(){
        def run={
            /*synchronized (this){
                sleep(100);
                println "当前线程："+Thread.currentThread().getName()+" 剩余票数："+ ticket--;
            }*/
            for (i in 1..<10) {

            }
        }
        for (x in 1..20){//创建10个线程
            def start=Thread.start(run);
            start.name="线程"+x;//定义线程名称
        }
    }

}
