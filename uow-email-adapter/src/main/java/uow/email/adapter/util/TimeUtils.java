package uow.email.adapter.util;

import java.time.*;
import java.time.format.DateTimeFormatter;

public final class TimeUtils {
    public static final ZoneId CST = ZoneId.of("Asia/Shanghai");
    public static final ZoneId UTC = ZoneOffset.UTC;
    public static final DateTimeFormatter SIMPLE_DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    public static final DateTimeFormatter DEFAULT_DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss'Z'");

    private TimeUtils() {
    }

    public static LocalDateTime cstNow() {
        return LocalDateTime.now(CST);
    }

    public static LocalDateTime utcNow() {
        return LocalDateTime.now(UTC);
    }

    public static String strUtcNow() {
        return DEFAULT_DATE_TIME_FORMATTER.format(utcNow());
    }

    public static String simpleStr(LocalDateTime ldt) {
        return SIMPLE_DATE_TIME_FORMATTER.format(ldt);
    }

    public static long getElapseMillis(Instant startInstant) {
        return Duration.between(startInstant, Instant.now()).toMillis();
    }
}
