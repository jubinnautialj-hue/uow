package uow.voc.util;

/**
 * @Author jitao
 * @create 2022/6/9 20:36
 */
public final class NumberUtils {

    private NumberUtils() {
    }

    public static int toInt(String str, int defaultValue) {
        if (StringUtils.isNullOrEmpty(str)) {
            return defaultValue;
        }

        try {
            return Integer.parseInt(str);
        } catch (final NumberFormatException ignored) {
            return defaultValue;
        }
    }

    public static int toInt(Object obj, int defaultValue) {
        return toInt(StringUtils.toString(obj, false), defaultValue);
    }
}
