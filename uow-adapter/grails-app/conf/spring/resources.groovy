import com.convertlab.cd.api.*
import com.convertlab.cd.kafka.KafkaProducerService
import com.convertlab.cd.mqmigration.runner.RabbitDeclarer
import com.convertlab.cd.multitenancy.CurrentTenantThreadLocal
import com.convertlab.cd.multitenancy.TenantHelper
import com.convertlab.cd.multitenancy.resolver.ThreadLocalTenantResolver
import com.convertlab.cd.redis.RedisService
import com.convertlab.cd.utils.SchemaValidator

// Place your Spring DSL code here
beans = {

    // redis
    redisService(RedisService)
    // rabbit
   // connectionFactoryService(ConnectionFactoryService)
   // rabbitPublishService(RabbitPublishService, ref('connectionFactoryService'))
    // 修改bulgari为实际项目名称
    //rabbitMQService(RabbitMQService, "uow-adapter", ref('connectionFactoryService'), ref('rabbitPublishService'))

    // kafka
    topicValidator(SchemaValidator)
    // clab api
    accessToken(AccessToken, ref("redisService"))
    customerApi(CustomerApi)
    customerEventAPi(CustomerEventApi)
    dealApi(DealApi)
    listApi(ListApi)
    tagApi(TagApi)

    //rabbitDeclarer(RabbitDeclarer)

    currentTenant(CurrentTenantThreadLocal)
    tenantResolver(ThreadLocalTenantResolver)
    tenantHelper(TenantHelper, ref('currentTenant'))

    kafkaProducerService(KafkaProducerService, "uow-adapter")
}
