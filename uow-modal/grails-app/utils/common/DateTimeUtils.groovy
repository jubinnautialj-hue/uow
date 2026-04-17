package common

import org.joda.time.DateTime

import java.sql.Time
import java.text.DateFormat
import java.text.ParseException
import java.text.SimpleDateFormat

import static java.util.Calendar.HOUR_OF_DAY
import static java.util.Calendar.YEAR

/**
 * Created by jianghong on 2016/11/7.
 */
class DateTimeUtils {

    static formatStrings = [
            "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
            "yyyy-MM-dd'T'HH:mm:ss'Z'",
            "yyyy-MM-dd'T'HH:mm:ss.SSS",
            "yyyy-MM-dd'T'HH:mm:ss",
            "yyyy-MM-dd HH:mm:ss.SSS",
            "yyyy-MM-dd HH:mm:ss",
            "yyyy/MM/dd HH:mm:ss.SSS",
            "yyyy/MM/dd HH:mm:ss",
            "yyyy-MM-dd",
            "yyyy/MM/dd"
    ]

    static String format(Date date){
        return date.getTime()
    }

    static Date parse(Date date) {
        return date
    }

    static Date parse(String dateString) {
        for (formatString in formatStrings) {
            try {
                return new SimpleDateFormat(formatString).parse(dateString)
            } catch (ParseException e) {}
        }
    }

    static def parseDatetoTime(String dateString) {
        for (formatString in formatStrings) {
            try {
                SimpleDateFormat simpleDateFormat = new SimpleDateFormat(formatString)
                simpleDateFormat.setTimeZone(TimeZone.getTimeZone("UTC"))
                Date date = simpleDateFormat.parse(dateString)
                return date.getTime()
            } catch (ParseException e) {}
        }
    }

    static Date parse(String format, String dateString) {
        try {
            return new SimpleDateFormat(format).parse(dateString)
        } catch (ParseException e) {
        }
    }

    static Date dateParse(String dateString) {
        for (formatString in formatStrings) {
            try {
                SimpleDateFormat df = new SimpleDateFormat(formatString)
                df.setTimeZone(TimeZone.getTimeZone("GMT"))
                return df.parse(dateString)
            } catch (ParseException e) {}
        }
    }

    static String utcStringWithMillis(Date date) {
        DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'")
        return dateFormat.format(date)
    }

    final static def getNowWithSecond(){
        SimpleDateFormat df = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'")
        df.setTimeZone(TimeZone.getTimeZone("UTC"))
        return df.format(new Date())
    }

    static def getNowWithMillisecond(){
        SimpleDateFormat df = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'")
        df.setTimeZone(TimeZone.getTimeZone("UTC"))
        return df.format(new Date())
    }

	static Date addHours(date, hours){
		DateTime jodaTime = new DateTime(date)
		def newTime = jodaTime.plusHours(hours)
		return newTime.toDate()
	}
    static dateTimeString(Date date) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'")
        return sdf.format(date)
    }

    static dataStringWithTimeZone(Date date,TimeZone timeZone){
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd")
        sdf.setTimeZone(timeZone)
        return sdf.format(date)
    }

    static dateString(Date date) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd")
        return sdf.format(date)
    }

    static String formatDate(String date){
        if (date ==~ /^\d{4}-\d\d?-\d\d?$/){
            return date
        }
        if (date ==~ /^\d{4}-\d\d?$/){
            return ("$date-01" as String)
        }
        if (date ==~ /^\d{4}$/){
            return ("$date-01-01" as String)
        }
        if (date ==~ /^\d\d?-\d\d?$/){
            def currentYear = new Date()[YEAR]
            return ("$currentYear-$date" as String)
        }
        return date
    }

    static Date getDateWithDefault(msgDate) {
        Date date = parse(msgDate)
        if(!date){
            date = new Date()
        }
        return date
    }

    final static def getFormatTimeStamp(String time){

        try {
            SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'")
            simpleDateFormat.setTimeZone(TimeZone.getTimeZone("GMT"))
            Date date = simpleDateFormat.parse(time)
            return date.format("yyyy-MM-dd HH:mm:ss")
        } catch (ParseException e) {}

    }


    final static def getFormatDate(String time){

        try {
            SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'")
            simpleDateFormat.setTimeZone(TimeZone.getTimeZone("GMT"))
            Date date = simpleDateFormat.parse(time)
            return date.format("yyyy-MM-dd")
        } catch (ParseException e) {}

    }

    static String getCurrentDateStr(String format="yyyy-MM-dd HH:mm:ss"){
        try {
            SimpleDateFormat simpleDateFormat = new SimpleDateFormat(format)
            simpleDateFormat.setTimeZone(TimeZone.getTimeZone("UTC"))
            return simpleDateFormat.format(new Date())
        } catch (ParseException e) {}

    }

    static def parseDate(String dateStr) {
        if (!dateStr ==~ /^\d{4}-\d\d?-\d\d?$/) {
            throw new RuntimeException("invalid date string $dateStr")
        }
        def sdf = new SimpleDateFormat("yyyy-MM-dd")
        sdf.setLenient(false)
        sdf.parse(dateStr)
    }

    static def parseDateTime(String dateStr) {
        def sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'")
        sdf.setLenient(false)
        sdf.parse(dateStr)
    }

    final static def getDate(String time) {
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss")
        simpleDateFormat.setTimeZone(TimeZone.getTimeZone("UTC"))
        return simpleDateFormat.format(new Date(Long.valueOf(time)))
    }

    static void main(String[] args) {
        println "start"
//        println DateTimeUtils.parse(formatStrings[5],"2022-06-05 11:34:25")
//        println new Date().format(formatStrings[3])
        println DateTimeUtils.formatStrings[5]
    }
}
