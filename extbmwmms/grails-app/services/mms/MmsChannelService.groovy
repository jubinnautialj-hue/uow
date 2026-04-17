package mms

import grails.converters.JSON
import grails.gorm.transactions.Transactional
import org.grails.datastore.mapping.query.Query

@Transactional
class MmsChannelService {
    def mmsTenantChannelService
    def redisService
    def mmsRechargeService

    def save(data){
        MmsChannel mmsChannel
        mmsChannel = MmsChannel.findByToken(data.token)
        if(!mmsChannel){
            mmsChannel = new MmsChannel()
        }
        mmsChannel.name = data.name
        mmsChannel.provider = data.provider
        mmsChannel.type = data.type
        mmsChannel.sign = data.sign
        mmsChannel.token = data.token
        if(data.isDefault){
            mmsChannel.isDefault = data.isDefault
        }else{
            mmsChannel.isDefault = false
        }

        mmsChannel.save(flush:true)

        return mmsChannel
    }

    def update(data){
        MmsChannel mmsChannel = MmsChannel.findById(data.id as Long)
        mmsChannel.name = data.name
        mmsChannel.provider = data.provider
        mmsChannel.type = data.type
        mmsChannel.sign = data.sign
        mmsChannel.token = data.token

        mmsChannel.save(flush:true)

        return mmsChannel
    }

    @Transactional
    def setDefault(data){
        MmsChannel mmsChannel = MmsChannel.findById(data.id as Long)
        def res = []
        if(mmsChannel.type == "vip"){
            res = [code:"error",message:"vip type can not to be default channel"]
            return res
        }
        if(!mmsChannel.isDefault){
            MmsChannel defaultChannel = MmsChannel.findByIsDefault(true)
            if(defaultChannel){
                defaultChannel.isDefault= false
                defaultChannel.save(flush:true)
            }
            mmsChannel.isDefault = true
            mmsChannel.save(flush:true)
        }
        def key = "mmsDefaultChannel"
        mmsTenantChannelService.setTenantChannel(key,mmsChannel.token)
        res = [code:"success",id:mmsChannel.id]
        return res
    }

    def delete(data){
        MmsChannel mmsChannel = MmsChannel.findById(data.id as Long)
        mmsChannel.delete(flush:true)

        return [code:"success",id:data.id]
    }

    def choose(data){
        def tenantId = data.tenantId as Integer
        TenantChannel tenantChannel = TenantChannel.findByTenantId(data.tenantId as Integer)
        if(tenantChannel){
            tenantChannel.channelId = data.channelId as Integer
            def key = "mms${tenantId}:channel"
            redisService.withRedis { jedis ->
                jedis.set(key, "")
            }
        }else {
            tenantChannel = new TenantChannel()
            tenantChannel.tenantId = data.tenantId as Integer
            tenantChannel.channelId = data.channelId as Long
        }
        tenantChannel.save(flush:true)
        return tenantChannel
    }

    def getTenantChannel(ids){
        def tenantIdList = []
        ids.split(',').each{it ->
            tenantIdList.push(it as Integer)
        }
        def list = TenantChannel.findAllByTenantIdInList(tenantIdList)
        def resultMap = [:]
        if(list.size() > 0){
            list.each {it ->
                def tenantId = it.tenantId as Integer
                resultMap[tenantId] = it
            }
        }
        log.info("resultMap is ${resultMap}")
        return resultMap
    }

    def getChannelByTenant(id){
        TenantChannel tenantChannel = TenantChannel.findByTenantId(id as Integer)

        MmsChannel mmsChannel
        if(tenantChannel){
            mmsChannel = MmsChannel.findById(tenantChannel.channelId as Integer)
        }else {
            mmsChannel = MmsChannel.findByIsDefault(true)
        }

        return mmsChannel
    }

    def getMms(tenantId){
        def quota = mmsRechargeService.getRemainCount(tenantId)
        def channelName = "", provider="",channelType="",sign="",token=""
        TenantChannel tenantChannel = TenantChannel.findByTenantId(tenantId as Integer)
        if(tenantChannel){
            def channelId = tenantChannel.channelId as Long
            MmsChannel mmsChannel = MmsChannel.findById(channelId)
            channelName = mmsChannel.name
            provider = mmsChannel.provider
            channelType = mmsChannel.type
            sign = mmsChannel.sign
            token = mmsChannel.token
        }
        log.info("tenantId is ${tenantId},channelName is ${channelName},provider is ${provider},sign is ${sign},token is ${token}")
        def res = [
                [
                   name:"quota",
                   label: '剩余配额',
                   type: 'number',
                   value: quota ? quota as Long : 0,
                   disabled:true
                ],
                [
                    name: 'quotaChange',
                    label: '配额增减值',
                    type: 'number',
                    value: 0,
                    description: '正数为增加，负数为扣减'
                ],
                [
                        name: 'reason',
                        label: '配额增减说明',
                        type: 'string',
                        value: ''
                ],
                [
                        name: 'channelName',
                        label: '通道名称',
                        type: 'string',
                        value: channelName,
                        required: true
                ],
                [
                        name: 'provider',
                        label: '通道供应商',
                        type: 'string',
                        required: true,
                        value:provider
                ],
                [
                        name: 'channelType',
                        label: '通道类型',
                        type: 'string',
                        displayType: 'dropdown',
                        value: channelType,
                        options: [
                                [ key: 'share', label: '共享通道' ],
                                [ key: 'vip', label: 'VIP通道' ],
                        ],
                        required: true
                ],
                [
                        name: 'sign',
                        label: '通道签名',
                        type: 'string',
                        value: sign,
                        dependsOn: [
                                [ key: 'channelType', value: 'vip' ],
                        ],
                        required: true
                ],
                [
                        name: 'token',
                        label: 'Token',
                        type: 'string',
                        value: token,
                        required: true
                ]
//                [
//                        name: 'isDefaultChannel',
//                        label: '是否设置为默认通道',
//                        type: 'bool',
//                        value: false,
//                        dependsOn: [
//                                [ key: 'channelType', value: 'shared' ],
//                        ],
//                ]
        ]

        return res
    }

    @Transactional
    def setMms(body){
        def tenantId = body.tenantId as Integer
        def data = body.data
        data.tenantId = tenantId
        data.isDefault = data.isDefaultChannel ? data.isDefaultChannel : false
        data.name = data.channelName
        data.type = data.channelType
        log.info("data is ${data}")
        TenantChannel tenantChannel = TenantChannel.findByTenantId(tenantId)
        if(data.quotaChange && data.quotaChange != 0){
            data.createId = ''
            data.createName = ''
            data.count = data.quotaChange

            mmsRechargeService.save(data)
        }
        if(data.token){
            def mmsChannel = save(data)
            if(tenantChannel){
                tenantChannel.channelId = mmsChannel.id
                def key = "mms${tenantId}:channel"
                redisService.withRedis { jedis ->
                    jedis.set(key, data.token)
                }
            }else {
                tenantChannel = new TenantChannel()
                tenantChannel.tenantId = data.tenantId as Integer
                tenantChannel.channelId = mmsChannel.id
            }
            tenantChannel.save(flush:true)
        }

        def res = [tenantId:tenantId,status:"success"]
        return res
    }

}
