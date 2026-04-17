package uow.email.adapter.config;

/**
 * @Author jitao
 * @create 2021/12/23 16:02
 */
public interface RedisKeys {
    String IDEMPOTENT = "uow:ea:idmp:%s:%s";
}
