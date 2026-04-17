package popup

import grails.converters.JSON
import grails.gorm.transactions.Transactional
import groovy.json.JsonSlurper
import org.apache.commons.lang.StringUtils
import org.springframework.beans.factory.annotation.Value
import redis.clients.jedis.Jedis
import grails.plugin.json.builder.JsonOutput

import java.util.regex.Matcher
import java.util.regex.Pattern

@Transactional
class ExtPopupModelService {

    @Value('${kafka.sendCustomer.topic}')
    String topic

    def currentTenant
    def redisService
    def nativeSqlService
    def extPopupResourceService
    def uowDataToPopupService
    def kafkaProducerService
    def nativeInsertService

    static concurrent = false
    /**
     * 生成popupKey
     * @return
     */
    def generatePopupKey() {
        def uuid = java.util.UUID.randomUUID().toString().replace("-", "")
        def key = uuid.substring(0, 7)
        def isNotUsed = checkingPopupKeyIsNotUsed(key)
        if (!isNotUsed) {
            key = generatePopupKey()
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
    def checkingPopupKeyIsNotUsed(popupKey) {
        int count = ExtpopupModelDraft.countByBannerKey(popupKey as String)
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
        def key = generatePopupKey()
        ExtpopupModelDraft modelDraft = new ExtpopupModelDraft()
        modelDraft.tenantId = it.tenantId
        modelDraft.channelId = it.channelId as long
        modelDraft.bannerKey = key
        modelDraft.mode = it.mode
        modelDraft.name = it.name
        modelDraft.status = it.status
        modelDraft.fileCount = 0
        modelDraft.size = it.size
        modelDraft.groupId = 0
        modelDraft.creatorId = it.creatorId
        modelDraft.creatorName = it.creatorName
//        //CMC Channel ID
//        modelDraft.mzCm = it.mzCm

        def res = [code: 20000, msg: "ok", id: []]
        if ("P".equals(it.status)) {
            if ("P".equals(modelDraft.status)) {
                //发布弹窗到宝马接口：
                def res1 = sendPopupDataPublish(modelDraft)
                if (res && res.code != 20000) {
                    res = res1
                }
            } else {
                def emd = getPopupModelStatus(modelDraft.channelId, modelDraft.tenantId, "P")
                if (emd.size() > 0) {
                    res.code = 20003
                    res.msg = "该渠道已经发布了一个资源位，不能再多发布"
                    modelDraft.status = "D"
                } else {
                    modelDraft.status = "P"
                    //发布弹窗到宝马接口：
                    def res1 = sendPopupDataPublish(modelDraft)
                    if (res && res.code != 20000) {
                        res = res1
                    }
                }
            }
        }
        modelDraft.save(flush: true)
        if (res.code == 20000) {
            log.info("Model save reponse data: ${modelDraft}")
            return modelDraft
        } else if (res.code == 20001) {
            log.info("Model 20001 reponse res: ${res}")
            return res
        } else if (res.code == 20003) {
            log.info("Model 20003 reponse data: ${res}")
            return res
        } else {
            res.code = 20002
            log.info("Model 20002 reponse data: ${res}")
            return res
        }
    }


    def getPopupModelStatus(channelId, tenantId, status) {
        def emds = ExtpopupModelDraft.findAllByChannelIdAndTenantIdAndStatus(channelId, tenantId, status)
        log.info("getPopupModelStatus emd count: ${emds.size()}")
        return emds
    }

    /**
     * 发布弹窗
     * @param data
     */
    def sendPopupDataPublish(ExtpopupModelDraft modelDraft) {
        def tenantId = currentTenant.get()
        def res = [code:20000,msg:"ok",id: []]
        List<ExtpopupResourceDraft> erds = ExtpopupResourceDraft.findAllByBannerKeyAndStatus(modelDraft.bannerKey,"D")
        erds?.each {erd ->
            log.info("弹窗发布 查询所有未发布弹窗 ExtpopupResourceDraft: [id: ${erd.id},prirotiy: ${erd.prirotiy},popupName: ${erd.popupName},popupExplain: ${erd.popupExplain},status: ${erd.status}]")
            if(new Date() > erd.startTime){
                res.code = 20001
                res.id.add(erd.id)
                res.msg = "发布时间不能晚于弹窗有效期起始时间"
                return false
            }
            //附加信息解析
            def customProperty = new JsonSlurper().parseText(erd.customProperty)
            //附加信息中选择的版本范围符号，如:>=、=、<
            def versionScrope
            //附加信息中选择的版本值，如:1.6.0
            String applicationVersion
            def serviceType
            Set<String> list1 = customProperty.keySet()
            def list = ExtpopupConfig.findAllByTenantIdAndChannelId(tenantId, modelDraft.channelId)
            list.each { extcf ->
                def aa = new JsonSlurper().parseText(extcf.value)
                list1.each { it2 ->
                    aa.each { it ->
                        if (it2 as Long == it.id) {
                            def version = it.label
                            if ("AppVersion".equals(version)) {
                                applicationVersion = customProperty."${it2}"
                            }
                            if ("AppVersionRequired".equals(version)) {
                                versionScrope = customProperty."${it2}"
                            }
                            if ("ServiceTypeId".equals(version)) {
                                serviceType = customProperty."${it2}" ? customProperty."${it2}" as int : null
                            }
                        }
                    }
                }
            }
            def version
            if (!versionScrope) {
                log.info("sendPopupDataPublish versionScrope: ${versionScrope}")
                return res
            }
            if (">=".equals(versionScrope)) {
                version = applicationVersion
            } else if ("=".equals(versionScrope)) {
                version = applicationVersion + "~" + applicationVersion
            } else if ("<=".equals(versionScrope)) {
                version = "0.0.1" + "~" + versionScrope
            } else if ("<".equals(versionScrope)) {
                Pattern p = Pattern.compile("\\d");
                Matcher m = p.matcher(applicationVersion); // 获取 matcher 对象
                def b = ""
                while (m.find()) {
                    b += applicationVersion.charAt(m.start())
                }
                log.info("===>sendPopupDataPublish b: ${b}")
                def aa = Integer.parseInt(b) - 1 as String
                def g = aa.toCharArray()
                version = "0.0.1" + "~" + g.join(".")
            }
            //查询或生成消息的类型servicetype（GET||POST  {{Url}}/api/v1/servicetype）该接口中的ID 作为serviceId
            def subscriber
            if (serviceType == 1) {
                subscriber = 1
            } else {
                def subscribers = new JsonSlurper().parseText(erd.subscribers)
                if (subscribers.size() == 1) {
                    if ("7".equals(subscribers[0])) {
                        subscriber = 7
                    } else if ("6".equals(subscribers[0])) {
                        subscriber = 6
                    }
                } else if (subscribers.size() == 2) {
                    subscriber = 4
                }
            }
            def actions = new JsonSlurper().parseText(erd.actions) as Map
            log.info("actions  : ${actions as JSON}")
            def actionsReturn = []
            actions.each { field ->
                if ((field.type == "applink" || field.type == "weblink") && field.action != null) {
                    if (StringUtils.isNotBlank(erd.clCp) &&StringUtils.isNotEmpty(erd.clCp)  && !field.action.contains("cl_cp")) {
                        if (field.action.contains("?")) {
                            field.action += "&cl_cp=" + erd.clCp
                        } else {
                            field.action += "?cl_cp=" + erd.clCp
                        }
                    }else if(erd.clCp != null && field.action.contains("cl_cp")){
                        field.action = replaceAccessTokenReg(field.action,"cl_cp",erd.clCp)
                    }

                    if (erd.mzCm != null && !field.action.contains("mz_cm")) {
                        if (field.action.contains("?")) {
                            field.action += "&mz_cm=" + erd.mzCm
                        } else {
                            field.action += "?mz_cm=" + erd.mzCm
                        }
                    }else if(erd.mzCm != null && field.action.contains("mz_cm")){
                        field.action = replaceAccessTokenReg(field.action,"mz_cm",erd.mzCm)
                    }
                    if (StringUtils.isNotBlank(erd.clSource2) &&StringUtils.isNotEmpty(erd.clSource2)  && !field.action.contains("cl_source2")) {
                        if (field.action.contains("?")) {
                            field.action += "&cl_source2=" + erd.clSource2
                        } else {
                            field.action += "?cl_source2=" + erd.clSource2
                        }
                    }else if(erd.clSource2 != null && field.action.contains("cl_source2")){
                        field.action = replaceAccessTokenReg(field.action,"cl_source2",erd.clSource2)
                    }
                }
                actionsReturn.add(field)
            }
            def params2Actions = JsonOutput.toJson(actionsReturn)
            def params2 = [
                    "title"        : erd.bannerFileTitle ? erd.bannerFileTitle : null,                //标题配置：标题
                    "content"      : erd.content ? erd.content : null,//内容配置：内容
                    "media"        : erd.fileUrl ? erd.fileUrl : null,//"https://ss0.bdstatic.com/70cFvHSh_Q1YnxGkpoWK1HF6hhy/it/u=2120759467,1044636437&fm=11&gp=0.jpg", //图片地址
                    "mediaType"    : erd.fileUrl ? "image" : null,// == 1?"image":"",   //弹窗媒体类型，本期只支持图片，默认传"image"
                    "serviceTypeId": subscriber,     //servicetype接口返回的ID
                    "aspectRatio"  : erd.imageScale ? erd.imageScale as Double : 0,    //图片显示比例值，例如：16:9,值就是0.52
                    "layout"       : erd.layout ? erd.layout : "alertDialog", //必填项 目前只能传 alertDialog,弹窗类型，本期只支持警示类，默认传 "alertDialog"
                    "actionLayout" : erd.actionLayout ? erd.actionLayout : "vertical",//必填项 默认值 vertical 可传入的值： 垂直和水平分布 vertical || horizontal
                    "actions"      : params2Actions         //必填项
            ]
            //生成模板（POST/api/v1/messagetemplate）该接口决定了APP中message 呈现的样式及内容。返回实体  其中ID 将作为templateID
            log.info("sendPopupDataPublish messagetemplate2: ${params2 as JSON},popupName: ${erd.popupName},id: ${erd.id}")
            def res2 = uowDataToPopupService.messagetemplate(params2)
            log.info("sendPopupDataPublish res2: ${res2 as JSON}")
            if(res2.code != 20000){
                res.code = res2.code
                res.msg = res2.description
                return res
            }

            def params3 = [
                    "templateID"   : res2.data.id,    //messagetemplate接口返回的ID
                    "prirotiy"     : erd.prirotiy ? erd.prirotiy : 1,      //必填项 排序值 该值 可用于 同小类型内的消息优先级 值越小优先程度越高 1 优先级最高 128 优先级最低
                    "popupTime"    : erd.popupTime ? erd.popupTime : 3,    //倒计时显示时长，本期不设置倒计时，默认传值待定，需要EE后续给出
                    "serviceTypeId": subscriber as Integer, //servicetype接口返回的id
                    "brand"        : erd.brand as Integer,         //品牌 1:BMW; 2:MINI; 3:BMW&MINI
                    "platform"     : erd.platform as Integer,      //平台 1:IOS; 2:ANDROID; 3:IOS&ANDROID
                    "language"     : erd.language,   //语言 en||zh
                    //版本区间 1.6.0 表示 1.6.0 以上版本 || 1.2.0~1.6.0 表示 1.2.0~1.6.0 版本 当只有限制版本（1.6.0）包含 1.6.0 上限时建议输入 0.0.1~1.6.0
                    //当只有限制版本（1.6.0）不包含 1.6.0 上限时建议输入 0.0.1~1.5.99999
                    "version"      : version,
                    "startTime"    : erd.startTime, //UTC
                    "endTime"      : erd.endTime,   //UTC
                    "userOriented" : erd.userOriented ? erd.userOriented : false //必填项 默认 false true 是否需要对特定owner（USID列表）显示
            ]

            log.info("sendPopupDataPublish message3: ${params3},popupName: ${erd.popupName},id: ${erd.id}")
            //生成消息（POST {{Url}}/api/v1/message）该接口主要决定消息的类型，绑定的模板，平台，手机类型，app版本号，有效时间期限， 是否限制发送对象（USID），及优先发送等级 返回 ID
            def res3 = uowDataToPopupService.message(params3)
            log.info("sendPopupDataPublish res3: ${res3}")
            if (res3.code != 20000) {
                res.code = res3.code
                res.msg = res3.description
                return res
            }
            //绑定消息与USID（PUT {{Url}}/api/v1/message/{ID}/usidmapping）该接口用来决定用户可发送的USID列表（目前限定每次调用上线200，建议USID列表上线100上传效率更高，另外不建议设计时多线程并发调用接口）参数ID表示消息ID
            if (erd.lists && !"".equals(erd.lists)) {
                def key = "${UUID.randomUUID()}_${subscriber}_${res2.data.id}_${res3.data.id}_send"
                redisService.withRedis { Jedis jedis ->
                    jedis.set(key, "true")
                }
                log.info("sendPopupDataPublish kafka: ${[id: res3.data.id, lists: erd.lists, key: key]}")
                kafkaProducerService.send(topic, "${UUID.randomUUID()}_${res3.data.id}_send", [id: res3.data.id, lists: erd.lists, key: key])
            }
            /*erd.serviceTypeId = subscriber
            erd.tempId = res2.data.id
            erd.messageId = res3.data.id
            erd.status = "P"
            erd.publishType = "on"
            erd.save(flush:true)*/
            updateResourceDraftById(subscriber,res2.data.id,res3.data.id,"P","on",erd.id)
        }
        log.info("sendPopupDataPublish res: ${res}")
        return res
    }

    /**
     * 根据主键ID更新弹窗信息
     * @param serviceTypeId
     * @param tempId
     * @param messageId
     * @param status
     * @param publishType
     * @param id
     * @return
     */
    def updateResourceDraftById(int serviceTypeId,int tempId,int messageId,String status,String publishType,int id){
        def count = 0
        try{
            log.info("弹窗发布 updateResourceDraftById param: [serviceTypeId: ${serviceTypeId},tempId: ${tempId},status: ${status},publishType: ${publishType},id: ${id}]")
            def sql = "UPDATE extpopup_resource_draft SET publish_type = :publishType , service_type_id = :serviceTypeId , status = :status , temp_id = :tempId, message_id = :messageId WHERE id =:id"
            def query = nativeSqlService.createSqlQuery(sql)
            query.setParameter("publishType",publishType)
            query.setParameter("serviceTypeId",serviceTypeId)
            query.setParameter("status",status)
            query.setParameter("tempId",tempId)
            query.setParameter("messageId",messageId)
            query.setParameter("id",id)
            count = query.executeUpdate()
            log.info("弹窗发布 updateResourceDraftById success result: [count: ${count}]")
            return count
        } catch(Exception e){
            count = -1
            log.info("弹窗发布 updateResourceDraftById failed result: [count: ${count}]")
            return count
        }
    }

    public static void main(String[] args){
        def a = "1.5.0"
        def b = a.split(".")
        System.out.println("===>b: " + b)
    }

    /**
     * 删除资源位
     * @param id
     * @return
     */
    def delete(id) {
        def modelDraft = ExtpopupModelDraft.findById(id as Long)
        if (modelDraft) {
            extPopupResourceService.deleteByPopupKey(modelDraft.bannerKey)
            modelDraft.delete(flush: true)
        }
        def res = [code: 'success', id: id]
        return res
    }

    /**
     * 删除资源位详情 by channelId
     * @return
     */
    def deleteByChannelId(channelId) {
        def list = ExtpopupModelDraft.findAllByChannelId(channelId as Long)
        list.each { it ->
            extPopupResourceService.deleteByPopupKey(it.bannerKey)
            it.delete(flush: true)
        }
    }

    /**
     * 更新资源位
     * @param id
     * @param it
     */
    def update(id, data) {
        def modelDraft = ExtpopupModelDraft.findById(id as Long)
        def res = [code: 20000, msg: "ok", id: []]
        modelDraft.mode = data.mode
        modelDraft.name = data.name
        modelDraft.size = data.size
        modelDraft.type = data.type
        //CMC Channel ID
        modelDraft.mzCm = String.valueOf(data.mzCm)
        if ("P".equals(data.status)) {
            if ("P".equals(modelDraft.status)) {
                //发布弹窗到宝马接口：
                def res1 = sendPopupDataPublish(modelDraft)
                if (res && res.code != 20000) {
                    res = res1
                }
            } else {
                def emd = getPopupModelStatus(modelDraft.channelId, modelDraft.tenantId, "P")
                if (emd.size() > 0) {
                    res.code = 20003
                    res.msg = "该渠道已经发布了一个资源位，不能再多发布"
                    data.status = "D"
                } else {
                    modelDraft.status = "P"
                    //发布弹窗到宝马接口：
                    def res1 = sendPopupDataPublish(modelDraft)
                    if (res && res.code != 20000) {
                        res = res1
                    }
                }
            }
        } else if ("D".equals(data.status)) {
            if (!"PD".equals(modelDraft.status)) {
                if ("P".equals(modelDraft.status)) {
                    modelDraft.status = "PD"
                } else {
                    modelDraft.status = "D"
                }
            }
        } else {
            modelDraft.status = data.status
        }
        modelDraft.save(flush: true)
        if (res.code == 20000) {
            log.info("Model1 save reponse data: ${modelDraft}")
            return modelDraft
        } else if (res.code == 20001) {
            log.info("Model2 save reponse res: ${res}")
            return res
        } else if (res.code == 20003) {
            log.info("Model3 save reponse res: ${res}")
            return res
        } else {
            res.code = 20002
            log.info("Model4 save reponse res: ${res}")
            return res
        }
    }


    /**
     * 移动分组
     * @param modelIds
     * @param groupId
     * @return
     */
    def changeGroup(modelIds, groupId) {
        modelIds.each { it ->
            def modelDraft = ExtpopupModelDraft.findById(it as Long)
            if (modelDraft) {
                modelDraft.groupId = groupId as Long
                modelDraft.save(flush: true)
            }
        }
        def res = [code: "success"]
        res.groupId = groupId
        return res
    }
    /**
     * 更新附件数量
     * @param popupKey
     * @return
     */
    def updateFileCount(popupKey) {
        def sql1 = nativeSqlService.createSqlQuery("select count(id) from extpopup_resource_draft where banner_key = '${popupKey}' and file_url <> \"\" and file_url is not null")
        def count = sql1.uniqueResult()
        def hql = "update extpopup_model_draft set file_count=${count} where banner_key='${popupKey}'"
        def sql = nativeSqlService.createSqlQuery(hql)
        sql.executeUpdate()
    }

    /**
     * 查询单个资源位
     * @param id
     * @return
     */
    def get(id) {
        def modelDraft = ExtpopupModelDraft.findById(id as Long)
        return modelDraft
    }

    /**
     * 查询单个资源位
     * @param popupKey
     * @return
     */
    def getByPopupKey(bannerKey) {
        def modelDraft = ExtpopupModelDraft.findByBannerKey(bannerKey as String)
        return modelDraft
    }

    /**
     * 查询资源位列表
     * @param channelId
     * @param page
     * @param row
     * @return
     */
    def list(param,page, row) {
        def aa = []

        def keyWord=param.keyWord;
        def groupId=param.groupId;
        def channelId=param.channelId;
        def type=param.type;

        def andGroup = ""
        def andType="";
        def andName = ""
        def offset = (page - 1) * row
        def sql = "select  *   from  extpopup_model_draft  where channel_id=:channelId"
        if (groupId != -1) {
            andGroup = " and group_id = :groupId "
            sql += andGroup
        }
        if(StringUtils.isNotBlank(type)){
            andType = " and type = :type "
            sql += andType
        }
        if (StringUtils.isNotBlank(keyWord)) {
            andName = " and (name like concat('%', :keyWord1, '%') or banner_key like concat('%', :keyWord2, '%')) "
            sql += andName
        }
        sql += " order by last_updated desc limit $offset, $row"
        log.info("modal list sql:${sql}")
        def query = nativeSqlService.createSqlQuery(sql, ExtpopupModelDraft.class)
        query.setParameter("channelId", channelId as Long)
        if (groupId != -1) {
            query.setParameter("groupId", groupId)
        }
        if(StringUtils.isNotBlank(type)){
            query.setParameter("type", type)
        }
        if (StringUtils.isNotBlank(keyWord)) {
            query.setParameter("keyWord1", keyWord)
            query.setParameter("keyWord2", keyWord)
        }
        def data = query.list()
        def entity = nativeInsertService.getDomainFieldNameList(ExtpopupModelDraft.class)
        data.each { it ->
            def bb = [:]
            ExtpopupResourceDraft source = ExtpopupResourceDraft.findByBannerKeyAndStatus(it.bannerKey, "D")
            entity?.each { field ->
                def value = it."${field}"
                bb.put(field, value)
            }
            bb.put("id", it.id)
            if (source) {
                bb.put("flag", true)  //有草稿状态的弹窗，可以发布
            } else {
                bb.put("flag", false) //没有草稿状态的弹窗，不可以发布
            }
            aa.add(bb)
        }
        def res = [rows: aa]
        def sql2 = "select count(*) from extpopup_model_draft where channel_id = :channelId "
        if (groupId != -1) {
            sql2 += andGroup//" and group_id=:groupId"
        }
        if(StringUtils.isNotBlank(type)){
            sql2 += andType
        }
        if (keyWord) {
            sql2 += andName
        }
        def countSql = nativeSqlService.createSqlQuery(sql2)
        countSql.setParameter("channelId", channelId as Long)
        if (groupId != -1) {
            countSql.setParameter("groupId", groupId)
        }
        if(StringUtils.isNotBlank(type)){
            countSql.setParameter("type", type)
        }
        if (keyWord) {
            countSql.setParameter("keyWord1", keyWord)
            countSql.setParameter("keyWord2", keyWord)
        }
        int count = countSql.list()?.getAt(0) ?: 0
        res['records'] = count
        return res
    }

    /**
     * 更新资源位状态
     * @param bannerKey
     * @param status
     */
    def updateStatus(bannerKey, status) {
        def modelDraft = ExtpopupModelDraft.findByBannerKey(bannerKey as String)
        if ("P".equals(status)) {
            //发布弹窗到宝马接口：
            sendPopupDataPublish(modelDraft)
        } else if ("D".equals(status)) {
            if (!"PD".equals(modelDraft.status)) {
                if ("P".equals(modelDraft.status)) {
                    modelDraft.status = "PD"
                } else {
                    modelDraft.status = "D"
                }
            }
        } else {
            modelDraft.status = status
        }
        modelDraft.save(flush: true)
    }

     static String replaceAccessTokenReg(String url, String name, String accessToken) {
        if (StringUtils.isNotBlank(url) && StringUtils.isNotBlank(accessToken)) {
            url = url.replaceAll("(" + name + "=[^&]*)", name + "=" + accessToken);

        }

        return url;

    }
}
