package popup

import com.fasterxml.jackson.databind.ObjectMapper
import common.SSLClient2
import common.Sha256Util
import grails.converters.JSON
import grails.gorm.transactions.Transactional
import grails.plugin.json.builder.JsonOutput
import groovy.json.JsonSlurper
import org.apache.http.client.methods.HttpPost
import org.apache.http.entity.ContentType
import org.apache.http.entity.mime.MultipartEntityBuilder
import org.apache.http.entity.mime.content.StringBody
import org.apache.http.util.EntityUtils
import org.json.JSONArray
import org.springframework.beans.factory.annotation.Value
import org.springframework.web.multipart.MultipartFile

import java.nio.charset.StandardCharsets
import java.text.SimpleDateFormat


@Transactional
class ExtPopupResourceService {

    @Value('${bmwService.serverUrl}')
    def bmwUrl

    @Value('${bmwService.tranSource}')
    def tranSource

    @Value('${bmwService.salt}')
    def salt

    def nativeSqlService
    def extPopupModelService
    def currentTenant
    def nativeInsertService

    def objectMapper = new ObjectMapper()

    /*def entity = ["id","tenantId","userOriented","popupName","popupExplain","startTime","endTime","subscribers",
            "lists","fileType","fileUrl","imageScale","bannerFileTitle","content","actionLayout","actions","platform","brand",
                  "language","applicationVersion","versionScrope","status","bannerKey","prirotiy","serviceSmallOrderIndex","serviceBigOrderIndex",
                  "creatorId","creatorName","layout","popupPollType","popupTime","serviceId","customProperty","extra","publishType","popupType",
                  "serviceTypeId","tempId","messageId","attr1","attr2","dateCreated","lastUpdated"]*/
    /**
     * 新建弹窗
     * @param it
     * @return
     */
    def save(it) {
        def bb = [:]
        ExtpopupResourceDraft resource = new ExtpopupResourceDraft()
        def resFail = ["errcode": "400", "errmessage": "channelId is not null"]
        resource.tenantId = currentTenant.get()
        //弹窗配置：
        if (!it.popupName) {
            resFail.errmessage = "popupName is not null"
            return resFail
        }
        resource.popupName = it.popupName               //弹窗名称
        resource.publishType = "off"                    //离线状态
        resource.popupExplain = it.popupExplain         //弹窗说明
        if (!it.startTime) {
            resFail.errmessage = "startTime is not null"
            return resFail
        }
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss")
        if (it.startTime && it.startTime != null) {
            resource.startTime = sdf.parse(it.startTime) //弹窗有效期起始时间
        }
        if (!it.endTime) {
            resFail.errmessage = "endTime is not null"
            return resFail
        }
        if (it.endTime && it.endTime != null) {
            resource.endTime = sdf.parse(it.endTime)     //弹窗有效结束时间
        }
//        if (!it.subscribers) {
//            resFail.errmessage = "subscribers is not null"
//            return resFail
//        }

        resource.subscribers = it.subscribers            //[1]:Guest：访客,[2]:Owner：所有人,[1,2]:Guest & Owner
        def listsObj=it.lists
        if(listsObj.type == "in"){
            if(listsObj.lists == "[]" || listsObj.lists.length == 0){
                resFail.errmessage = "lists is in empty list"
                return resFail
            }
        }
        resource.lists = (it.lists as JSON) as String                       //显示人群 例如：客户群组ID
        //弹窗内容：
        resource.fileType = it.fileType                  //图片配置：上传类型：图片：1，目前前端可不传，因为暂时只支持图片上传
        resource.fileUrl = it.fileUrl                    //图片配置：上传图片路径
        resource.imageScale = it.imageScale              //图片配置：图片比例不传图片时默认值是：0，1:1时传1，4:3时传0.75，16:9时传0.52
        //文字配置：
        resource.bannerFileTitle = it.bannerFileTitle      //图片配置：标题
        resource.content = it.content                    //内容配置：内容
        //按钮配置：
        if (it.userOriented == null) {
            resFail.errmessage = "userOriented is not null"
            return resFail
        }
        resource.userOriented = it.userOriented         //false true 是否需要对特定owner（USID列表）显示
        resource.actionLayout = it.actionLayout
        //垂直和水平分布 vertical || horizontal，如果这个字段没有值，则默认是单个按钮，如果有值，值为vertical时，为垂直分布即上下排布，值为horizontal时，为水平分布即左右排布
        if (!it.actions) {
            resFail.errmessage = "actions is not null"
            return resFail
        }
        resource.actions = it.actions
        //按钮配置：[{title: "SKIP",action:"bmw://connected/profile/about-and-contact"}],[{},{}], title值为按钮上显示的值，action为跳转的链接，当时关闭按钮时，title有值，action为null
        //弹窗新增字段---------- 对按钮进行 新增字段的拼接
        if (it.clCp != null) {
            resource.clCp = it.clCp
        }

        def extpopupModelDraftFindByBannerKey = ExtpopupModelDraft.findByBannerKey(it.bannerKey)
        resource.mzCm = extpopupModelDraftFindByBannerKey.mzCm

        if (it.clSource2 != null) {
            resource.clSource2 = it.clSource2
        }
//
//        log.info("resource  : ${resource as JSON}")
//        def actions = new JsonSlurper().parseText(resource.actions) as Map
//        log.info("actions  : ${actions as JSON}")
//        def actionsReturn = []
//        actions.each { field ->
//            if ((field.type == "applink" || field.type == "weblink")  && field.action != null) {
//                if (resource.clCp != null && !field.action.contains("cl_cp")) {
//                    if (field.action.contains("?")) {
//                        field.action +=  "&cl_cp=" + resource.clCp
//                    } else {
//                        field.action +=  "?cl_cp=" + resource.clCp
//                    }
//                }
//                if (resource.mzCm != null && !field.action.contains("mz_cm")) {
//                    if (field.action.contains("?")) {
//                        field.action +=  "&mz_cm=" + resource.mzCm
//                    } else {
//                        field.action +=  "?mz_cm=" + resource.mzCm
//                    }
//                }
//                if (resource.clSource2 != null && !field.action.contains("cl_source2")) {
//                    if (field.action.contains("?")) {
//                        field.action +=  "&cl_source2=" + resource.clSource2
//                    } else {
//                        field.action +=  "?cl_source2=" + resource.clSource2
//                    }
//                }
//            }
//            actionsReturn.add(field)
//        }
//        resource.setActions(JsonOutput.toJson(actionsReturn))
//        log.info("resource  : ${resource as JSON}")
//        //弹窗新增字段----------

        //其他配置：
        if (!it.platform) {
            resFail.errmessage = "platform is not null"
            return resFail
        }
        resource.platform = it.platform
        //弹窗自动获取类型
        log.info("it : ${it as JSON}")
        def extpopupModelDraft = ExtpopupModelDraft.findByBannerKey(it.bannerKey)
        log.info("ExtpopupModelDraft : ${extpopupModelDraft as JSON}")
        def extpopupChannel = ExtpopupChannel.findById(extpopupModelDraft.channelId)
        log.info("ExtpopupChannel : ${extpopupChannel as JSON}")
        //1:BMW; 2:MINI; 3:BMW&MINI
        if (extpopupChannel.name.toUpperCase().contains("BMW")) {
            resource.brand = 1
        }
        if (extpopupChannel.name.toUpperCase().contains("MINI")) {
            resource.brand = 2
        }
//        if (!it.brand) {
//            resFail.errmessage = "brand is not found"
//            return resFail
//        }
//        resource.brand = it.brand
        //弹窗自动获取类型
        if (!it.language) {
            resFail.errmessage = "language is not null"
            return resFail
        }
        resource.language = it.language
        /*if(!it.applicationVersion){
            resFail.errmessage = "applicationVersion is not null"
            return resFail
        }*/
        /*resource.applicationVersion = it.applicationVersion
        if(!it.versionScrope){
            resFail.errmessage = "versionScrope is not null"
            return resFail
        }*/
        //resource.versionScrope = it.versionScrope

        //subscribers 为空说明是自动流资源位
        if (!it.subscribers) {
            resource.status = "P"
        }else {
            resource.status = "D"
        }
        if (!it.bannerKey) {
            resFail.errmessage = "bannerKey is not null"
            return resFail
        }
        resource.bannerKey = it.bannerKey
        resource.serviceSmallOrderIndex = it.serviceSmallOrderIndex ? it.serviceSmallOrderIndex : 1
        resource.prirotiy = it.prirotiy ? it.prirotiy : resource.serviceSmallOrderIndex
        resource.serviceBigOrderIndex = it.serviceBigOrderIndex ? it.serviceBigOrderIndex : 64
        resource.creatorId = it.creatorId ? it.creatorId : 0
        resource.creatorName = it.creatorName ? it.creatorName : "我"
        resource.layout = it.layout ? it.layout : "alertDialog"
        resource.popupPollType = it.popupPollType ? it.popupPollType : 1
        resource.popupTime = it.popupTime ? it.popupTime : 3
        resource.popupType = it.popupType
        resource.serviceType = it.serviceType
        resource.serviceId = it.serviceId ? it.serviceId : "campaign"
        if (!it.customProperty) {
            resFail.errmessage = "customProperty is not null"
            return resFail
        }
        resource.customProperty = it.customProperty
        resource.extra = it.extra
        resource.attr1 = it.attr1
        resource.attr2 = it.attr2
        log.info("ExtpopupResourceDraft save response data: ${resource as JSON}")
        resource.save(flush:true)
        extPopupModelService.updateFileCount(resource.bannerKey)
        def entity = nativeInsertService.getDomainFieldNameList(ExtpopupResourceDraft.class)
        log.info("ExtpopupResourceDraft save entity: ${resource as JSON}")
        entity?.each { field->
            def value = resource."${field}"
            if ("actions".equals(field) && value != null && !"".equals(value)) {
                value = new JsonSlurper().parseText(value)
            }
            if ("lists".equals(field) && value != null && !"".equals(value)) {
                value = new JsonSlurper().parseText(value)
            }
            if ("subscribers".equals(field) && value != null && !"".equals(value)) {
                value = new JsonSlurper().parseText(value)
            }
            if ("popupType".equals(field) && value != null && !"".equals(value)) {
                value = new JsonSlurper().parseText(value)
            }
            bb.put(field, value)
        }
        log.info("ExtpopupResourceDraft save bb: ${bb as JSON}")
        bb.put("id",resource.id)
        return bb
    }

