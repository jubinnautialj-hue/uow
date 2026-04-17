import com.convertlab.redis.LettuceRedisClient
import com.convertlab.redis.RedisService
import com.convertlab.kafka.KafkaProducerService
import com.convertlab.multitenancy.CurrentTenantThreadLocal

beans = {
    currentTenant(CurrentTenantThreadLocal)
    kafkaProducerService(KafkaProducerService)
    redisService(RedisService)
    idempotentRedis(LettuceRedisClient)
}
