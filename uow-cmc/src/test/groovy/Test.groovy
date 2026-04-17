import java.text.DateFormat
import java.text.SimpleDateFormat

class Test {
    static void main(String[] args) {

        String str="2020-01-02 03:59:59";
        SimpleDateFormat format =  new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Date date = format.parse(str);
        //日期转时间戳（毫秒）
        long time=date.getTime()-8*3600*1000;

        println "Format To times:"+time;
        long lt=new Long(time+"");
        Date date2=new Date(lt);
        println format.format(date2);


        /*SimpleDateFormat utcFormat =new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'");//转化后UTC时间格式

        utcFormat.setTimeZone(TimeZone.getTimeZone("UTC"));

        SimpleDateFormat localFormater = (SimpleDateFormat) DateFormat.getDateTimeInstance();//解决Date.toLocaleString()过时

        Date date=localFormater.parse(str);

        println utcFormat.format(date);*/


        /*def str2="java.lang.Exception: [[cmc_campaign_start_time]]:java.text.ParseException: Unparseable date: 123";

        def result  =  str2 =~ /a*g/;
        println("截取后:"+result.group(0))
        def payload=["aa":"123","bb":[123,456,789],"cc":999];
        println payload as String;*/
        println "ssss";
    }
}
