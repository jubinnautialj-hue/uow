package app

import common.Constants
import common.ErrorCode
import common.ReqUtils
import grails.converters.JSON
import grails.gorm.transactions.Transactional
import grails.plugin.json.builder.JsonOutput
import grails.rest.RestfulController
import groovy.json.JsonSlurper
import groovy.util.logging.Slf4j
import net.logstash.logback.encoder.org.apache.commons.lang3.StringUtils
import org.joda.time.DateTime
import org.springframework.beans.factory.annotation.Value
import org.springframework.web.multipart.MultipartFile
import redis.clients.jedis.Jedis

/**
 * Created by cc on 2020/5/27.
 */
@Slf4j
class CampaignController extends RestfulController {

    @Value('${imgServer.serverUrl}')
    String imgServerUrl

    @Value('${rediskey.vin.validtime}')
    Integer validTime

    def currentTenant
    def campaignService
    def vehicleService
    def currentUser
    def imageService
    def redisService

    CampaignController() {
        super(CampaignTemplate)
    }

    @Transactional
    def save() {
        CampaignTemplate template = createResource()
        template.validate()
        if (template.hasErrors()) {
            log.info("template errors: ${template.errors}")
            render ReqUtils.errMsg(ErrorCode.DATA_NOT_FOUND, "save template validate error!") as JSON
            return
        }
        if (StringUtils.isBlank(template.uuid)) {
            log.error("failed to save template uuid")
            render ReqUtils.errMsg(ErrorCode.VALIDATE_ERROR, "no uuid error") as JSON
            return
        }
        if (StringUtils.isBlank(template.name)) {
            log.error("failed to save template name")
            render ReqUtils.errMsg(ErrorCode.VALIDATE_ERROR, "no name error") as JSON
            return
        }
        CampaignTemplate temp =CampaignTemplate.findByName(template.name)
        if(temp != null){
            log.error("Message name already exists")
            render ReqUtils.errMsg(ErrorCode.VALIDATE_ERROR, "Message name already exists") as JSON
            return
        }
        try {
            if (StringUtils.isBlank(template.title)) {
                template.title = ""
            } else {
                if (template.title.length() > 50) {
                    render ReqUtils.errMsg(ErrorCode.LENGTH_ERROR, "length  limit 50") as JSON
                    return
                }
            }
            if (StringUtils.isBlank(template.text)) {
                template.text = ""
            } else {
                if (template.text.length() > 5000) {
                    render ReqUtils.errMsg(ErrorCode.LENGTH_ERROR, "length  limit 5000") as JSON
                    return
                }
            }
            if (StringUtils.isBlank(template.shortText)) {
                template.shortText = ""
            } else {
                if (template.shortText.length() > 255) {
                    render ReqUtils.errMsg(ErrorCode.LENGTH_ERROR, "length  limit 255") as JSON
                    return
                }
            }
            /*if (template.visibleTo.before(System.currentTimeMillis())) {
                render ReqUtils.errMsg(ErrorCode.LENGTH_ERROR, "visibleTo invalid") as JSON
                return
            }
*/
            if (template.groupId == null) {
                template.groupId = -1
            }
            if (StringUtils.isBlank(template.vinsListName)) {
                template.vinsListName = ""
            }
            if (StringUtils.isBlank(template.status)) {
                template.status = "PLANNED"
            }

            def user = currentUser.get()
            if (user) {
                template.creatorId = user.userId
                template.creator = user.userName
                log.info("userName: ${user.userName} userId:${user.userId} ")
            }

            template.save flush: true
            log.info("template:${template}")
            
        } catch (Exception ex) {
            log.error("failed to save template templateId ${params.id}", ex)
            render ReqUtils.errMsg(ErrorCode.DB_ERROR, "db save error")
        }
        // render ReqUtils.errMsg(ErrorCode.SUCCESS, "success") as JSON
                render ([errcode:0,success:"success",id:template.id] as JSON)

    }

