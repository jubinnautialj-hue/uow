package common

import java.text.SimpleDateFormat

class TimeUtils {
    //北京时间转UTC时间
    def static transUtcTimeFromDateStr(String time) {
        if (time) {
            SimpleDateFormat sim = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss")
            sim.setTimeZone(TimeZone.getTimeZone("Asia/Shanghai"))
            def tradeDate = sim.parse(time)
            SimpleDateFormat df1 = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'")
            df1.setTimeZone(TimeZone.getTimeZone("UTC"))
            try {
                return df1.format(tradeDate)
            } catch (Exception e) {
                return ""
            }
        }
        return ""
    }

    /**
     * 北京时间转UTC时间
     * @param time
     * @param format format 格式，如(yyyy-MM-dd HH:mm:ss  |  yyyyMMddHHmmss)
     * @return
     */
    def static transUtcTimeFromDateStr(String time, String format) {
        if (time) {
            try {
                SimpleDateFormat sim = new SimpleDateFormat(format)
                sim.setTimeZone(TimeZone.getTimeZone("Asia/Shanghai"))
                def tradeDate = sim.parse(time)
                SimpleDateFormat df1 = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'")
                df1.setTimeZone(TimeZone.getTimeZone("UTC"))
                return df1.format(tradeDate)
            } catch (Exception e) {
                return ""
            }
        }
        return ""
    }

    //UTC时间格式化
    def static transTimeFromDate(Date time) {
        if (time) {
            SimpleDateFormat df1 = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'")
            df1.setTimeZone(TimeZone.getTimeZone("UTC"))
            try {
                return df1.format(time)
            } catch (Exception e) {
                return ""
            }
        }
        return ""

    }

    /**
     * String格式时间直接转UTC格式Date
     * @param time "yyyy-MM-dd HH:mm:ss"格式时间
     * @return
     */
    def static transDateTime(String time) {
        if (time) {
            SimpleDateFormat df1 = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'")
            df1.setTimeZone(TimeZone.getTimeZone("UTC"))

            SimpleDateFormat sim = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss")
            try {
                Date datetime = sim.parse(time)
                return df1.format(datetime)
            } catch (Exception e) {
                return ""
            }
        }
        return ""

    }

    /**
     * String的UITC格式时间转北京Date
     * @param time "yyyy-MM-dd'T'HH:mm:ss'Z'"格式时间
     * @return "yyyy-MM-dd HH:mm:ss"
     */
    def static transUTCToBeijing(String time) {
        if (time) {
            try {
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'")
                def winTime = sdf.parse(time)
                SimpleDateFormat sim = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss")
                sim.setTimeZone(TimeZone.getTimeZone("Asia/Shanghai"))
                def tradeDate = sim.format(winTime)
                return tradeDate
            } catch (Exception ex) {
                return null
            }

        }
        return null

    }

    /**
     * UTC时间转北京时间字符串
     * @param date Date
     * @return format type string(yyyy-MM-dd HH:mm:ss)
     */
    def static transUTCToBeijing(Date date,String format) {
        if (date) {
            try {
                SimpleDateFormat sim = new SimpleDateFormat(format)
                sim.setTimeZone(TimeZone.getTimeZone("Asia/Shanghai"))
                def convertedDate = sim.format(date)
                return convertedDate
            } catch (Exception ex) {
                return null
            }

        }
        return null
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
    def static String strToDateFormat(String date){
        SimpleDateFormat formatter = new SimpleDateFormat("yyyyMMdd");
        formatter.setLenient(false);
        Date newDate= formatter.parse(date);
        formatter = new SimpleDateFormat("yyyy-MM-dd");
        return formatter.format(newDate);
    }
    def  static  toString(Date date) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            sdf.setTimeZone(TimeZone.getTimeZone('GMT+8:00'))

            return sdf.format(date)
        } catch (Exception e) {
        }
    }
    def  static  toYmdString(Date date) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            sdf.setTimeZone(TimeZone.getTimeZone('GMT+8:00'))
            return sdf.format(date)
        } catch (Exception e) {
        }
    }
    //日期 输出 为yyyyMMddHHmmss
    def static toYmdHmsString(String time, String format) {
        if (time) {
            try {
                SimpleDateFormat sim = new SimpleDateFormat(format)
                sim.setTimeZone(TimeZone.getTimeZone('GMT+8:00'))
                def tradeDate = sim.parse(time)
                SimpleDateFormat df1 = new SimpleDateFormat("yyyyMMddHHmmss")
                df1.setTimeZone(TimeZone.getTimeZone('GMT+8:00'))
                return df1.format(tradeDate)
            } catch (Exception e) {
                return ""
            }
        }
        return ""
    }

    def static getNearTime(String time, int num) {
        Calendar c = Calendar.getInstance();
        SimpleDateFormat sim = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        def tradeDate = sim.parse(time)
        c.setTime(tradeDate);
        //得到当前时间，+3天
        //rightNow.add(Calendar.DAY_OF_MONTH, 3);
        //如果是后退几天，就写 -天数 例如：
        c.add(Calendar.HOUR_OF_DAY, num);
        //进行时间转换
        String date = sim.format(c.getTime());
        return date;
    }
}
