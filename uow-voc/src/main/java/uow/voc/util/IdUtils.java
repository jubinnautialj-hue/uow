package uow.voc.util;

import java.util.UUID;

/**
 * @Author jitao
 * @create 2022/3/14 15:54
 */
public final class IdUtils {

    private IdUtils() {
    }

    public static String uuid() {
        return UUID.randomUUID().toString().replace("-", "").toLowerCase();
    }

    public static String currentTimeMillis() {
        return String.valueOf(System.currentTimeMillis());
    }
}
