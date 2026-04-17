package uow.email.adapter.util;

import java.util.List;
import java.util.function.Consumer;

/**
 * @Author jitao
 * @create 2021/12/21 15:00
 */
public final class ListUtils {

    private ListUtils() {
    }

    public static <E> void batch(List<E> list, int batchSize, Consumer<List<E>> consumer) {
        for (int i = 0, j = Math.min(batchSize, list.size());
             i < list.size();
             i += batchSize, j += batchSize) {
            consumer.accept(list.subList(i, Math.min(j, list.size())));
        }
    }
}
