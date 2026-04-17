import common.ApiKeyUtils
import common.EncryptUtil
import org.joda.time.DateTime

import java.text.SimpleDateFormat

class TimeTest {
    public static void main(String[] args) {
        long timestamp =0;
        SimpleDateFormat df = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'");
        Date date=null;
        try{
            date=df.parse("2020-08-21T11:41:24.437Z");
        }catch (Exception e){
            e.printStackTrace();
        }
        println(date.getTime())
    }
}
