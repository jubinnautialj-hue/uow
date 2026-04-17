package uow.voc.util;

/**
 * @Author jitao
 * @create 2022/3/14 14:39
 */
public final class StringUtils {

    private StringUtils() {
    }

    public static boolean isNullOrEmpty(String str) {
        return str == null || str.isEmpty();
    }

    public static boolean isNotNullOrEmpty(String str) {
        return !isNullOrEmpty(str);
    }

    public static String nullToEmpty(String src) {
        if (src == null) {
            return "";
        }

        return src;
    }

    public static String emptyToNull(String src) {
        if (src == null || src.isEmpty()) {
            return null;
        }

        return src;
    }

    public static String toString(Object obj, boolean nullString) {
        if (obj == null) {
            return nullString ? "null" : null;
        }

        return obj.toString();
    }
}
