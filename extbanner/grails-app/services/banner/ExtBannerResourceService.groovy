package banner

import com.fasterxml.jackson.databind.ObjectMapper
import common.SSLClient
import common.Sha256Util
import grails.converters.JSON
import grails.gorm.transactions.Transactional
import groovy.json.JsonSlurper
import org.apache.http.client.methods.HttpPost
import org.apache.http.entity.ContentType
import org.apache.http.entity.mime.MultipartEntityBuilder
import org.apache.http.entity.mime.content.StringBody
import org.apache.http.util.EntityUtils
import org.springframework.beans.factory.annotation.Value
import org.springframework.web.multipart.MultipartFile

import java.nio.charset.StandardCharsets
import java.text.SimpleDateFormat

@Transactional
class ExtBannerResourceService {

    @Value('${bmwService.serverUrl}')
    def bmwUrl

    @Value('${bmwService.tranSource}')
    def tranSource

    @Value('${bmwService.salt}')
    def salt

    def extBannerModelService

    def nativeSqlService

    def objectMapper = new ObjectMapper()

    /**
     * 新建资源位详情
     * @param it
     * @return
     */
    def save(it) {
        ExtbannerResource resource = new ExtbannerResource()
        resource.tenantId = it.tenantId
        resource.bannerKey = it.bannerKey
        resource.bannerFileTitle = it.bannerFileTitle
        resource.fileType = it.fileType as Integer
        resource.fileUrl = it.fileUrl
        resource.tags = it.tags
        resource.lists = it.lists

        resource.link = it.link
        resource.linkType = it.linkType

        resource.status = it.status
        resource.publishType = it.publishType
        resource.campaignUuid = it.campaignUuid
        resource.materialId = it.materialId
        resource.touchType = it.touchType

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss")
        if(it.startTime&&it.startTime!=null) {
            resource.startTime = sdf.parse(it.startTime)
        }
        if(it.endTime&&it.endTime!=null) {
            resource.endTime = sdf.parse(it.endTime)
        }

        resource.index = it.index
        resource.extra = it.extra
        resource.customProperty = it.customProperty
        resource.creatorId = it.creatorId
        resource.creatorName = it.creatorName
        resource.save(flush:true)
        extBannerModelService.updateFileCount(resource.bannerKey)
        //extBannerModelService.updateFileCount(resource.bannerKey, 1)
        return resource
    }

    /**
     * 删除资源位详情 by bannerKey
     * param bannerKey
     * @return
     */
    def deleteByBannerKey(bannerKey) {
        try {
            def hql = "delete from extbanner_resource where banner_key='${bannerKey}'"
            def sql = nativeSqlService.createSqlQuery(hql)
            sql.executeUpdate()
        }catch(Exception e){

            /*def list = ExtbannerResource.findAllByBannerKey(bannerKey as String)
            list.each{it ->
                it.delete(flush:true)
            }*/

            log.error(e)
        }
    }

    /**
     * 删除资源位详情
     * @param id
     * @return
     */
    def delete(id) {
        def resource = ExtbannerResource.findById(id as Long)
        if(resource) {
            resource.delete(flush: true)
            extBannerModelService.updateFileCount(resource.bannerKey)
            //extBannerModelService.updateFileCount(resource.bannerKey, -1)
        }
        def res = [code:'success',id:id ]
        return res
    }

    /**
     * 更新资源位详情
     * @param id
     * @param it
     * @return
     */
    def update(id, it) {
        def resource = ExtbannerResource.findById(id as Long)
        resource.bannerFileTitle = it.bannerFileTitle
        resource.fileType = it.fileType  as Integer
        resource.fileUrl = it.fileUrl
        resource.tags = it.tags
        resource.lists = it.lists
        
        resource.link = it.link
        resource.linkType = it.linkType

        resource.status = it.status
        resource.publishType = it.publishType

        resource.campaignUuid = it.campaignUuid
        resource.materialId = it.materialId

        resource.touchType = it.touchType
        
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss")
        if(it.startTime&&it.startTime!=null) {
            resource.startTime = sdf.parse(it.startTime)
        }
        if(it.endTime&&it.endTime!=null) {
            resource.endTime = sdf.parse(it.endTime)
        }
        resource.index = it.index
        resource.extra = it.extra
        resource.customProperty = it.customProperty
        resource.save(flush:true)
        extBannerModelService.updateFileCount(resource.bannerKey)
        return resource
    }

    /**
     * 查询单个资源位详情
     * @param id
     * @return
     */
    def get(id) {
        def resource = ExtbannerResource.findById(id as Long)
        return resource
    }

