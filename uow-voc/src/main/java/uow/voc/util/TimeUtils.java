package uow.voc.util;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

/**
 * @Author jitao
 * @create 2022/3/16 17:03
 */
public final class TimeUtils {
    public static final ZoneId CST = ZoneId.of("Asia/Shanghai");
    public static final ZoneId GTM = ZoneId.of("Etc/GMT");
    public static final DateTimeFormatter DEFAULT_DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    public static final DateTimeFormatter DEFAULT_DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private TimeUtils() {
    }

    public static LocalDateTime cstNow() {
        return LocalDateTime.now(CST);
    }

    public static LocalDateTime gtmNow() {
        return LocalDateTime.now(GTM);
    }
    public static String format(LocalDateTime ldt) {
        return DEFAULT_DATE_TIME_FORMATTER.format(ldt);
    }

    public static LocalDate parseDate(String str) {
        if (StringUtils.isNullOrEmpty(str)) {
            return null;
        }

        return LocalDate.parse(str, DEFAULT_DATE_FORMATTER);
    }

    public static LocalDateTime timeToDateTime(String timeStr) {
        return LocalDateTime.parse(timeStr, DEFAULT_DATE_TIME_FORMATTER);
    }

    public static String utcTolocalStr(String utcStr) {
        ZonedDateTime parse = ZonedDateTime.parse(utcStr);
        ZonedDateTime zonedDateTime = parse.withZoneSameInstant(CST);
        return zonedDateTime.format(DEFAULT_DATE_TIME_FORMATTER);
    }

    public static LocalDateTime utcToDateTime(String utcStr){
        return timeToDateTime(utcTolocalStr(utcStr));
    }

    public static long timeSecondsBetween(LocalDateTime now,LocalDateTime end){
        Objects.nonNull(now);
        Objects.nonNull(end);
        Duration duration = Duration.between(now,end);
        return duration.getSeconds();
    }

    public static void main(String[] args) {
        System.out.println("start");
        System.out.println(TimeUtils.format(TimeUtils.cstNow()));
        System.out.println(TimeUtils.format(TimeUtils.cstNow().plusHours(8)));
        System.out.println("end");
    }
}