    @Transactional
    def update() {
        CampaignTemplate template = queryForResource(params.id)
        def msgName = template.name
        if (template == null) {
            render ReqUtils.errMsg(ErrorCode.NOT_FIND_ERROR, "template not find error!") as JSON
            return
        }
        if (StringUtils.isBlank(template.uuid)) {
            log.error("failed to save template uuid")
            render ReqUtils.errMsg(ErrorCode.VALIDATE_ERROR, "no uuid error")
            return
        }


        try {
            template.properties = getObjectToBind()
            template.validate()
            if (StringUtils.isBlank(template.title)) {
                template.title = ""
            }
            if (StringUtils.isBlank(template.text)) {
                template.text = ""
            }
            if (StringUtils.isBlank(template.shortText)) {
                template.shortText = ""
            }
            if (StringUtils.isBlank(template.name)) {
                template.name = ""
            }
            if (template.groupId == null) {
                template.groupId = -1
            }
            if (StringUtils.isBlank(template.vinsListName)) {
                template.vinsListName = ""
            }
            //更新校验名称不能已经存在
            if(msgName != template.name){
                CampaignTemplate temp =CampaignTemplate.findByName(template.name)
                if(temp != null){
                    log.error("Message name already exists")
                    render ReqUtils.errMsg(ErrorCode.VALIDATE_ERROR, "Message name already exists") as JSON
                    return
                }
            }
            /*if (StringUtils.isBlank(template.status)) {
                template.status = ""
            }*/
            def user = currentUser.get()
            if (user) {
                template.creatorId = user.userId
                template.creator = user.userName
                log.info("userName: ${user.userName} userId:${user.userId} ")
            }

            template.save flush: true
        } catch (Exception ex) {
            log.error("failed to update template templateId ${params.id}", ex)
            render ReqUtils.errMsg(ErrorCode.DB_ERROR, "db update error")
        }

        render ReqUtils.errMsg(ErrorCode.SUCCESS, "success") as JSON
    }

    @Transactional(readOnly = true)
    def findById() {
        int templateId
        try {
            templateId = StringUtils.trim(params.id) as int
        } catch (Exception ex) {
            log.error("failed to parse the input templateId ${params.id}", ex)
            render ReqUtils.errMsg(ErrorCode.VALIDATE_ERROR, "no templateId error")
            return
        }
        CampaignTemplate template = CampaignTemplate.findById(templateId)
        if (template == null) {
            render ReqUtils.errMsg(ErrorCode.NOT_FIND_ERROR, "template not find error!") as JSON
            return
        }
        def res = [errcode: ErrorCode.SUCCESS, errmsg: "success", data: template]
        render res as JSON
    }

    @Transactional(readOnly = true)
    def list() {
        def data = request.JSON
        log.info("data: ${data as JSON}")
        def groupId = data.groupId
        def page = data.page
        def row = data.rows
        def keyWord = data.keyWord ? data.keyWord : ""
        def sendType = data.sendType? data.sendType : ""
        def templateStatus = data.status? data.status : ""
        // groupId =-1 为全部 0为未分组
        if (groupId == null) {
            groupId = -1
        } else {
            groupId = groupId as Integer
        }
        if (!page || page == null) {
            page = 1
        } else {
            page = page as Integer
        }
        if (!row || row == null) {
            row = 10
        } else {
            row = row as Integer
        }
        def currentTenantId = currentTenant.get()
        def listParam=[:];
        listParam.keyWord=keyWord;
        listParam.sendType=sendType;
        listParam.status=templateStatus;
        def result = campaignService.list(listParam, currentTenantId, groupId, page, row)

        log.info("result: ${result as JSON}")
        def res = [errcode: ErrorCode.SUCCESS, errmsg: "success", data: result]
        render res as JSON

    }

    /**
     * 上传附件
     * @return
     */
    def upload() {
        MultipartFile file = request.getFile('file')
        if (file == null || file.empty) {
            render status: 404, text: "File cannot be empty"
            return
        }
        String contentType = file.contentType
        String fileName = file.originalFilename
        log.info("upload file name $fileName")
        if (!contentType.startsWith("image/")) {
            return render(status: 400, text: "image type is wrong")
        }
        if (file.bytes.length > 5 * 1024 * 1024) {
            render status: 400, text: "File size exceeds maximum 5m"
            return
        }
        def result = imageService.upload(file)

        if (!result?.uuid) {
            render([status: 500, message: "upload failed,file server error"] as JSON)
            return
        }
        def map = [
                state: "success",
                size : file.size,
                uuid : "${result.uuid}",
                url  : "${imgServerUrl}/image/${result.uuid}"
        ]
        render map as JSON
    }

