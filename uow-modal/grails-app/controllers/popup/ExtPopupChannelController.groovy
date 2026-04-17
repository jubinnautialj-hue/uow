package popup

import grails.converters.JSON

class ExtPopupChannelController {

    def extPopupChannelService
    def currentTenant

    /**
     * 新建渠道
     * @return
     */
    def save() {
        def data = request.JSON
        data.tenantId = currentTenant.get()
        def isNotUsed = extPopupChannelService.checkingChannelIdIsNotUsed(null, data.channelId)
        if(!isNotUsed){
            def res = [code: 'failed', isNotUsed: isNotUsed, msg: 'channelId is used']
            render res as JSON
            return
        }
        def userId = request.getHeader("x_user_id")
        def userName = request.getHeader("x_user_name")
        if(!userId){
            userId = 0
        }
        if(!userName){
            userName = "我"
        }
        data.creatorId = userId  as Integer
        data.creatorName = URLDecoder.decode(userName, "UTF-8")
        def res = extPopupChannelService.save(data)
        render res as JSON
    }

    /**
     * 检查channelId是否被使用
     * @return
     */
    def checkingChannelId(){
        def data = request.JSON
        def id = data.id
        def channelId = data.channelId
        log.info("checkingChannelId request data id: ${id},channelId: ${channelId}")
        def isNotUsed = extPopupChannelService.checkingChannelIdIsNotUsed(id, channelId)
        def res = [code: '200', isNotUsed: isNotUsed]
        render res as JSON
    }

    /**
     * 删除渠道
     * @return
     */
    def delete(){
        def id = params.id
        def res = extPopupChannelService.delete(id)
        render res as JSON
    }

    /**
     * 更新渠道
     */
    def update(){
        def id = params.id
        def data = request.JSON
        def isNotUsed = extPopupChannelService.checkingChannelIdIsNotUsed(id, data.channelId)
        if(!isNotUsed){
            def res = [code: 'failed', isNotUsed: isNotUsed, msg: 'channelId is used']
            render res as JSON
            return
        }
        def result = extPopupChannelService.update(id, data)
        render result as JSON
    }

    /**
     * 查询单个渠道
     * @return
     */
    def getChannelById(){
        def id =  params.id
        def result = extPopupChannelService.get(id)
        render result as JSON
    }

    /**
     * 查询单个渠道
     * @return
     */
    def getChannel(){
        def channelId =  params.channelId
        def result = extPopupChannelService.getByChannelId(channelId)
        render result as JSON
    }

    /**
     * 查询渠道列表
     * @return
     */
    def list(){
        def tenantId = currentTenant.get()
        def list =  extPopupChannelService.list(tenantId)
        log.info("channel list: tenant_id,"+tenantId +" and list: " + list)
        def res = [code: 'success', rows: list]
        render res as JSON
    }
}
