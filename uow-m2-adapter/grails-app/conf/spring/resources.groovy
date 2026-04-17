import com.convertlab.cd.api.AccessToken
import com.convertlab.cd.api.CustomerApi
import com.convertlab.cd.api.CustomerEventApi
import com.convertlab.cd.api.DealApi
import com.convertlab.cd.api.ListApi
import com.convertlab.cd.api.TagApi
import com.convertlab.cd.kafka.KafkaProducerService
import com.convertlab.cd.mqmigration.runner.RabbitDeclarer
import com.convertlab.cd.multitenancy.CurrentTenantThreadLocal
import com.convertlab.cd.multitenancy.TenantHelper
import com.convertlab.cd.multitenancy.resolver.ThreadLocalTenantResolver
import com.convertlab.cd.rabbitmq.ConnectionFactoryService
import com.convertlab.cd.rabbitmq.RabbitMQService
import com.convertlab.cd.rabbitmq.RabbitPublishService
import com.convertlab.cd.redis.RedisService
import com.convertlab.cd.utils.SchemaValidator

// Place your Spring DSL code here
beans = {

    // redis
    redisService(RedisService)
    // rabbit
    connectionFactoryService(ConnectionFactoryService)
    rabbitPublishService(RabbitPublishService, ref('connectionFactoryService'))
    // 修改bulgari为实际项目名称
    rabbitMQService(RabbitMQService, "uow-m2adapter", ref('connectionFactoryService'), ref('rabbitPublishService'))

    // kafka
    kafkaProducerService(KafkaProducerService, "uow-m2adapter")
    topicValidator(SchemaValidator)
    // clab api
    accessToken(AccessToken, ref("redisService"))
    customerApi(CustomerApi)
    customerEventAPi(CustomerEventApi)
    dealApi(DealApi)
    listApi(ListApi)
    tagApi(TagApi)

    rabbitDeclarer(RabbitDeclarer)

    currentTenant(CurrentTenantThreadLocal)
    tenantResolver(ThreadLocalTenantResolver)
    tenantHelper(TenantHelper, ref('currentTenant'))

}
