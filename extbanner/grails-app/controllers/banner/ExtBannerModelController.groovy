package banner

import common.RespUtils
import constants.ErrorCode
import grails.converters.JSON

class ExtBannerModelController {

    def extBannerModelService
    def currentTenant

    /**
     * 新建资源位
     * @return
     */
    def save() {
        def data = request.JSON
        data.tenantId = currentTenant.get()
        def userId = request.getHeader("x_user_id")
        def userName = request.getHeader("x_user_name")
        if (!userId) {
            userId = 0 //consider as system
        }
        if (!userName) {
            userName = "我" //consider as system
        }
        data.creatorId = userId as Integer
        data.creatorName = URLDecoder.decode(userName, "UTF-8")
        def res = extBannerModelService.save(data)
        render res as JSON
    }

    /**
     * 检查资源位Key是否被使用
     * @return
     */
    def checkingBannerKey() {
        def key = params.bannerKey
        def isNotUsed = extBannerModelService.checkingBannerKeyIsNotUsed(key)
        def res = [code: '200', isNotUsed: isNotUsed]
        render res as JSON
    }

    /**
     * 删除资源位
     * @return
     */
    def delete() {
        def id = params.id
        def res = extBannerModelService.delete(id)
        render res as JSON
    }

    /**
     * 更新资源位
     */
    def update() {
        def id = params.id
        def data = request.JSON
        def result = extBannerModelService.update(id, data)
        render result as JSON
    }

    /**
     * 移动分组
     * @return
     */
    def changeGroup() {
        def data = request.JSON
        def modelIds = data.modelIds
        def groupId = data.groupId
        def res = extBannerModelService.changeGroup(modelIds, groupId)
        render res as JSON
    }

    /**
     * 查询单个资源位
     * @return
     */
    def getModelById() {
        def id = params.id
        def result = extBannerModelService.get(id)
        render result as JSON
    }

    /**
     * 查询单个资源位
     * @return
     */
    def getModel() {
        def bannerKey = params.bannerKey
        def result = extBannerModelService.getByBannerKey(bannerKey)
        render result as JSON
    }

    /**
     * 查询资源位列表
     * @return
     */
    def list() {
        def keyWord = URLDecoder.decode(params.keyWord, "UTF-8")
        def channelId = params.channelId

        def page = params.page
        if (!page || page == null) {
            page = 1
        } else {
            page = page as Integer
        }

        def groupId
        try {
            groupId = params.groupId ? Integer.valueOf(params.groupId) : -1
        } catch (Exception e) {
            log.warn("groupId must Integer, For input string: ${params.groupId}")
            response.setStatus(400)
            render RespUtils.errMsg(ErrorCode.GENERAL_ERROR, "groupId must Integer") as JSON
            return
        }

        def row = params.rows
        if (!row || row == null) {
            row = 10
        } else {
            row = row as Integer
        }

        def type = params.type
        if (!type) {
            type = "1"
        }

        def result = extBannerModelService.list(keyWord, channelId, groupId, page, row, type)
        render result as JSON
    }
}
