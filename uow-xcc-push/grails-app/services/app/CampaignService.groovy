package app

import com.convertlab.cd.http.HttpClient
import common.SSLClient
import common.SmsUtils
import grails.converters.JSON
import groovy.json.JsonSlurper
import org.apache.commons.lang.StringUtils
import org.apache.http.HttpResponse
import org.apache.http.client.methods.HttpGet
import org.apache.http.client.methods.HttpPost
import org.apache.http.entity.ContentType
import org.apache.http.entity.mime.MultipartEntityBuilder
import org.apache.http.impl.client.HttpClientBuilder
import org.hibernate.SQLQuery
import org.springframework.beans.factory.annotation.Value
import org.springframework.http.*
import org.springframework.web.client.RestClientException
import org.springframework.web.client.RestTemplate

/**
 * Created by look on 2021/01/17.
 */
class CampaignService {

    @Value('${xcc.username}')
    String username
    @Value('${xcc.password}')
    String password
    @Value('${rest.serviceInformation}')
    String serviceInformationRestUrl
    @Value('${rest.image}')
    String imageRestUrl
    @Value('${rest.addVins}')
    String addVinsRestUrl
    @Value('${rest.statistics}')
    String statisticsRestUrl

    def nativeService
    def tenantHelper
    def nativeSqlService

    /**
     *
     * @param payload
     * @return
     */
    def submit(payload,temp) {
        def header = this.composeHeader()
        log.info("campaigns header: ${header as JSON}")
        log.info("campaigns request: ${payload as JSON}")
        def submitUrl = serviceInformationRestUrl;
        if(temp && temp.type == "product"){
            submitUrl=submitUrl.replace("serviceinformation","productinformation");
        }else if(temp && temp.type == "contract"){
            submitUrl=submitUrl.replace("serviceinformation","contractinformation");
        }
        log.info("campaigns url: ${submitUrl}")
        return HttpClient.postForObject(submitUrl, payload, header)
    }

    Map composeHeader() {
        def auth = "$username:$password"
        return [Authorization: "Basic " + auth.getBytes("UTF-8").encodeBase64()]
    }

    /**
     * 1、download img template.imgUrl
     * 2、upload to xcc
     * 3、update template.imgMeta
     * @param template
     */
    def addImage(CampaignTemplate template) {
        if (!template.imgUrl) {
            return null
        }
        def downloadImageResp = this.downloadImage(template)

        def uploadImageResp = this.uploadImage(template.imgUrl.split("image/")[1] + ".jpg", downloadImageResp)
        log.info("tmpId: ${template.id}, title: ${template.title}, vin Lists: ${template.vinsListName}, upload image resp:${uploadImageResp}")
        return uploadImageResp
    }

    private def downloadImage(CampaignTemplate template) {
        log.info("tmpId: ${template.id}, title: ${template.title}, get image from url : ${template.imgUrl}")
        def ips
        def result
        try {
            def httpClient = HttpClientBuilder.create().build()
            HttpGet httpGet = new HttpGet(template.imgUrl)
            HttpResponse resp = httpClient.execute(httpGet)
            def entity = resp.entity
            if (resp.statusLine.statusCode == 200) {
                ips = entity.content
                result = ips.bytes
            } else {
                log.warn("tmpId: ${template.id}, title: ${template.title}, get image ${template.imgUrl} failed ${resp.statusLine.statusCode}")
            }
        } catch (Exception e) {
            log.info("tmpId: ${template.id}, title: ${template.title}, get image ${template.imgUrl} error:${e.message}")
        } finally {
            if (ips) {
                ips.close()
            }
        }
        return result
    }

