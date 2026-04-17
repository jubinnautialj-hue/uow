package common

import freemarker.core.ParseException
import org.joda.time.DateTime

import java.text.SimpleDateFormat

class DataUtils {

    //返回时间-- 根据输入时间 返回前几天时间零分零秒
    //-- date 时间  amount -1 当前时间前一天 昨天，数值依次递增
    // 例如   date = 2021-11-11 15:03:44  amount -1  return  2021-11-10 15:03:45
    public static Date add(Date date, int amount) {
        if (date == null) {
            throw new IllegalArgumentException("The date must not be null");
        }
        Calendar c = Calendar.getInstance();
        c.setTime(date);
        c.add(Calendar.DAY_OF_MONTH, amount);
        return c.getTime();
    }

    //返回时间-- 根据输入时间 返回当前时间零分零秒
    // date 当前时间 date
    //-- 例如 2021-11-11 15:03:44  2021-11-11 00:00:00
    public static Date zeroTime(Date date) throws ParseException {
        SimpleDateFormat simp = new SimpleDateFormat("yyyy-MM-dd 00:00:00");
        SimpleDateFormat simp2 = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        return simp2.parse(simp.format(date));
    }

    //北京时间转UTC时间
    public static transUtcTimeFromDateStr = { String time ->
        if (time) {
            SimpleDateFormat sim = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss")
            sim.setTimeZone(TimeZone.getTimeZone("Asia/Shanghai"))
            def tradeDate = sim.parse(time)
            SimpleDateFormat df1 = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'")
            df1.setTimeZone(TimeZone.getTimeZone("UTC"))
            try {
                return df1.format(tradeDate).replace("Z", ".000Z")
            } catch (Exception e) {
                return ""
            }
        }
        return ""
    }

    /**
     * 将日期转为 字符串
     * @param date
     * @param format
     * @return
     */
    def static dateToString(Date date, String format) {
        if (date == null) {
            return null;
        }
        return new SimpleDateFormat(format).format(date);
    }

    /**
     *将字符串格式yyyyMMdd的字符串转为日期，格式"yyyy-MM-dd"
     *
     * @param date 日期字符串
     * @return 返回格式化的日期
     */
    def static  strToDateFormat(String date){
        SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        return formatter.parse(date);
    }

    def  static  toString(Date date) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            sdf.setTimeZone(TimeZone.getTimeZone('GMT+8:00'))

            return sdf.format(date)
        } catch (Exception e) {
        }
    }
    def  static  toStringUTC(Date date) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

            return sdf.format(date)
        } catch (Exception e) {
        }
    }




}



