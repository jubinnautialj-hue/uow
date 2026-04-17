package uow.voc.config;

/**
 * @Author jitao
 * @create 2022/3/14 14:40
 */
public interface RedisKeys {
    String IDEMPOTENT = "uow:voc:idmp:%s:%s";
}