    private def uploadImage(def imageName, byte[] imageBytes) {
        def ips
        def result
        try {
            def httpClient = SSLClient.createSSLClientDefault()
            HttpPost httpPost = new HttpPost(imageRestUrl)
            MultipartEntityBuilder meb = MultipartEntityBuilder.create()
            meb.addBinaryBody("imageFile", imageBytes, ContentType.MULTIPART_FORM_DATA, imageName)
            org.apache.http.HttpEntity httpEntity = meb.build()

            def auth = "$username:$password"
            httpPost.setHeader("Authorization", "Basic " + auth.getBytes("UTF-8").encodeBase64())
            httpPost.setEntity(httpEntity)

            log.info("upload image ${imageName} ${httpPost.getAllHeaders()}")
            log.info("upload image ${imageName} ${imageRestUrl}")

            def resp = httpClient.execute(httpPost)

            if (resp.statusLine.statusCode == 200) {
                ips = resp.entity.content
                result = new JsonSlurper().parse(ips)
            } else {
                log.info("upload image ${imageName} ${imageRestUrl} failed ${resp.statusLine.statusCode}")
            }

        } catch (Exception e) {
            log.error("upload image ${imageName} failed:${e.message}", e)
        } finally {
            if (ips) {
                ips.close()
            }
        }
        return result
    }

    /**
     * add VINs
     * @param xccCampaignId
     * @param vins
     * @return
     */
    def addVINs(xccCampaignId, vins, ids,fr) {
        def header = this.composeHeader()
        if (xccCampaignId) {
            def payload = [
                    campaignId: xccCampaignId,
                    vinsNumber: vins
            ]
            def payloadIds = [
                    campaignId: xccCampaignId,
                    ids       : ids
            ]
            log.info("add vins request: ${payloadIds as JSON} , from:${fr}")
            return HttpClient.postForObject(addVinsRestUrl, payload, header)
        }
    }

    /**
     *
     * @param xccCampaignId
     * @return
     */
    def statistics(xccCampaignId) {
        def header = this.composeHeader()
        if (xccCampaignId) {
            log.info("statistics url:${statisticsRestUrl}, campaignId: ${xccCampaignId}")
            return HttpClient.getForObject(statisticsRestUrl + "/" + xccCampaignId, header)
        }
    }

    /**
     * 删除campaign
     * @param xccCampaignId
     * @return
     */
    def withdraw(xccCampaignId) {
        def header = this.composeHeader()
        if (xccCampaignId) {
            log.info("delete campaignId: ${xccCampaignId}")
            return delete(serviceInformationRestUrl + "/" + xccCampaignId, header)
        }
    }

    private delete(String url, Map<String, String> header) {
        ResponseEntity<String> res = null
        RestTemplate restTemplate = HttpClient.restTemplate

        HttpHeaders headers = new HttpHeaders()
        headers.setContentType(MediaType.APPLICATION_JSON)
        for (String k : header.keySet()) {
            headers.add(k, header.getOrDefault(k, ""));
        }
        HttpEntity<String> entity = new HttpEntity(headers)

        try {
            res = restTemplate.exchange(url, HttpMethod.DELETE, entity, String.class)
        } catch (RestClientException e) {
            log.error("delete request: ${entity}", e)
        }
        if (res?.hasBody()) {
            return new JsonSlurper().parseText(res.getBody())
        } else {
            return ""
        }
    }

