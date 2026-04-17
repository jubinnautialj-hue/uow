package common

class NumberUtils {
    static Object strNumber(Object obj) {
        if (obj instanceof Integer) {
            Integer i = (Integer) obj;

            return String.valueOf(i);
        } else if (obj instanceof Long) {
            Long l = (Long) obj;

            return String.valueOf(l);
        } else {
            return obj;
        }
    }
}
