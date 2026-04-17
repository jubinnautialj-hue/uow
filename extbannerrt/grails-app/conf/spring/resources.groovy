import com.convertlab.cd.mqmigration.runner.KafkaDeclarer
import com.convertlab.cd.redis.RedisService
import com.convertlab.cd.utils.SchemaValidator
import com.convertlab.kafka.KafkaProducerService
import com.convertlab.multitenancy.CurrentTenantThreadLocal
import com.convertlab.multitenancy.TenantHelper
import com.convertlab.multitenancy.resolver.ThreadLocalTenantResolver
import com.convertlab.redis.LettuceRedisClient

beans = {
    currentTenant(CurrentTenantThreadLocal)
    tenantResolver(ThreadLocalTenantResolver)
    tenantHelper(TenantHelper, ref('currentTenant'))

    redisService(RedisService)

    redisClient(LettuceRedisClient)

    topicValidator(SchemaValidator)
    kafkaDeclarer(KafkaDeclarer)

    kafkaProducerService(KafkaProducerService, "extyouzan")
}