    /**
     * 查询资列表
     * @param keyWord
     * @param tenantId
     * @param groupId
     * @param page
     * @param row
     * @return
     */
    def list(param, tenantId, groupId, page, row) {

//        def whereCondition = ''
//        def whereParams = [tenantId: tenantId]

        def keyWord=param.keyWord;
        def sendType=param.sendType;
        def status=param.status;

        def andGroup = ""

        if (groupId != -1) {
//            andGroup = " and group_id = ${groupId}"
            andGroup = " and group_id = :groupId "
        }
        def andKeyWord = "  AND (title like :q1 or text like :q2) "
        def andSendType = StringUtils.isNotBlank(sendType)?" and send_type = :sendType ":"";
        def andStatus = StringUtils.isNotBlank(status)?" and status = :status ":""
        def offset = (page - 1) * row
        def keys = ["id", "xcc_campaign_id", "tenantId", "uuid", "vinsListId", "vinsListName", "imgUrl", "type", "title", "text", "isCall", "callValue", "shortText", "visibleFrom", "visibleTo", "status", "imgMeta", "campaignMeta", "downloads", "opens", "actionsTaken", "deletions", "vinsTotal", "dateCreated", "lastUpdated", "creatorId", "creator", "name", "send_type"]
        def selectKeys = keys.collect { SmsUtils.camel2Underline(it) }
        def sql = "SELECT " + String.join(", ", selectKeys) + " FROM xcc_campaign_template " +
                " WHERE tenant_id = :tenantId  ${andKeyWord}  ${andGroup} ${andSendType} ${andStatus} ORDER BY id DESC limit $offset, $row ;"

        log.info("currentTenantId: ${tenantId} keyWord: ${keyWord} groupId: ${groupId} andKeyWord: ${andKeyWord}")
        SQLQuery nativeQuery = nativeService.createSqlQuery(sql)
        nativeQuery.setParameter('tenantId', tenantId)
        if (groupId != -1) {
            nativeQuery.setParameter('groupId', groupId)
        }
        if (StringUtils.isNotBlank(sendType)) {
            nativeQuery.setParameter('sendType', sendType)
        }
        if (StringUtils.isNotBlank(status)) {
            nativeQuery.setParameter('status', status)
        }
        // if (StringUtils.isNotBlank(keyWord)) {
            nativeQuery.setParameter('q1', "%${keyWord}%".toString())
            nativeQuery.setParameter('q2', "%${keyWord}%".toString())
        // }
        //nativeQuery.setParameter("status", AppNotificationTemplate.STATUS_INITIAL)
        // nativeQuery.setParameter("q", "%${keyWord}%".toString())
        def resultLists = nativeQuery.list()
        log.info("resultLists: ${resultLists}")

        def templates = resultLists.collect { items ->
            (0..<keys.size()).collectEntries { idx -> [keys[idx], items[idx]] }
        }
        templates.each {it ->
            if(!it.vinsTotal){
                it.vinsTotal="0"
            }
        }
        log.info("templates: ${templates}")

        def res = [rows: templates]
        def countSql = nativeService.createSqlQuery("select count(*) from xcc_campaign_template " +
                "where tenant_id = :tenantId  ${andKeyWord} ${andGroup} ${andSendType} ${andStatus} ")
        countSql.setParameter('tenantId', tenantId)
        if (groupId != -1) {
            countSql.setParameter('groupId', groupId)
        }
        if (StringUtils.isNotBlank(sendType)) {
            countSql.setParameter('sendType', sendType)
        }
        if (StringUtils.isNotBlank(status)) {
            countSql.setParameter('status', status)
        }
        // if (StringUtils.isNotBlank(keyWord)) {
            countSql.setParameter('q1', "%${keyWord}%".toString())
            countSql.setParameter('q2', "%${keyWord}%".toString())
        // }
        //countSql.setParameter("status", AppNotificationTemplate.STATUS_INITIAL)
        //countSql.setParameter("q", "%${keyWord}%".toString())

        int count = countSql.list()?.getAt(0) ?: 0
        res['records'] = count
        return res
    }

    /**
     *
     * @param tenantId
     * @param templateIds
     * @param groupId
     * @return
     */
    def changeGroup(tenantId, templateIds, groupId) {
        templateIds.each { tId ->
            tenantHelper.doWithTenantId(tenantId as Integer) {
                CampaignTemplate template = CampaignTemplate.findById(tId as Long)
                if (template) {
                    template.groupId = groupId as Long
                    template.save(flush: true)
                }
            }
        }
        def res = [groupId: groupId]

        return res
    }

    def deleteTemplate(templateId) {
        def sql = "delete from xcc_campaign_template where id = :templateId"
        int rows = nativeSqlService.executeUpdate(sql, [templateId: templateId])
        log.info("${rows} channels deleted")
    }
}
