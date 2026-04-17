import com.convertlab.errors.CommonErrors
import common.CheckUtils
import common.DbStatus
import common.ReqUtils
import grails.converters.JSON
import grails.gorm.transactions.Transactional
import grails.rest.RestfulController
import groovy.util.logging.Slf4j
import iframe.ListMapping
import iframe.SyncCustomerTask
import org.hibernate.SQLQuery
import org.springframework.beans.factory.annotation.Value
import org.springframework.beans.factory.annotation.Value

@Slf4j
class ListObjController extends RestfulController {
    @Value('${uow.tenantId}')
    Integer tenantId

    def cdpListMappingService

    def cdpApiService

    def listGroupService

    def nativeSqlService

    ListObjController() {
        super(ListObjController)
    }

    def groupSave() {
        def params = request.JSON
        params.idType = "CID"
        params.segmentName = params.name
        log.info("groupSave data: ${params}")
        render listGroupService.groupSave(params)
    }

    def listById() {
        log.info("customerlist paramsId: ${params.id}")
        def groupId = params.id
        def res = cdpListMappingService.findByListId(groupId)
        log.info("customerfindByListId res: ${res as JSON}")
        if (res && res.id) {
            res.segmentId = ""
            def vid = res.id
            def info = ListMapping.findByTypeAndListIdAndTenantId(1, vid, tenantId)
            def customerTask = SyncCustomerTask.findByListIdAndTenantId(vid, tenantId)
            if (info) {
                res.id = res.id.toString()
                res.segmentId = info.segmentId
                res.segmentStatus = info.segmentStatus.toLowerCase()
                res.groupStatus = info.groupStatus
                if (customerTask) {
                    res.segmentCount = customerTask.segmentCount
                    res.uowCount = customerTask.uowCount
                } else {
                    res.segmentCount = 0
                    res.uowCount = 0
                }
            }
        }
        render res as JSON
    }

    def queryByFolder() {
        def data = request.JSON
        log.info("customerlist data: ${data}")
        def parSql = "&_search=true&isSystem=false"
        def parMap = [:]
        def page = ReqUtils.getReqParam(data, "page")
        if (page) {
            parMap.page = page
            parSql += "&page=" + page
        }
        def rows = ReqUtils.getReqParam(data, "rows")
        if (rows) {
            parMap.rows = rows
            parSql += "&rows=" + rows
        }
        def sidx = ReqUtils.getReqParam(data, "sidx")
        if (sidx) {
            parMap.sidx = sidx
            parSql += "&sidx=" + sidx
        }
        def sord = ReqUtils.getReqParam(data, "sord")
        if (sord) {
            parMap.sord = sord
            parSql += "&sord=" + sord
        }
        def q = ReqUtils.getReqParam(data, "q")
        if (q) {
            parMap.q = q
            parSql += "&q=" + q
        }
        log.info("customerlist parSql: ${parSql}")
        def res = cdpListMappingService.queryByFolder(parSql, data)
        if (res && res.rows) {
            res.rows.each {
                it.segmentId = ""
                def cid = it.id
                if (cid) {
                    def info = ListMapping.findByTypeAndListIdAndTenantId(1, cid, tenantId)
                    def customerTask = SyncCustomerTask.findByListIdAndTenantId(cid, tenantId)
                    if (info) {
                        it.segmentId = info.segmentId
                        it.segmentStatus = info.segmentStatus.toLowerCase()
                        it.groupStatus = info.groupStatus
                        if (customerTask) {
                            it.segmentCount = customerTask.segmentCount
                            it.uowCount = customerTask.uowCount
                        } else {
                            it.segmentCount = 0
                            it.uowCount = 0
                        }
                    }

                }
            }
        }
        render res as JSON
    }

