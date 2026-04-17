package uow.voc.util;

import java.time.LocalDate;

/**
 * @Author jitao
 * @create 2022/6/9 21:21
 */
public final class IntDateUtils {
    public static final int EPOCH = 20000000;

    private IntDateUtils() {
    }

    public static int intDate(LocalDate localDate) {
        return localDate.getYear() * 10000 + localDate.getMonthValue() * 100 + localDate.getDayOfMonth();
    }

    public static LocalDate localDate(int intDate) {
        return LocalDate.of(intDate / 10000, (intDate % 10000) / 100, intDate % 100);
    }

    public static int plusDays(int today, int plus) {
        return intDate(localDate(today).plusDays(plus));
    }

    /**
     * 日期类型int，减去 minus天 返回int
     * @param today
     * @param minus
     * @return 计算后 int型日期值
     */
    public static int minusDays(int today, int minus) {
        return intDate(localDate(today).minusDays(minus));
    }
}
