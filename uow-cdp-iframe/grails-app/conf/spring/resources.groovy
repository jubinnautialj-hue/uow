import com.convertlab.datapermission.CurrentUserThreadLocal
import com.convertlab.kafka.KafkaProducerService
import com.convertlab.multitenancy.CurrentTenantThreadLocal
import com.convertlab.multitenancy.TenantHelper
import com.convertlab.multitenancy.resolver.ThreadLocalTenantResolver
import com.convertlab.redis.LettuceRedisClient
import com.convertlab.cd.redis.RedisService
import com.convertlab.sql.NativeSqlService
import common.HdfsService
import dbmigration.MigrationCallbacks
import mqmigration.SchemaValidator


// Place your Spring DSL code here
beans = {
    currentUser(CurrentUserThreadLocal)
    realCurrentUser(CurrentUserThreadLocal)
    currentTenant(CurrentTenantThreadLocal)
    tenantResolver(ThreadLocalTenantResolver)
    tenantHelper(TenantHelper, ref('currentTenant'))

    redisService(RedisService)
    nativeSqlService(NativeSqlService)
    schemaValidator(SchemaValidator)
    kafkaProducerService(KafkaProducerService)
    idempotentRedis(LettuceRedisClient)
    hdfsService(HdfsService)

    migrationCallbacks(MigrationCallbacks)
}
