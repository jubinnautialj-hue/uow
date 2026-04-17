package uow.email.adapter.util;

import java.util.UUID;

/**
 * @Author jitao
 * @create 2021/12/23 12:06
 */
public final class IdUtils {

    private IdUtils() {
    }

    public static String uuid() {
        return UUID.randomUUID().toString().replace("-", "").toLowerCase();
    }
}
