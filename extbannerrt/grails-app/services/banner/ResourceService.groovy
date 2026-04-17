package banner

import com.fasterxml.jackson.databind.ObjectMapper
import grails.converters.JSON
import grails.gorm.transactions.ReadOnly
import org.hibernate.SQLQuery

import java.text.SimpleDateFormat

class ResourceService {

    def currentTenant
    def nativeSqlService
    def objectMapper = new ObjectMapper()

    private static final String findAvailableResourcesByBannerKey =
            "select file_url, file_type, banner_file_title, sort_position, link, extra, tags, lists, custom_property, start_time, end_time, last_updated, id, publish_type, campaign_uuid, material_id from extbanner_resource where tenant_id = :tenantId and banner_key = :bannerKey and publish_type = 'on'" +
                    " union all " +
                    "select file_url, file_type, banner_file_title, sort_position, link, extra, tags, lists, custom_property, start_time, end_time, last_updated, id, publish_type, campaign_uuid, material_id from extbanner_resource where tenant_id = :tenantId and banner_key = :bannerKey and publish_type = 'schedule' and start_time <= :startTime and end_time > :endTime"

    @ReadOnly
    def findAvailableResourcesForBanner(bannerKey) {
        def tenantId = currentTenant.get() as Integer
        Date nowDate = new Date()
        log.info("sql ${bannerKey}: ${nowDate}")
        SQLQuery query = nativeSqlService.createSqlQuery(findAvailableResourcesByBannerKey)
        query.setParameter("tenantId", tenantId)
        query.setParameter("bannerKey", bannerKey)
        query.setParameter("startTime", nowDate)
        query.setParameter("endTime", nowDate)
        def datas = query.list().collect {
            [
                    fileUrl        : it[0],
                    fileType       : it[1],
                    bannerFileTitle: it[2],
                    index          : it[3] as int,
                    link           : it[4],
                    extra          : it[5] ? objectMapper.readValue(it[5] as String, Map.class) : [:],
                    tagIds         : it[6] ? objectMapper.readValue(it[6] as String, List.class) : [],
                    listIds        : it[7],
                    customProperty : it[8]? objectMapper.readValue(it[8] as String, Map.class) : [:],
                    campaignUuid : it[14],
                    materialId : it[15]


                    //tagIds         : it[6] ? objectMapper.readValue(it[6] as String, List.class).tagId.collect { tagId -> tagId as Long } : [],
                    //listIds        : it[7] ? objectMapper.readValue(it[7] as String, List.class).listId.collect { listId -> listId as Long } : []
            ]
        }.sort { rs1, rs2 ->
            return rs1.index - rs2.index
        }
        return datas
    }

    @ReadOnly
    def findAvailableResourcesForStartup(bannerKey) {
        def tenantId = currentTenant.get() as Integer
        Date nowDate = new Date()
        log.info("sql ${bannerKey}: ${nowDate}")
        SQLQuery query = nativeSqlService.createSqlQuery(findAvailableResourcesByBannerKey)
        query.setParameter("tenantId", tenantId)
        query.setParameter("bannerKey", bannerKey)
        query.setParameter("startTime", nowDate)
        query.setParameter("endTime", nowDate)
        def datas = query.list().collect {
            log.info("it: ${it}");
            def startTime=formateUTCtime(it[9] as String);
            def endTime=formateUTCtime(it[10] as String);
            def updateTime=formateUTCtime(it[11] as String);
            [
                    fileUrl        : it[0],
                    fileType       : it[1],
                    bannerFileTitle: it[2],
                    index          : it[3] as int,
                    link           : it[4],
                    tagIds         : it[6] ? objectMapper.readValue(it[6] as String, List.class) : [],
                    listIds        : it[7],
                    customProperty : it[8] ? objectMapper.readValue(it[8] as String, Map.class) : [:],
                    extra          : ["startTime": startTime, "endTime": endTime, "updateTime": updateTime],
                    bannerKey      : it[12],
                    publishType    : it[13],
                    campaignUuid : it[14],
                    materialId : it[15]
                    //tagIds         : it[6] ? objectMapper.readValue(it[6] as String, List.class).tagId.collect { tagId -> tagId as Long } : [],
                    //listIds        : it[7] ? objectMapper.readValue(it[7] as String, List.class).listId.collect { listId -> listId as Long } : []
            ]
        }.sort { rs1, rs2 ->
            return rs1.index - rs2.index
        }
        return datas
    }

    def formateUTCtime(str){
        if(!str){
            return "";
        }
        return Date.parse("yyyy-MM-dd HH:mm:ss",str).format("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'");
    }

}