    /**
     * 删除弹窗 by popupKey
     * param popupKey
     * @return
     */
    def deleteByPopupKey(bannerKey) {
        try {
            def hqlDraft = "delete from extpopup_resource_draft where banner_key='${bannerKey}'"
            def sqlDraft = nativeSqlService.createSqlQuery(hqlDraft)
            sqlDraft.executeUpdate()
        } catch (Exception e) {
            log.error(e)
        }
    }

    /**
     * 删除弹窗
     * @param id
     * @return
     */
    def delete(id) {
        def resource = ExtpopupResourceDraft.findById(id as Long)
        if (resource) {
            def bannerKey = resource.bannerKey
            resource.delete(flush: true)
            extPopupModelService.updateFileCount(bannerKey)
        }
        def res = [code: 'success', id: id]
        return res
    }

    /**
     * 更新弹窗
     * @param id
     * @param it
     * @return
     */
    def update(id, it) {
        def bb = [:]
        def resFail = ["errcode": "400", "errmessage": ""]
        def resource = ExtpopupResourceDraft.findById(id as Long)
        if (!resource) {
            resFail.errmessage = "${it} corresponding popover not found"
            return resFail
        }
        //弹窗配置：
        if (!it.popupName) {
            resFail.errmessage = "popupName is not found"
            return resFail
        }
        resource.popupName = it.popupName               //弹窗名称
        resource.popupExplain = it.popupExplain         //弹窗说明
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss")
        if (!it.startTime) {
            resFail.errmessage = "startTime is not found"
            return resFail
        }
        if (it.startTime && it.startTime != null) {
            resource.startTime = sdf.parse(it.startTime) //弹窗有效期起始时间
        }
        if (!it.endTime) {
            resFail.errmessage = "endTime is not found"
            return resFail
        }
        if (it.endTime && it.endTime != null) {
            resource.endTime = sdf.parse(it.endTime)     //弹窗有效结束时间
        }
//        if (!it.subscribers) {
//            resFail.errmessage = "subscribers is not found"
//            return resFail
//        }
        resource.subscribers = it.subscribers
        //1:Guest：访客,2:Owner：所有人,3:Guest & Owner，4：Device，7：Guest & Every Owner Device

        def listsObj=it.lists

//        log.info("update lists: class:"+listsObj.class+ ",it.lists class:"+listsObj.lists.class)
//        log.info("update lists: type_ ${listsObj.type} ,lists_${listsObj.lists}")
        if(listsObj.type == "in"){
            log.info("list type  is in ,listsObj.lists length:${listsObj.lists.length}")
            if(listsObj.lists == [] || listsObj.lists == "[]" || listsObj.lists.length == 0 || listsObj.lists.length == "[]"){
                resFail.errmessage = "lists is in empty list"
                return resFail
            }
        }else{
            log.info("....no match")
        }
        resource.lists = (it.lists as JSON) as String                       //显示人群 例如：客户群组ID
        //弹窗内容：
        resource.fileType = it.fileType                  //图片配置：上传类型：图片：1，目前前端可不传，因为暂时只支持图片上传
        resource.fileUrl = it.fileUrl                    //图片配置：上传图片路径
        resource.imageScale = it.imageScale              //图片配置：图片比例不传图片时默认值是：0，1:1时传1，4:3时传0.75，16:9时传0.52
        //文字配置：
        resource.bannerFileTitle = it.bannerFileTitle      //图片配置：标题
        resource.content = it.content                    //内容配置：内容
        //按钮配置：
        resource.serviceType = it.serviceType
        if (it.userOriented == null) {
            resFail.errmessage = "userOriented is not found"
            return resFail
        }
        resource.userOriented = it.userOriented         //false true 是否需要对特定owner（USID列表）显示
        resource.actionLayout = it.actionLayout
        //垂直和水平分布 vertical || horizontal，如果这个字段没有值，则默认是单个按钮，如果有值，值为vertical时，为垂直分布即上下排布，值为horizontal时，为水平分布即左右排布
        if (!it.actions) {
            resFail.errmessage = "actions is not found"
            return resFail
        }
        resource.actions = it.actions
        //按钮配置：[{title: "SKIP",action:"bmw://connected/profile/about-and-contact"}],[{},{}], title值为按钮上显示的值，action为跳转的链接，当时关闭按钮时，title有值，action为null
        //弹窗新增字段---------- 对按钮进行 新增字段的拼接
        // if (it.clCp != null) {
            resource.clCp = it.clCp
        // }
        def extpopupModelDraftFindByBannerKey = ExtpopupModelDraft.findByBannerKey(it.bannerKey)
        resource.mzCm = extpopupModelDraftFindByBannerKey.mzCm

        if (it.clSource2 != null) {
            resource.clSource2 = it.clSource2
        }
//
//        log.info("resource  : ${resource as JSON}")
//        def actions = new JsonSlurper().parseText(resource.actions) as Map
//        log.info("actions  : ${actions as JSON}")
//        def actionsReturn = []
//        actions.each { field ->
//            if ((field.type == "applink" || field.type == "weblink")  && field.action != null) {
//                if (resource.clCp != null && !field.action.contains("cl_cp")) {
//                    if (field.action.contains("?")) {
//                        field.action +=  "&cl_cp=" + resource.clCp
//                    } else {
//                        field.action +=  "?cl_cp=" + resource.clCp
//                    }
//                }
//                if (resource.mzCm != null && !field.action.contains("mz_cm")) {
//                    if (field.action.contains("?")) {
//                        field.action +=  "&mz_cm=" + resource.mzCm
//                    } else {
//                        field.action +=  "?mz_cm=" + resource.mzCm
//                    }
//                }
//                if (resource.clSource2 != null && !field.action.contains("cl_source2")) {
//                    if (field.action.contains("?")) {
//                        field.action +=  "&cl_source2=" + resource.clSource2
//                    } else {
//                        field.action +=  "?cl_source2=" + resource.clSource2
//                    }
//                }
//            }
//            actionsReturn.add(field)
//        }
//        resource.setActions(JsonOutput.toJson(actionsReturn))
//        log.info("resource  : ${resource as JSON}")
//        //弹窗新增字段----------
        //其他配置：
        if (!it.platform) {
            resFail.errmessage = "platform is not found"
            return resFail
        }
        resource.platform = it.platform
        //弹窗自动获取类型
        log.info("it : ${it as JSON}")
        def extpopupModelDraft = ExtpopupModelDraft.findByBannerKey(it.bannerKey)
        log.info("ExtpopupModelDraft : ${extpopupModelDraft as JSON}")
        def extpopupChannel = ExtpopupChannel.findById(extpopupModelDraft.channelId)
        log.info("ExtpopupChannel : ${extpopupChannel as JSON}")
        //1:BMW; 2:MINI; 3:BMW&MINI
        if (extpopupChannel.name.toUpperCase().contains("BMW")) {
            resource.brand = 1
        }
        if (extpopupChannel.name.toUpperCase().contains("MINI")) {
            resource.brand = 2
        }
//        if (!it.brand) {
//            resFail.errmessage = "brand is not found"
//            return resFail
//        }
//        resource.brand = it.brand
        //弹窗自动获取类型
        if (!it.language) {
            resFail.errmessage = "language is not found"
            return resFail
        }
        resource.language = it.language
        /*if(!it.applicationVersion){
            resFail.errmessage = "applicationVersion is not found"
            return resFail
        }
        resource.applicationVersion = it.applicationVersion
        if(!it.versionScrope){
            resFail.errmessage = "versionScrope is not found"
            return resFail
        }
        resource.versionScrope = it.versionScrope*/
        //resource.status = "D"
        resource.status = it.status
        if (!it.bannerKey) {
            resFail.errmessage = "bannerKey is not found"
            return resFail
        }
        resource.bannerKey = it.bannerKey
        if (!it.prirotiy) {
            resFail.errmessage = "prirotiy is not found"
            return resFail
        }
        resource.prirotiy = it.prirotiy
        resource.serviceSmallOrderIndex = it.serviceSmallOrderIndex
        resource.serviceBigOrderIndex = it.serviceBigOrderIndex ? it.serviceBigOrderIndex : 64
        resource.creatorId = it.creatorId ? it.creatorId : 0
        resource.creatorName = it.creatorName ? it.creatorName : "我"
        resource.layout = it.layout ? it.layout : resource.layout
        resource.popupPollType = it.popupPollType ? it.popupPollType : resource.popupPollType
        resource.popupTime = it.popupTime ? it.popupTime : resource.popupTime
        resource.popupType = it.popupType
        resource.serviceId = it.serviceId ? it.serviceId : resource.serviceId
        if (!it.customProperty) {
            resFail.errmessage = "customProperty is not found"
            return resFail
        }
        resource.customProperty = it.customProperty
        resource.publishType = it.publishType ? it.publishType : resource.publishType
        resource.extra = it.extra
        resource.attr1 = it.attr1
        resource.attr2 = it.attr2
        resource.save(flush: true)
        extPopupModelService.updateFileCount(resource.bannerKey)
        def entity = nativeInsertService.getDomainFieldNameList(ExtpopupResourceDraft.class)
        entity?.each { field ->
            def value = resource."${field}"
            if ("actions".equals(field) && value != null && !"".equals(value)) {
                value = new JsonSlurper().parseText(value)
            }
            if ("lists".equals(field) && value != null && !"".equals(value)) {
                value = new JsonSlurper().parseText(value)
            }
            if ("subscribers".equals(field) && value != null && !"".equals(value)) {
                value = new JsonSlurper().parseText(value)
            }
            if ("popupType".equals(field) && value != null && !"".equals(value)) {
                value = new JsonSlurper().parseText(value)
            }
            bb.put(field, value)
        }
        bb.put("id", resource.id)
        return bb
    }

