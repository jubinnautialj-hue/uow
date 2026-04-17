package mms

import grails.gorm.transactions.Transactional
import org.hibernate.SQLQuery

@Transactional
class MmsRechargeService {

    def tenantHelper
    def nativeInsertService
    def redisService
    def nativeSqlService

    def save(data){
        def date = new Date()
        def count = data.count as Long
        def tenantId = data.tenantId
        def createId = data.createId
        def createName = data.createName
        log.info("recharge count is:${count},date is:${date},tenantId is:${tenantId},createId is ${createId},createName is ${createName}")

        def preCount = getRemainCount(tenantId) as Long
        def nowCount = preCount + count
        def key = "mmsrecharge_${tenantId}"
        redisService.withRedis { jedis ->
            jedis.set(key, nowCount.toString())
        }

        MmsRecharge mmsRecharge = new MmsRecharge()
        mmsRecharge.rechargeDate = date
        mmsRecharge.count = count
        mmsRecharge.tenantId = tenantId
        mmsRecharge.createId = data.createId
        mmsRecharge.createName = data.createName
        mmsRecharge.save(flush:true)

        return mmsRecharge
    }

    def list(tenantId){
        def sql = """
            select id,tenant_id,version,count,recharge_date,last_updated,date_created,create_id,create_name from mms_recharge where tenant_id = :tenantId order by recharge_date desc
        """
        SQLQuery query = nativeSqlService.createSqlQuery(sql, MmsRecharge.class)
        query.setParameter("tenantId", tenantId)
        def res = query.list()
//        def res = MmsRecharge.findAllByTenantId(tenantId as Integer)
        return res
    }

    def getRemainCount(tenantId){
        def key = "mmsrecharge_${tenantId}"
        def count = 0
        redisService.withRedis { jedis ->
//            jedis.set(key, count.toString())
            def value = jedis.get(key)
            if(!value){
                List list = MmsRecharge.findAllByTenantId(tenantId as Integer)
                List monthDatas = MonthData.findAllByTenantId(tenantId as Integer)
                if(list){
                    list.each {it ->
                        count = count + it.count
                    }
                }
                monthDatas.each {it ->
                    count = count + it.count - it.failedCount
                }
                jedis.set(key, count.toString())
                jedis.expire(key, 12*3600)
            }else {
                log.info("redis value count is :${value}")
                count = value
            }
        }
        return count
    }
}
