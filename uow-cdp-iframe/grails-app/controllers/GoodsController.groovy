import common.ReqUtils
import grails.converters.JSON
import grails.rest.RestfulController
import groovy.util.logging.Slf4j
import iframe.ListMapping
import iframe.SyncCustomerTask
import org.springframework.beans.factory.annotation.Value

@Slf4j
class GoodsController extends RestfulController {
    @Value('${uow.tenantId}')
    Integer tenantId

    def goodsGeneralService
    def listGroupService

    GoodsController() {
        super(GoodsController)
    }

    def save() {
        def data = request.JSON
        data.idType = "VIN"
        data.segmentName = data.name
        log.info("goodssave data: ${data}")
        render listGroupService.groupSave(data)
    }

    def listQueryByFolder() {
        def data = request.JSON
        log.info("goodslist data: ${data}")
        def parSql = "&needTotal=true"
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
        def q = ReqUtils.getReqParam(data, "q")
        if (q) {
            parMap.q = q
            parSql += "&q=" + q
        }
        log.info("goodsList parSql: ${parSql}")
        def res = goodsGeneralService.queryByFolder(parSql, data)
        if (res && res.rows) {
            res.rows.each {
                it.segmentId = ""
                def cid = it.id
                if (cid) {
                    def info = ListMapping.findByTypeAndListIdAndTenantId(2, cid, tenantId)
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

    def indexList() {
        def data = request.JSON
        log.info("goodslist data: ${data}")
        def parSql = "&needTotal=true"
        def parMap = [:]
        def page = ReqUtils.getReqParam(params, "page")
        if (page) {
            parMap.page = page
            parSql += "&page=" + page
        }
        def rows = ReqUtils.getReqParam(params, "rows")
        if (rows) {
            parMap.rows = rows
            parSql += "&rows=" + rows
        }
        def q = ReqUtils.getReqParam(params, "q")
        if (q) {
            parMap.q = q
            parSql += "&q=" + q
        }
        def res = goodsGeneralService.list(parSql)
        if (res && res.rows) {
            res.rows.each {
                it.segmentId = ""
                def cid = it.id
                if (cid) {
                    def info = ListMapping.findByTypeAndListIdAndTenantId(2, cid, tenantId)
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

    def getListById() {
        log.info("goodslist paramsId: ${params.id}")
        def goodId = params.id
        def res = goodsGeneralService.listById(goodId)
        if (res && res.id) {
            res.segmentId = ""
            def vid = res.id
            def info = ListMapping.findByTypeAndListIdAndTenantId(2, vid, tenantId)
            def customerTask = SyncCustomerTask.findByListIdAndTenantId(vid, tenantId)
            if (info) {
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

    def index() {
        try {
            def data = request.JSON
            def queryString = request.queryString
            log.info("goodsListIndex queryString:${queryString}, data:${data}")
            def tenantId = request.getHeader("tenantId")
            def res = goodsGeneralService.index(queryString, data, tenantId)
            if (res && res.rows) {
                res.rows.each {
                    if (it.uuid && it.uuid.length() > 10) {
                        it.uuid = goodsGeneralService.hide(it.uuid, 5, 5)
                    }
                }
            }
            render res as JSON
        } catch (Exception e) {
            log.error("goodsListIndex error", e)
            def errorCode = [errcode: 400, errmsg: 'error']
            render errorCode as JSON
        }
    }

    def goodsId() {
        try {
            def info = request.pathInfo
            def queryString = request.queryString
            def tenantId = request.getHeader("tenantId")
            log.info("goodsId queryString:${queryString}, info:${info}")
            def res = goodsGeneralService.goodsId(queryString, info, tenantId)
            if (res && res.uuid && res.uuid.length() > 10) {
                res.uuid = goodsGeneralService.hide(res.uuid, 5, 5)
            }
            render res as JSON
        } catch (Exception e) {
            log.error("goodsId error", e)
            def errorCode = [errcode: 400, errmsg: 'error']
            render errorCode as JSON
        }
    }
}