    /**
     * 查询单个弹窗
     * @param id
     * @return
     */
    def get(id) {
        def resource = ExtpopupResourceDraft.findById(id as Long)
        def bb = [:]
        if (!resource) {
            return []
        }
        def entity = nativeInsertService.getDomainFieldNameList(ExtpopupResourceDraft.class)
        entity?.each { field ->
            def value = resource."${field}"
            if ("actions".equals(field) && value != null && !"".equals(value)) {
                value = new JsonSlurper().parseText(value)
            }
            if ("lists".equals(field) && value != null && !"".equals(value)) {
                value = new JsonSlurper().parseText(value)
            }
            if ("subscribers".equals(field) && value != null && !"".equals(value)) {
                value = new JsonSlurper().parseText(value)
            }
            if ("popupType".equals(field) && value != null && !"".equals(value)) {
                value = new JsonSlurper().parseText(value)
            }
            bb.put(field, value)
        }
        bb.put("id", resource.id)
        return bb
    }

    /**
     * 查询弹窗列表
     * @param o
     * @param integer1
     * @param integer2
     * @return
     */
    def list(params,popupKey, page, row) {



        //在线状态
        def publishType = params.publishType
        //群组可见状态
        def lists = params.lists

        def publishTypeSegmentSql = ""

        def timeSegmentSql = ""

        def orderBySegmentSql=" order by prirotiy asc "

        if("1" == publishType){ //草稿
            publishTypeSegmentSql=" and status = :pt1 "
        }else if("2" == publishType){ //尚未开始
            publishTypeSegmentSql=" and status = :pt1 and start_time > :startTime "
        }else if("3" == publishType){ //目前在线
            publishTypeSegmentSql=" and status = :pt1  "
            timeSegmentSql=" and start_time <= :startTime and end_time > :endTime "
        }else if("4" == publishType){ //已下线
            publishTypeSegmentSql=" and status = :pt1 "
            //timeSegmentSql=" and start_time <= :startTime and end_time > :endTime "
//            orderBySegmentSql=" order by date_created desc "
        }else if("5" == publishType){ //自动流筛选 已发布状态的source
            publishTypeSegmentSql=" and status = :pt1 "
        }

        def listsSegmentSql = ""
        if(lists && "all" != lists){
            listsSegmentSql=" and lists like :q "
            if("all-customer" == lists){
                listsSegmentSql=" and subscribers like :sub "
            }else if("all-register" == lists){
                listsSegmentSql=" and lists like :q and subscribers like :sub "
            }
        }

        def offset = (page - 1) * row
        def sql = """
            select 
                id,tenant_id,version,user_oriented,popup_name,popup_explain,start_time,end_time,subscribers,lists,file_type,file_url,image_scale,banner_file_title,content,action_layout,actions,brand,platform,language,version_scrope,application_version,status,banner_key,prirotiy,service_big_order_index,service_small_order_index,creator_id,creator_name,layout,popup_poll_type,popup_time,service_id,custom_property,extra,publish_type,service_type_id,temp_id,message_id,attr1,attr2,date_created,last_updated,popup_type,service_type,cl_cp,mz_cm,cl_source2  
            from 
                extpopup_resource_draft 
            where banner_key = :popupKey
            ${publishTypeSegmentSql}
            ${listsSegmentSql}
            ${timeSegmentSql}
			${orderBySegmentSql}
            limit $offset, $row
        """

        log.info("extpopup_resource_draft sql : ${sql}")
        def query = nativeSqlService.createSqlQuery(sql, ExtpopupResourceDraft.class)
        query.setParameter("popupKey", popupKey)
        if(lists && "all" != lists){
            if("all-customer" == lists){
//                query.setParameter("q", "%all-customer%")
                query.setParameter("sub", "%7%")
            }else if("all-register" == lists){
                query.setParameter("q", "%all-customer%")
                query.setParameter("sub", "%6%")
            }else{
                query.setParameter("q", "%listId%")
            }
        }
        Date nowDate = new Date()
        if("1" == publishType){ //草稿
            query.setParameter("pt1", "D")
        }else if("2" == publishType){ //尚未开始
            query.setParameter("pt1", "P")
            query.setParameter("startTime", nowDate)
        }else if("3" == publishType){ //目前在线
            query.setParameter("pt1", "P")
            query.setParameter("startTime", nowDate)
            query.setParameter("endTime", nowDate)
        }else if("4" == publishType){ //已下线
            query.setParameter("pt1", "O")
            //timeSegmentSql=" and start_time <= :startTime and end_time > :endTime "
        }else if("5" == publishType){ //自动流筛选 已发布状态的source
            query.setParameter("pt1", "P")
        }
        List<ExtpopupResourceDraft> list = query.list()
        def aa = []
        list.each { it ->
            def bb = [:]
            if ("P".equals(it.status)) {
                if (new Date() > it.endTime) {
                    //修改状态，后台自动下线
                    it.status = "O"
                    it.save(flush: true)
                }
            }
            def entity = nativeInsertService.getDomainFieldNameList(ExtpopupResourceDraft.class)
            entity?.each { field ->
                def value = it."${field}"
                if ("actions".equals(field) && value != null && !"".equals(value)) {
                    value = new JsonSlurper().parseText(value)
                }
                if ("lists".equals(field) && value != null && !"".equals(value)) {
                    value = new JsonSlurper().parseText(value)
                }
                if ("subscribers".equals(field) && value != null && !"".equals(value)) {
                    value = new JsonSlurper().parseText(value)
                }
                if ("popupType".equals(field) && value != null && !"".equals(value)) {
                    value = new JsonSlurper().parseText(value)
                }
                bb.put(field, value)
            }
            bb.put("id", it.id)
            aa << bb
        }
        def res = [rows: aa]
        int count = ExtpopupResourceDraft.countByBannerKey(popupKey as String)
        res['records'] = count
        res["filterStatus"]=params.publishType;
        return res
    }

