package banner

import grails.gorm.transactions.Transactional

@Transactional
class ExtBannerModelService {

    def nativeSqlService

    def extBannerResourceService

    /**
     * 生成bannerKey
     * @return
     */
    def generateBannerKey() {
        def uuid = java.util.UUID.randomUUID().toString().replace("-", "")
        def key = uuid.substring(0, 7)
        def isNotUsed = checkingBannerKeyIsNotUsed(key)
        if (!isNotUsed) {
            key = generateBannerKey()
            return key
        } else {
            return key
        }
    }

    /**
     * 检查资源位Key是否被使用
     * @param id
     * @return
     */
    def checkingBannerKeyIsNotUsed(bannerKey) {
        int count = ExtbannerModel.countByBannerKey(bannerKey as String)
        if (count > 0) {
            return false
        } else {
            return true
        }
    }

    /**
     * 新建资源位
     * @param it
     */
    def save(it) {
        def key = generateBannerKey()
        ExtbannerModel bannerModel = new ExtbannerModel();
        bannerModel.tenantId = it.tenantId
        bannerModel.channelId = it.channelId as long
        bannerModel.bannerKey = key
        bannerModel.type = it.type
        bannerModel.name = it.name
        bannerModel.status = it.status
        int count = ExtbannerResource.countByBannerKey(key)
        bannerModel.fileCount = count
        bannerModel.size = it.size
        bannerModel.groupId = 0
        bannerModel.creatorId = it.creatorId
        bannerModel.creatorName = it.creatorName
        bannerModel.save(flush: true)
        return bannerModel
    }

    /**
     * 删除资源位
     * @param id
     * @return
     */
    def delete(id) {
        def model = ExtbannerModel.findById(id as Long)
        if (model) {
            extBannerResourceService.deleteByBannerKey(model.bannerKey)
            model.delete(flush: true)
        }
        def res = [code: 'success', id: id]
        return res
    }

    /**
     * 删除资源位详情 by channelId
     * param bannerKey
     * @return
     */
    def deleteByChannelId(channelId) {
        def list = ExtbannerModel.findAllByChannelId(channelId as Long)
        list.each { it ->
            extBannerResourceService.deleteByBannerKey(it.bannerKey)
            it.delete(flush: true)
        }
    }

    /**
     * 更新资源位
     * @param id
     * @param it
     */
    def update(id, it) {
        def model = ExtbannerModel.findById(id as Long)
        model.type = it.type
        model.name = it.name
        model.status = it.status
        model.size = it.size
        model.cmcChannelId = it.cmcChannelId
        model.save(flush: true)
        return model
    }

    /**
     * 移动分组
     * @param modelIds
     * @param groupId
     * @return
     */
    def changeGroup(modelIds, groupId) {
        modelIds.each { it ->
            def model = ExtbannerModel.findById(it as Long)
            if (model) {
                model.groupId = groupId as Long
                model.save(flush: true)
            }
        }
        def res = [code: "success"]
        res.groupId = groupId
        return res
    }
    /**
     * 更新附件数量
     * @param bannerKey
     * @param count
     * @return
     */
    /*def updateFileCount(bannerKey, count){
        def hql = "update extbanner_model set file_count=file_count+${count} where banner_key='${bannerKey}'"
        def sql = nativeSqlService.createSqlQuery(hql)
        sql.executeUpdate()
    }*/

    def updateFileCount(bannerKey) {
        int count = ExtbannerResource.countByBannerKey(bannerKey)
        def hql = "update extbanner_model set file_count=${count} where banner_key='${bannerKey}'"
        def sql = nativeSqlService.createSqlQuery(hql)
        sql.executeUpdate()
    }

    /**
     * 查询单个资源位
     * @param id
     * @return
     */
    def get(id) {
        def model = ExtbannerModel.findById(id as Long)
        return model
    }

    /**
     * 查询单个资源位
     * @param bannerKey
     * @return
     */
    def getByBannerKey(bannerKey) {
        def model = ExtbannerModel.findByBannerKey(bannerKey as String)
        return model
    }

    /**
     * 查询资源位列表
     * @param channelId
     * @param page
     * @param row
     * @return
     */
    def list(keyWord, channelId, groupId, page, row, type) {
        def andGroup = ""
        if (groupId != -1) {
            andGroup = " AND group_id = :groupId"
        }

        def andName = ""
        if (keyWord) {
            andName = " AND (LOCATE(:keyWord, name) > 0 or banner_key = :keyWord)"
        }
        def offset = (page - 1) * row
        def sql = """
            select 
                id,tenant_id,version,channel_id,banner_key,type,name,cmc_channel_id,status,file_count,group_id,creator_id,creator_name,date_created,last_updated,size  
            from 
                extbanner_model 
            where channel_id = :channelId AND type = :type
                  ${andGroup}
                  ${andName}
			order by last_updated desc
            limit $offset, $row
        """
        def query = nativeSqlService.createSqlQuery(sql, ExtbannerModel.class)
        query.setParameter("channelId", channelId as Long)
        query.setParameter("type", type as String)
        if (andGroup) {
            query.setParameter("groupId", groupId)
        }
        if (andName) {
            query.setParameter("keyWord", keyWord)
        }
        def data = query.list()
        def res = [rows: data]
        def countSql = nativeSqlService.createSqlQuery("select count(*) from extbanner_model where channel_id = :channelId AND type = :type ${andGroup} ${andName}")
        countSql.setParameter("channelId", channelId as Long)
        countSql.setParameter("type", type as String)
        if (andGroup) {
            countSql.setParameter("groupId", groupId)
        }
        if (andName) {
            countSql.setParameter("keyWord", keyWord)
        }
        int count = countSql.list()?.getAt(0) ?: 0
        res['records'] = count
        return res
    }
}
