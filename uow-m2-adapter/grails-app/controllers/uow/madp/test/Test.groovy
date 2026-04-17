package uow.madp.test

import common.TimeUtils
import org.joda.time.DateTime
import org.joda.time.format.DateTimeFormat

import java.text.SimpleDateFormat

class Test {
    public static void main(String[] args) {
        def  eventDate=DateTime.now().toString("yyyy-MM-dd HH:mm:ss");
        println(eventDate)
        def  ww=DateTime.parse(eventDate, DateTimeFormat.forPattern("yyyy-MM-dd HH:mm:ss"))
        println(ww)
        def  eeee=DateTime.parse(eventDate, DateTimeFormat.forPattern("yyyy-MM-dd HH:mm:ss")).plusHours(-8)
        println(eeee)
    }
}
