package uow.voc.service.lop;

import uow.voc.dto.SaveToLopRequest;
import uow.voc.util.TimeUtils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Test {
    public static void main(String[] args) {
        System.out.println("ss");

        String dateStr = "2021-09-03T21:05:01Z";
        /*DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss'Z'");
        DateTimeFormatter formatter2 = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

        LocalDateTime beforeDate = LocalDateTime.parse(dateStr, formatter);

        String afterDateStr = formatter2.format(beforeDate);
        System.out.println(afterDateStr);
        SaveToLopRequest ss= new SaveToLopRequest();
        ss.setCarLastVisit(afterDateStr);
        System.out.println(ss);*/
        String str= "2021-09-04 05:05:01";
        String str2=TimeUtils.utcTolocalStr(dateStr);
//        System.out.println(str);

        System.out.println(TimeUtils.timeToDateTime(str));
    }
}
