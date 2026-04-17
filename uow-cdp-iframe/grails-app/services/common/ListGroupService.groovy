package common

import com.convertlab.errors.CommonErrors
import grails.converters.JSON
import grails.gorm.transactions.Transactional
import iframe.ListMapping
import org.springframework.beans.factory.annotation.Value
import redis.clients.jedis.Jedis

class ListGroupService {

    @Value('${uow.tenantId}')
    Integer tenantId

    def cdpListMappingService

    def goodsGeneralService

    def redisService

    def groupSave(params) {
        def task_fetching_key = "iframe:groupSave:${params.segmentId}"
        try {
            def fetching = false
            while (true) {
                redisService.withRedis { Jedis jedis ->
                    fetching = jedis.setnx(task_fetching_key, '1') == 0
                    if (!fetching) {
                        jedis.expire(task_fetching_key, 60)
                    }
                }
                if (fetching) {
                    log.warn("[ListGroupService] task fetching, skip! key: ${task_fetching_key}")
                    Thread.sleep(1000)
                } else {
                    break
                }
            }
            return saveNx(params)
        } catch (Exception e) {
            log.error("[groupSave] failed", e)
        } finally {
            redisService.withRedis { Jedis jedis ->
                jedis.del(task_fetching_key)
            }
        }
    }

    def saveNx(params) {
        def listMapping = ListMapping.findBySegmentIdAndTenantId(params.segmentId, tenantId)
        if (listMapping) {
            return ReqUtils.errMsg(ErrorCode.SUCCESS, "success") as JSON
        }
        return save(params)
    }

    @Transactional
    def save(params) {
        log.info("list save: ${params as JSON}")
        if (params.idType == "CID") {
            def lackParams = CheckUtils.checkRequiredParams(["segmentName", "segmentId"], params)
            if (lackParams) {
                return (CommonErrors.MISSING_FIELD.errorObject("missing params ${lackParams}") as JSON)
            }
            def payload = [name: params.segmentName, description: params.description ? params.description : ""]
            def res = cdpListMappingService.save(payload)
            log.info("groupSave res: ${res}")
            if (!(res.id)) {
                return ReqUtils.errMsg(ErrorCode.VALIDATE_ERROR, res.error.message) as JSON
            }
            def mapping = new ListMapping(listId: res.id, segmentId: params.segmentId, tenantId: tenantId, type: 1, segmentStatus: DbStatus.PROCESSING.toString(), groupStatus: DbStatus.ESTIMATE.toString(), calculateTime: new Date())
            mapping.save(flush: true)
            log.info("groupSave mapping: ${mapping}")
            return ReqUtils.errMsg(ErrorCode.SUCCESS, "success") as JSON
        } else if (params.idType == "VIN") {
            def lackParams = CheckUtils.checkRequiredParams(["segmentName", "segmentId"], params)
            if (lackParams) {
                return (CommonErrors.MISSING_FIELD.errorObject("missing params ${lackParams}") as JSON)
            }
            def payload = [
                    "name"       : params.segmentName,
                    "isStatic"   : true,
                    "description": params.description ? params.description : "",
                    "filter"     : [
                            "filters": [
                                    "version"        : 2,
                                    "logicalOperator": "and",
                                    "subFilters"     : []
                            ],
                            "props"  : []
                    ]
            ]
            def res = goodsGeneralService.save(payload)
            log.info("goodsSave res: ${res}")
            if (res && res.error) {
                def code = res.error.code
                if (String.valueOf(code).equals("414011")) {
                    return ReqUtils.errMsg(ErrorCode.VALIDATE_ERROR, "name already exist") as JSON

                }
            }
            if (!(res.id)) {
                return ReqUtils.errMsg(ErrorCode.MISSING_FIELD, "error") as JSON
            }
            def mapping = new ListMapping(listId: res.id, segmentId: params.segmentId, tenantId: tenantId, type: 2, segmentStatus: DbStatus.PROCESSING.toString(), groupStatus: DbStatus.ESTIMATE.toString())
            mapping.save(flush: true)
            return ReqUtils.errMsg(ErrorCode.SUCCESS, "success") as JSON
        }
    }
}
