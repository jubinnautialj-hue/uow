import com.convertlab.datapermission.CurrentUserThreadLocal
import com.convertlab.multitenancy.CurrentTenantThreadLocal
import com.convertlab.multitenancy.TenantHelper
import com.convertlab.multitenancy.resolver.ThreadLocalTenantResolver

beans = {
    currentUser(CurrentUserThreadLocal)
    realCurrentUser(com.convertlab.datapermission.CurrentUserThreadLocal)
    currentTenant(CurrentTenantThreadLocal)
    tenantResolver(ThreadLocalTenantResolver)
    tenantHelper(TenantHelper, ref('currentTenant'))

//    redisService(RedisService)

}
