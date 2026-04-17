package mms

import grails.converters.JSON
import grails.gorm.transactions.Transactional

@Transactional
class MmsTenantChannelService {
    def redisService
    def setTenantChannel(key,token){
        redisService.withRedis { jedis ->
            jedis.set(key, token)
        }
    }

    def getDefaultChannelToken(){
        def key = "mmsDefaultChannel"
        def value = ""
        redisService.withRedis { jedis ->
             value = jedis.get(key)
            if (!value){
                MmsChannel mmsChannel = MmsChannel.findByIsDefault(true)
                if(!mmsChannel){
                    log.info("no setting default channel")
                }
                setTenantChannel(key,mmsChannel.token)
                value = mmsChannel.token
            }
        }
        return value
    }

    def getChannelByTenantId(tenantId){
        def key = "mms${tenantId}:channel"
        def value = ""
        redisService.withRedis { jedis ->
            value = jedis.get(key)
            log.info("=====redis$value")
            if (!value) {
                TenantChannel tenantChannel = TenantChannel.findByTenantId(tenantId as Integer)
                if(tenantChannel){
                    MmsChannel mmsChannel = MmsChannel.findById(tenantChannel.channelId as Integer)
                    setTenantChannel(key,mmsChannel.token)
                    value = mmsChannel.token
                }else {
                    value =  getDefaultChannelToken()
                }
            }
        }
        log.info("this token is ${value}")
        return value
    }


}
