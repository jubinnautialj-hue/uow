package popup

import grails.gorm.transactions.Transactional

@Transactional
class ExtPopupChannelService {

    def extPopupModelService
    def nativeSqlService

    /**
     * 检查channelId是否被使用
     * @param id
     * @param channelId
     * @return
     */
    def checkingChannelIdIsNotUsed(id, channelId) {
        def list = getListByChannelId(channelId)
        int count = list.size()
        log.info("checkingChannelId request data count: ${count}")
        if(id){
            if(count==0){
                return true
            }else if(count==1) {
                if(id as Long ==list.get(0).id){
                    return true
                }else{
                    return false
                }
            }else{
                return false
            }
        }else{
            if(count>0){
                return false
            }else{
                return true
            }
        }
    }

    /**
     * 新建渠道
     * @param it
     * @return
     */
    def save(it) {
        def channel = new ExtpopupChannel();
        channel.tenantId = it.tenantId
        channel.name = it.name
        channel.channelId = it.channelId
        channel.attachInfo = it.attachInfo
        channel.creatorId = it.creatorId
        channel.creatorName = it.creatorName
        channel.save(flush:true)
        return channel
    }

    /**
     * 删除渠道
     * @param id
     * @return
     */
    def delete(id) {
        def channel = ExtpopupChannel.findById(id as Long)
        if(channel) {
            extPopupModelService.deleteByChannelId(channel.id)
            channel.delete(flush:true)
        }
        def res = [code:'success',id:id]
        return res
    }

    /**
     * 更新渠道
     * @param id
     * @param it
     */
    def update(id, it){
        def channel = ExtpopupChannel.findById(id as Long)
        if(channel) {
            channel.name = it.name
            channel.channelId = it.channelId
            channel.attachInfo = it.attachInfo
            channel.save(flush: true)
        }
        return channel
    }

    /**
     * 通过id查询渠道
     * @param id
     * @return
     */
    def get(id) {
        ExtpopupChannel channel = ExtpopupChannel.findById(id as Integer)
        return channel
    }

    /**
     * 查询渠道
     * @param channelId
     * @return
     */
    def getListByChannelId(channelId) {
        def sql = """
            select 
                id,
                tenant_id,
                channel_id,
                name,
				attach_info
            from 
                extpopup_channel
            where channel_id = :channelId
		"""
        def query = nativeSqlService.createSqlQuery(sql)
        query.setParameter("channelId", channelId)
        def data = query.list()
        def list = []
        data.each{
            def map = [:]
            map['id'] = it[0]
            map['tenantId'] = it[1]
            map['channelId'] = it[2]
            map['name'] = it[3]
            map['attachInfo'] = it[4]
            list << map
        }
        return  list
    }

    /**
     * 查询渠道
     * @param channelId
     * @return
     */
    def getByChannelId(channelId) {
        ExtpopupChannel channel = ExtpopupChannel.findByChannelId(channelId as String)
        return channel
    }

    /**
     * 查询渠道列表
     * @param tenantId
     * @return
     */
    def list(tenantId) {
        List list = ExtpopupChannel.findAllByTenantId(tenantId as Integer)
        return list
    }
}
