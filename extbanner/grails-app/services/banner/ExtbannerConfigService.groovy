package banner

import grails.gorm.transactions.Transactional

@Transactional
class ExtbannerConfigService {

    def save(it) {
        def config = getConfigByName(it.tenantId, it.channelId, it.name)
        if(!config){
            config = new ExtbannerConfig()
            config.tenantId = it.tenantId as Integer
            config.channelId = it.channelId as Long
            config.creatorId = it.creatorId
            config.creatorName = it.creatorName
        }
        config.name = it.name
        config.value= it.value
        config.save(flush:true)
        return config
    }

    def delete(id) {
        def config = ExtbannerConfig.findById(id as Long)
        config.delete(flush:true)
        def res = [code:'success', id:id]
        return res
    }

    def getConfigByName(tenantId, channelId, name) {
        ExtbannerConfig config = ExtbannerConfig.findByTenantIdAndChannelIdAndName(tenantId as Integer, channelId as Long, name as String)
        return config
    }

    def list(tenantId) {
        List<ExtbannerConfig> list = ExtbannerConfig.findAllByTenantId(tenantId as Integer)
        return list
    }
}
