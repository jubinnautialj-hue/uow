import com.convertlab.datapermission.CurrentUserThreadLocal
import com.convertlab.multitenancy.CurrentTenantThreadLocal
import com.convertlab.multitenancy.TenantHelper
import com.convertlab.multitenancy.resolver.ThreadLocalTenantResolver
import com.convertlab.redis.LettuceRedisClient
import com.convertlab.cd.redis.RedisService
import com.convertlab.sql.NativeSqlService
import dbmigration.MigrationCallbacks
import mqmigration.SchemaValidator

// Place your Spring DSL code here
beans = {
    currentUser(CurrentUserThreadLocal)
    realCurrentUser(com.convertlab.datapermission.CurrentUserThreadLocal)
    currentTenant(CurrentTenantThreadLocal)
    tenantResolver(ThreadLocalTenantResolver)
    tenantHelper(TenantHelper, ref('currentTenant'))

    redisService(RedisService)
    idempotentRedis(LettuceRedisClient)
    nativeSqlService(NativeSqlService)

    // kafkaDeclarer(KafkaDeclarer)
    schemaValidator(SchemaValidator)
    //kafkaProducerService(KafkaProducerService, "uow-bannerrt")

    migrationCallbacks(MigrationCallbacks)
}