    @Transactional
    def submit() {
        def data = request.JSON
        log.info("request data: ${data as JSON}")
        log.info("request params: ${params as JSON}")
        log.info("paramsId: ${params.id}")
        def res = [errcode: ErrorCode.ERROR, errmsg: "error"]
        def vinsListiId=data.vinsListId;

        def vinsGroupId = data.vinsListId;
        def sendType = data.sendType;

        if (StringUtils.isBlank(sendType)) {
            log.error("failed to submit template sendType")
            render ReqUtils.errMsg(ErrorCode.VALIDATE_ERROR, "no sendType error") as JSON
            return
        }
        CampaignTemplate template_ = CampaignTemplate.findById(params.id)
        template_.sendType=sendType;
        if(sendType == "onetime" || sendType == "regular"){
            //只校验非flow以外的发送类型
            if (vinsGroupId == null || vinsGroupId=="" || vinsGroupId == 0 || vinsGroupId == "0") {
                log.error("failed to submit template vinsListId")
                render ReqUtils.errMsg(ErrorCode.VALIDATE_ERROR, "no vinsListId error") as JSON
                return
            }
            try {
                if (template_ != null) {
                    template_.vinsListId = data.vinsListId as long;
                    template_.vinsListName = data.vinsListName;
                    if (new DateTime(template_.visibleTo).beforeNow) {
                        render ReqUtils.errMsg(ErrorCode.LENGTH_ERROR, "visibleTo invalid") as JSON
                        return
                    }
                    //上传图片
                    def imageInfo_ = execAddImage(template_);
                    //submit
                    def resp_= execSubmit(imageInfo_,template_);
                    if (resp_) {
                        //取数
                        execCreateExtractTask(resp_,template_);
                        res = [errcode: ErrorCode.SUCCESS, errmsg: "success", data: resp_]
                    }
                }
            } catch (Exception ex) {
                log.error("failed to parse the  submitTemplateId ${params.id} ${ex}", ex)
                render ReqUtils.errMsg(ErrorCode.VALIDATE_ERROR, "no deleteTemplateId error")
                return
            }
        }else if(sendType == "flow"){
            //上传图片
            def imageInfo_ = execAddImage(template_);
            //submit
            def resp_= execSubmit(imageInfo_,template_);
            if (resp_) {
                def output = JsonOutput.toJson(resp_)
                template_.status = "ACTIVE"
                template_.campaignMeta = output
                template_.parsedCampaignMeta = new JsonSlurper().parseText(output) as Map
                template_.xccCampaignId = template_.parsedCampaignMeta.id
                template_.save(flush: true)
                res = [errcode: ErrorCode.SUCCESS, errmsg: "success", data: resp_]
            }
        }else {
            res = [errcode: ErrorCode.VALIDATE_ERROR, errmsg: "error", data: "sendType Non composite specification"]
        }
        render res as JSON
    }

    def execAddImage(template){
        def imageResp = campaignService.addImage(template)
        log.info("tmpId: ${template.id}, title: ${template.title},type: ${template.type}, add image resp: ${imageResp}")
        def imageInfo
        if (imageResp) {
            imageInfo = [:]
            imageInfo.id = imageResp.id
            imageInfo.name = imageResp.name
            imageInfo.modificationDate = imageResp.modificationDate
            imageInfo.status = imageResp.status
        }
        return imageInfo
    }
    def execSubmit(imageInfo,template){
        def payload = [
                startDate      : template.visibleFrom.getTime(),
                endDate        : template.visibleTo.getTime(),
                shortText      : template.shortText,
                imageInfo      : imageInfo,
                commandButtons : [],
                defaultLanguage: "zh_CN",
                languages      : [zh_CN: [title: template.title, text: template.text]]
        ]
        if (template.isCall) {
            payload.commandButtons = [[command: template.callValue, type: "CALL"]]
        }

        def resp = campaignService.submit(payload,template)
        log.info("tmpId: ${template.id}, title: ${template.title},type: ${template.type}, create campaign resp: ${resp as JSON}")
        return resp;
    }

    def execCreateExtractTask(resp,template){
        def output = JsonOutput.toJson(resp)
        log.info("submit output: ${output}")
        template.status = "ACTIVE"
        template.campaignMeta = output
        template.parsedCampaignMeta = new JsonSlurper().parseText(output) as Map
        template.xccCampaignId = template.parsedCampaignMeta.id
        log.info("tmpId: ${template.id}, title: ${template.title}, xccCampaignId: ${template.xccCampaignId} ")
        def taskId = vehicleService.createExtractTask(template,"submit")
        log.info("tmpId: ${template.id}, title: ${template.title}, taskId: ${taskId}")
        if (taskId) {
            template.taskId = taskId
            redisService.withRedis { Jedis jedis ->
                log.info("jedis taskId: ${taskId}")
                //def taskFetchingKey = this.taskFetchingKey(taskId);
                def taskFetchingKey = "xccpush:task:fetching:" + taskId;
                log.info("taskFetchingKey: ${taskFetchingKey}")
                def result = jedis.setex(taskFetchingKey, 7200, (template as JSON).toString())
                log.info("setex(${result}) taskId: ${taskFetchingKey}: $template")
            }
        }
        template.save(flush: true)
    }
   