    /**
     * 查询资源位详情列表
     * @param o
     * @param integer1
     * @param integer2
     * @return
     */
    def list(params,bannerKey, page, row) {
        //在线状态
        def publishType = params.publishType
        //群组可见状态
        def lists = params.lists

        def publishTypeSegmentSql = ""


        def orderBySegmentSql=" order by last_updated desc "
        if("1" == publishType){ //尚未开始 ->定时在线时间上还未开始
            publishTypeSegmentSql=" and publish_type = :pt1 and start_time > :startTime "
        }else if("2" == publishType){ //目前在线 -> 一直在线、定时在线但在有效期内
            publishTypeSegmentSql=" and (publish_type = :pt2 or (publish_type = :pt1 and start_time <= :startTime and end_time > :endTime )) "
        }else if("3" == publishType){ //已经离线  ->一直离线、定时在线但已经过期
            publishTypeSegmentSql=" and (publish_type = :pt2 or (publish_type = :pt1 and end_time < :endTime )) "
        }

        def listsSegmentSql = ""
        if(lists && "total" != lists){
            listsSegmentSql=" and lists like :q "
        }

        def offset = (page -1) * row
        def sql = """
            select 
                id,tenant_id,version,banner_key,banner_file_title,file_type,file_url,tags,lists,link,material_id,campaign_uuid,touch_type,link_type,status,publish_type,start_time,end_time,sort_position,extra,creator_id,creator_name,date_created,last_updated,custom_property  
            from 
                extbanner_resource 
            where banner_key = :bannerKey
            ${publishTypeSegmentSql}
            ${listsSegmentSql}
			${orderBySegmentSql}
            limit $offset, $row
        """

        log.info("extbanner_resource querysql: ${sql}")
        def query = nativeSqlService.createSqlQuery(sql, ExtbannerResource.class)
        query.setParameter("bannerKey", bannerKey)
        if(lists && "total" != lists){
            def likeParam= "%:\"${lists}\"%".toString()
            log.info("extbanner_resource likeParam ${likeParam}")
            query.setParameter("q",likeParam)
        }
        Date nowDate = new Date()
        if("1" == publishType){ //尚未开始
            query.setParameter("pt1", "schedule")
            query.setParameter("startTime", nowDate)
        }else if("2" == publishType){ //目前在线
            query.setParameter("pt1", "schedule")
            query.setParameter("pt2", "on")
            query.setParameter("startTime", nowDate)
            query.setParameter("endTime", nowDate)
        }else if("3" == publishType){ //已经离线
            query.setParameter("pt1", "schedule")
            query.setParameter("pt2", "off")
            query.setParameter("endTime", nowDate)
        }
        def data = query.list()
        def res = [rows: data]
        int count = ExtbannerResource.countByBannerKey(bannerKey as String)
        res['records'] = count
        res["filterStatus"]=params.publishType;
        return res
    }

    /**
     * 获取上传接口路径
     * @param tenantId
     * @return
     */
    def getUploadPath(tenantId){
        String uploadPath = "/image/upload"
        def row = ExtbannerUploadPath.findByTenantId(tenantId as Integer)
        if(row){
            if(null!=row.getUploadPath()&&!"".equals(row.getUploadPath())){
                uploadPath = "/dynamic/extbanner/upload/banner/image/upload"
            }
        }
        return uploadPath
    }

    /**
     * 上传文件
     * @param tenantId
     * @param file
     * @return
     */
    def upload(uploadPath, MultipartFile file, fileName, fileType, fileSize) {
        def client = SSLClient.createSSLClientDefault()//HttpClients.createDefault()
        def result
        try{
            log.info("=== begin to upload file")
            def httpPost = new HttpPost("${bmwUrl}${uploadPath}")
            //def httpPost = new HttpPost("${bmwUrl}${uploadPath}?fileType="+fileType)
            def builder = MultipartEntityBuilder.create()
            builder.setCharset(StandardCharsets.UTF_8)
            builder.addBinaryBody("file", file.inputStream, ContentType.MULTIPART_FORM_DATA, fileName as String)

            def contentType= ContentType.create(ContentType.TEXT_PLAIN.getMimeType(), StandardCharsets.UTF_8)
            builder.addPart("fileType", new StringBody(fileType as String, contentType))

            def entity = builder.build()
            httpPost.setEntity(entity)

            def appId = java.util.UUID.randomUUID().toString()
            long timestamp = System.currentTimeMillis()
            httpPost.setHeader("timestamp", timestamp as String)
            httpPost.setHeader("tranSource", tranSource as String)
            httpPost.setHeader("appId", appId)
            def sign = Sha256Util.getSHA256(salt+appId+timestamp)
            httpPost.setHeader("sign", sign)
            def response = client.execute(httpPost)
            def res = EntityUtils.toString(response.getEntity(), "UTF-8");
            res = JSON.parse(res)
            def state
            def url
            if(res.isSuccess){
                state = "success"
                url = res.data.url
            } else {
                state ="failed"
                url = ""
            }
            result = [
                    "state": state,
                    "size": fileSize,
                    "uuid": appId,
                    "url": url
            ]
            log.info("Upload result $result")
            if (result){
                return result
            }else{
                return null
            }

        } catch (IOException e) {
            log.error(e.message,e)
        } catch (Exception e) {
            log.error(e.message,e)
        } finally {
            try {
                client.close()
            } catch (IOException e) {
                log.error(e.message,e)
            }
        }
        return result
    }

    /**
     * 检查customProperty是否被使用
     * @return
     */
    def checkCustomPropertyUsage(ids, tenantId) {
        List<ExtbannerResource> resourceList = ExtbannerResource.findAllByTenantId(tenantId as Integer)
        List<String> usedIds = new ArrayList<>()
        resourceList.each { r ->
            if(r.customProperty) {
                Map propertyMap = objectMapper.readValue(r.customProperty as String, Map.class)
                for(String key: propertyMap.keySet()){
                    if(!usedIds.contains(key)){
                        usedIds.add(key)
                    }
                }
            }
        }
        Map<String, Boolean> reMap = new HashMap<>()
        List<String> delIds = Arrays.asList(ids.split(","))
        delIds.each { id ->
            if(usedIds.contains(id)){
                reMap.put(id, true)
            }else{
                reMap.put(id, false)
            }
        }
        return reMap
    }
}
