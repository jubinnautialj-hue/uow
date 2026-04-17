package common

import java.text.SimpleDateFormat

/**
 * Created by zdg on 2019/7/8 下午1:13.
 */
class DateUtils {

    static def toString(Date date) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            sdf.setTimeZone(TimeZone.getTimeZone('GMT+8:00'))

            return sdf.format(date)
        } catch (Exception e) {
        }
    }

}