    def flowSend() {
        def data = request.JSON
        log.info("flowSend data: ${data as JSON}")
        def customerId = data.customerId;
        def tenantId = data.tenantId;
        def campaignTemplateId = data.campaignTemplateId;
        if(StringUtils.isBlank(data.vin)){
            render ReqUtils.errMsg(ErrorCode.LENGTH_ERROR, "vin is empty!") as JSON
            return
        }
        def vin = data.vin as String;
        def flowId = data.flowId;
        if(vin.trim().length() != 17){
            log.info("flow send vin lenth is error，vin={}",vin)
            render ReqUtils.errMsg(ErrorCode.LENGTH_ERROR, "vin lenth is error!") as JSON
            return
        }
        boolean dupFlag=false
        redisService.withRedis { Jedis jedis ->
            def vinCheckKey = "xccpush:check:${tenantId}:${campaignTemplateId}:${vin}".toString()

            def printVin =  "*****"+ vin.substring(vin.length()-6)
            def printKey = "xccpush:check:${tenantId}:${campaignTemplateId}:${printVin}".toString()

            if(jedis.exists(vinCheckKey)){
                dupFlag=true
                log.info("flow send duplicate vin,${printKey}")
            }else {
                def result = jedis.setnx(vinCheckKey,"vin_${vin}")
                if (result){
                    jedis.expire(vinCheckKey, validTime)
                }else {
                    dupFlag=true
                }
                log.info("flow send setnx (${result}) vinCheckKey: ${printKey}, validTime: ${validTime}")
            }

        }
        if(dupFlag){
            log.info("flow send duplicate vin break")
            render ReqUtils.errMsg(ErrorCode.VALIDATE_ERROR, "flow send duplicate vin break!") as JSON
            return
        }
        CampaignTemplate template = CampaignTemplate.findById(campaignTemplateId as Integer)
        def vins=[vin.trim()];
        def ids=[customerId];
        //visibleTo过期放弃发送
        if (new DateTime(template.visibleTo).beforeNow) {
            log.info("flow send visibleTo beforeNow : ${template as JSON}")
            render ReqUtils.errMsg(ErrorCode.VALIDATE_ERROR, "flow send visibleTo beforeNow!") as JSON
            return
        }

        def resp =campaignService.addVINs(template.xccCampaignId,vins,ids,flowId)
        log.info(" flowSend tmpId: ${template.xccCampaignId}, title: ${template.title}, vinsList: ${template.vinsListName}, add vins resp:${resp}")


        redisService.withRedis { Jedis jedis ->
            def templateSendCountKey = "xccpush:template:sendkey:" + campaignTemplateId;

            def result = jedis.incrBy(templateSendCountKey,1);

            log.info("flowSend templateSendCountKey: ${templateSendCountKey}, result:${result}")

        }
        render ReqUtils.errMsg(ErrorCode.SUCCESS, "success") as JSON
    }
    @Transactional
    def withdraw() {
        log.info("paramsId: ${params.id}")
        try {
            CampaignTemplate template = CampaignTemplate.findById(params.id as Integer)
            if (template == null) {
                render ReqUtils.errMsg(ErrorCode.NOT_FIND_ERROR, "template not find error!") as JSON
                return
            }
            campaignService.withdraw(template.xccCampaignId)
            template.status = "DELETED"
            template.save(flush: true)
        } catch (Exception ex) {
            log.error("withdraw error ${params.id}, ${ex}")
            render ReqUtils.errMsg(ErrorCode.VALIDATE_ERROR, "no deleteTemplateId error")
            return
        }
        render ReqUtils.errMsg(ErrorCode.SUCCESS, "success") as JSON
    }

    @Transactional
    def delete() {
        log.info("paramsId: ${params.id}")
        int templateId
        try {
            templateId = StringUtils.trim(params.id) as int
            campaignService.deleteTemplate(templateId)
        } catch (Exception ex) {
            log.error("failed to parse the  deleteTemplateId ${params.id}", ex)
            render ReqUtils.errMsg(ErrorCode.VALIDATE_ERROR, "no deleteTemplateId error")
            return
        }
        render ReqUtils.errMsg(ErrorCode.SUCCESS, "success") as JSON
    }

    @Transactional
    def changeGroup() {
        def data = request.JSON
        def templateIds = data.templateIds
        def groupId = data.groupId
        def tenantId = currentTenant.get()
        def res = campaignService.changeGroup(tenantId, templateIds, groupId)
        def result = [errcode: ErrorCode.SUCCESS, errmsg: "success", data: res]
        render result as JSON
    }

    def taskFetchingKey(taskId) {
        "xccpush:task:fetching:${taskId}".toString()
    }
}