    def checkActiveTimeById(id) {
        ExtpopupResourceDraft prd = ExtpopupResourceDraft.findById(id)
        Date d = new Date()
        if (d < prd.startTime || d > prd.endTime) {
            prd.status = "O"
        }
        return prd
    }

    /**
     * 获取上传接口路径
     * @param tenantId
     * @return
     */
    def getUploadPath(tenantId) {
        String uploadPath = "/image/upload"
        log.info("getUploadPath tenantId: ${tenantId}")
        def row = ExtpopupUploadPath.findByTenantId(tenantId as Integer)
        log.info("getUploadPath row: ${row}")
        if (row) {
            if (null != row.getUploadPath() && !"".equals(row.getUploadPath())) {
                uploadPath = "/dynamic/uow-modal/upload/popup/image/upload"
            }
        }
        log.info("getUploadPath uploadPath: ${uploadPath}")
        return uploadPath
    }

    /**
     * 上传文件
     * @param tenantId
     * @param file
     * @return
     */
    def upload(uploadPath, MultipartFile file, fileName, fileType, fileSize) {
        def client = SSLClient2.createSSLClientDefault()//HttpClients.createDefault()
        def result
        try {
            log.info("=== begin to upload file")
            def httpPost = new HttpPost("${bmwUrl}${uploadPath}")
            //def httpPost = new HttpPost("${bmwUrl}${uploadPath}?fileType="+fileType)
            def builder = MultipartEntityBuilder.create()
            builder.setCharset(StandardCharsets.UTF_8)
            builder.addBinaryBody("file", file.inputStream, ContentType.MULTIPART_FORM_DATA, fileName as String)

            def contentType = ContentType.create(ContentType.TEXT_PLAIN.getMimeType(), StandardCharsets.UTF_8)
            builder.addPart("fileType", new StringBody(fileType as String, contentType))

            def entity = builder.build()
            httpPost.setEntity(entity)

            def appId = java.util.UUID.randomUUID().toString()
            long timestamp = System.currentTimeMillis()
            httpPost.setHeader("timestamp", timestamp as String)
            httpPost.setHeader("tranSource", tranSource as String)
            httpPost.setHeader("appId", appId)
            def sign = Sha256Util.getSHA256(salt + appId + timestamp)
            httpPost.setHeader("sign", sign)
            def response = client.execute(httpPost)
            def res = EntityUtils.toString(response.getEntity(), "UTF-8");
            res = JSON.parse(res)
            def state
            def url
            if (res.isSuccess) {
                state = "success"
                url = res.data.url
            } else {
                state = "failed"
                url = ""
            }
            result = [
                    "state": state,
                    "size" : fileSize,
                    "uuid" : appId,
                    "url"  : url
            ]
            log.info("Upload result $result")
            if (result) {
                return result
            } else {
                return null
            }

        } catch (IOException e) {
            log.error(e.message, e)
        } catch (Exception e) {
            log.error(e.message, e)
        } finally {
            try {
                client.close()
            } catch (IOException e) {
                log.error(e.message, e)
            }
        }
        return result
    }

    /**
     * 检查customProperty是否被使用
     * @return
     */
    def checkCustomPropertyUsage(ids, tenantId) {
        List<ExtpopupResourceDraft> resourceList = ExtpopupResourceDraft.findAllByTenantId(tenantId as Integer)
        List<String> usedIds = new ArrayList<>()
        resourceList.each { r ->
            if (r.customProperty) {
                Map propertyMap = objectMapper.readValue(r.customProperty as String, Map.class)
                for (String key : propertyMap.keySet()) {
                    if (!usedIds.contains(key)) {
                        usedIds.add(key)
                    }
                }
            }
        }
        Map<String, Boolean> reMap = new HashMap<>()
        List<String> delIds = Arrays.asList(ids.split(","))
        delIds.each { id ->
            if (usedIds.contains(id)) {
                reMap.put(id, true)
            } else {
                reMap.put(id, false)
            }
        }
        return reMap
    }

}
