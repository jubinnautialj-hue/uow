import com.convertlab.cd.mqmigration.runner.KafkaDeclarer
import com.convertlab.cd.redis.RedisService
import com.convertlab.cd.utils.SchemaValidator
import com.convertlab.kafka.KafkaProducerService
import com.convertlab.multitenancy.CurrentTenantThreadLocal
import com.convertlab.multitenancy.TenantHelper
import com.convertlab.multitenancy.resolver.ThreadLocalTenantResolver
import com.convertlab.redis.LettuceRedisClient
import com.convertlab.sql.NativeSqlService
import dbmigration.MigrationCallbacks

// Place your Spring DSL code here
beans = {

    currentTenant(CurrentTenantThreadLocal)
    tenantResolver(ThreadLocalTenantResolver)
    tenantHelper(TenantHelper, ref('currentTenant'))

    redisService(RedisService)
    idempotentRedis(LettuceRedisClient)
    nativeSqlService(NativeSqlService)

    kafkaDeclarer(KafkaDeclarer)
    schemaValidator(SchemaValidator)
    kafkaProducerService(KafkaProducerService, "uow-mybmw-push")

    migrationCallbacks(MigrationCallbacks)
}
