package popup

import grails.converters.JSON

class ExtPopupModelController {

    def extPopupModelService
    def extPopupResourceService
    def currentTenant
    def index() { }

    /**
     * 新建资源位
     * @return
     */
    def save() {
        def data = request.JSON
        data.tenantId = currentTenant.get()
        log.info("Model save request data: ${data as JSON}")
        def userId = request.getHeader("x_user_id")
        def userName = request.getHeader("x_user_name")
        if(!userId){
            userId = 0
        }
        if(!userName){
            userName = "我"
        }
        data.creatorId = userId as Integer
        data.creatorName = URLDecoder.decode(userName, "UTF-8")
        def res = extPopupModelService.save(data)
        log.info("Model save response res: ${res}")
        render res as JSON
    }

    /**
     * 检查资源位Key是否被使用
     * @return
     */
    def checkingPopupKey(){
        def key = params.banner_key
        def isNotUsed = extPopupModelService.checkingPopupKeyIsNotUsed(key)
        def res = [code: '200', isNotUsed: isNotUsed]
        render res as JSON
    }

    /**
     * 删除资源位
     * @return
     */
    def delete(){
        def id = params.id
        def res = extPopupModelService.delete(id)
        render res as JSON
    }

    /**
     * 更新资源位
     */
    def update(){
        def id = params.id
        def data = request.JSON
        log.info("Model update request id: ${id}, data: ${data as JSON}")
        def result = extPopupModelService.update(id, data)
        log.info("Model update result: ${result}")
        render result as JSON
    }

    /**
     * 移动分组
     * @return
     */
    def changeGroup(){
        def data = request.JSON
        def modelIds = data.modelIds
        def groupId = data.groupId
        def res = extPopupModelService.changeGroup(modelIds, groupId)
        render res as JSON
    }

    /**
     * 查询单个资源位
     * @return
     */
    def getModelById(){
        def id =  params.id
        log.info("Model getModelById request id: ${id}")
        def result = extPopupModelService.get(id)
        log.info("Model getModelById result: ${result as JSON}")
        render result as JSON
    }

    /**
     * 查询单个资源位
     * @return
     */
    def getModelByPopupKey(){
        def bannerKey =  params.bannerKey
        log.info("Model getModelById request bannerKey: ${bannerKey}")
        def result = extPopupModelService.getByPopupKey(bannerKey)
        log.info("Model getModelById response id: ${result as JSON}")
        render result as JSON
    }

    /**
     * 查询资源位列表
     * @return
     */
    def list(){
        try{
            def keyWord = params.keyWord
            def channelId = params.channelId
            if(!channelId){
                render (["errcode":"400","errmessage":"channelId is not null"]) as JSON
                return
            }
            def page = params.page
            if(!page || page==null){
                page = 1
            }else {
                page = page as Integer
            }

            def groupId = params.groupId
            def groupIdi
            def channelIdi
            if(!groupId || groupId==null){
                groupIdi = -1
            }else{
                groupIdi = Integer.parseInt(groupId)
            }
            channelIdi = Long.parseLong(channelId)

            def row = params.rows
            if(!row || row==null){
                row = 10
            } else {
                row = row as Integer
            }
            def listParam=[:];
            listParam.keyWord=keyWord;
            listParam.channelId=channelIdi;
            listParam.groupId=groupIdi;
            listParam.type=params.type?params.type as String:""
            log.info("Model list request listParam: ${listParam as JSON},page: ${page},rows: ${row}")
            def result =  extPopupModelService.list(listParam, page, row)
            log.info("Model list result:${result as JSON}")
            render result as JSON
        } catch (Exception e) {
            log.info("select Model list is:${e.printStackTrace()}")
            render (["errcode":"400","errmessage":"params is Exception"]) as JSON
            return 0
        }
    }
}