    def list() {
        def data = request.JSON
        log.info("customerlist data: ${data}")

        if ("UOW" == data.listType && "ESTIMATE" == data.groupStatus) {
            return render(["page": 1, rows: [], records: 0, total: 0] as JSON)
        }

        def parSql = "&_search=true&isSystem=false"
        def rows = data.rows ? data.rows as int : 15
        def page = data.page ? data.page as int : 1

        def q = data.q
        if (q) {
            parSql += "&q=" + q
        }

        if ("UOW" == data.listType) {
            parSql += "&rows=" + rows + "&page" + page

            if (data.sidx && data.sord) {
                parSql += "&sidx=${data.sidx}&sord=${data.sord}"
            }
            def mappingSql = "select list_id from cdp_list_mapping where tenant_id = ${tenantId} and type = 1"
            def mappingList = nativeSqlService.list(mappingSql, [:])
            def payload = [op: "NOT_IN", ids: mappingList]
            def res = cdpListMappingService.listByPayload(parSql, payload)
            return render(res as JSON)
        }

        if ("CDP" == data.listType || ["ESTIMATE", "RUNNING"].contains(data.groupStatus) || "calculateTime" == data.sidx) {
            def createSql = "select mapping.list_id listId, mapping.segment_id segmentId, lower(mapping.segment_status) segmentStatus, mapping.group_status groupStatus, mapping.calculate_time calculateTime, task.segment_count segmentCount, task.uow_count uowCount, task.start_time_of_consumption startTimeOfConsumption from cdp_list_mapping mapping left join sync_customer_task task on mapping.segment_id = task.segment_id where mapping.tenant_id = ${tenantId} and mapping.type = 1"

            if (["ESTIMATE", "RUNNING"].contains(data.groupStatus)) {
                if ("RUNNING" == data.groupStatus) {
                    createSql += " and mapping.group_status = 'RUNNING'"
                } else {
                    createSql += " and mapping.group_status = 'ESTIMATE'"
                }
            }
            def createResp = nativeSqlService.list(createSql, [:])
            def mappingSql = createSql + " order by task.start_time_of_consumption ${data.sord ? data.sord : "desc"}"
            parSql += "&rows=" + rows
            if ("calculateTime" != data.sidx && data.sidx && data.sord) {
                parSql += "&sidx=${data.sidx}&sord=${data.sord}"
            }
            def offset = rows * (page - 1)
            mappingSql += " limit $offset, $rows"

            def queryResp = nativeSqlService.list(mappingSql, [:])
            log.info("nativeResp: ${queryResp}")

            def listIds = []
            def mappingList = []
            queryResp.stream().each {
                listIds.add(it[0])
                def mappingMap = [listId: it[0], segmentId: it[1], segmentStatus: it[2], groupStatus: it[3], calculateTime: it[4], segmentCount: it[5], uowCount: it[6], startTimeOfConsumption: it[7]]
                mappingList.add(mappingMap)
            }

            def payload = [op: "IN", ids: listIds]
            def res = cdpListMappingService.listByPayload(parSql, payload)
            def array = []
            if (listIds && res && res.rows) {
                mappingList.each { it ->
                    res.rows.each { x ->
                        if (x.id == it.listId) {
                            x.segmentId = it.segmentId
                            x.segmentStatus = it.segmentStatus
                            x.groupStatus = it.groupStatus
                            x.calculateTime = it.calculateTime
                            x.segmentCount = it.segmentCount
                            x.uowCount = it.uowCount
                            x.startTimeOfConsumption = it.startTimeOfConsumption
                            array.add(x)
                        }
                    }
                }
            }
            def returnVal = [:]
            returnVal.page = page
            returnVal.rows = array
            returnVal.records = createResp.size()
            returnVal.total = (returnVal.records + rows - 1) / rows as int
            return render(returnVal as JSON)
        }

        if (page) {
            parSql += "&page=" + page
        }
        if (rows) {
            parSql += "&rows=" + rows
        }
        def sidx = data.sidx
        if (sidx) {
            parSql += "&sidx=" + sidx
        }
        def sord = data.sord
        if (sord) {
            parSql += "&sord=" + sord
        }
        def res = cdpListMappingService.list(parSql)
        if (res && res.rows) {
            res.rows.each {
                it.segmentId = ""
                def cid = it.id
                if (cid) {
                    def info = ListMapping.findByTypeAndListIdAndTenantId(1, cid, tenantId)
                    def customerTask = SyncCustomerTask.findByListIdAndTenantId(cid, tenantId)
                    if (info) {
                        it.segmentId = info.segmentId
                        it.segmentStatus = info.segmentStatus.toLowerCase()
                        it.groupStatus = info.groupStatus
                        it.calculateTime = info.calculateTime
                        if (customerTask) {
                            it.segmentCount = customerTask.segmentCount
                            it.uowCount = customerTask.uowCount
                            it.startTimeOfConsumption = customerTask.startTimeOfConsumption
                        } else {
                            it.segmentCount = 0
                            it.uowCount = 0
                            it.startTimeOfConsumption = null
                        }
                    }
                }
            }
        }
        render res as JSON
    }

    def deleteList() {
        def data = request.JSON
        log.info("[deleteSegment] data: ${data}")
        def lackParams = CheckUtils.checkRequiredParams(["segmentId"], data)
        if (lackParams) {
            return render(CommonErrors.MISSING_FIELD.errorObject("missing params ${lackParams}") as JSON)
        }
        cdpListMappingService.deleteBySegmentId(data.segmentId)
        def map = [segmentId: data.segmentId]
        def segment = cdpApiService.deleteSegment(map)
        log.info("[deleteSegment] map: ${map}, res: ${segment as JSON}")
        render segment as JSON
    }

    @Transactional
    def updateSegmentExecuteStatus() {
        def data = request.JSON
        log.info("[updateSegmentExecuteStatus] data: ${data}")
        def lackParams = CheckUtils.checkRequiredParams(["segmentId", "executeStatus"], data)
        if (lackParams) {
            return render(CommonErrors.MISSING_FIELD.errorObject("missing params ${lackParams}") as JSON)
        }
        def map = [lang: "en-us", segmentId: data.segmentId, executeStatus: data.executeStatus]
        def segment = cdpApiService.updateSegmentExecuteStatus(map)
        log.info("[updateSegmentExecuteStatus] map: ${map}, res: ${segment as JSON}")
        if (segment.code == "0") {
            def segmentId = ListMapping.findBySegmentIdAndTenantId(data.segmentId, tenantId)
            segmentId.setGroupStatus(segmentId.groupStatus == DbStatus.ESTIMATE.toString() ? DbStatus.RUNNING.toString() : DbStatus.ESTIMATE.toString())
            if (data.executeStatus == "1") {
                segmentId.setSegmentStatus(DbStatus.PROCESSING.toString())
            }
            segmentId.save(flush: true)
        }
        def resMap = [errcode: segment.code, errmsg: segment.msg, data: []]
        render resMap as JSON
    }

    @Transactional
    def updateMapping() {
        def data = request.JSON
        log.info("[updateMapping] data: ${data}")
        def info = ListMapping.findByListIdAndTenantId(params.id, tenantId)
        if (info) {
            info.setCalculateTime(new Date())
            info.save(flush: true)
        }
        def resp = cdpListMappingService.updataList(params.id, data)
        render resp as JSON
    }
}
