package dashboard

import common.ErrorCode
import common.ReqUtils
import grails.converters.JSON
import grails.plugin.json.builder.JsonOutput
import groovy.json.JsonSlurper

/**
 * Created by tengfei on 2020/5/27.
 */
class CampaignController {
    def currentTenant

    def dashboardQueryService
    def genericCmsRestService

    def top10() {
        def param = request.JSON
        // 检查必填字段
        def checkFields = ReqUtils.checkMissingFields(param, ["type"])
        if (checkFields) {
            render checkFields as JSON
            return
        }
        def stats
        if(param.type.toLowerCase() == "all"){
            stats = DashboardQuery.findByTenantIdAndTypeAndIsValid(currentTenant.get(), BusinessType.top10_all.toString(), true)
        }else {
            stats = DashboardQuery.findByTenantIdAndTypeAndIsValid(currentTenant.get(), BusinessType.top10.toString(), true)
        }
        log.info("top10stats $stats")
        def resp
        if (stats) {
            log.info("queryMetaBefore: ${stats.queryMeta}")
            def queryMeta = new JsonSlurper().parseText(stats.queryMeta)

            if(param.type.toLowerCase() != "all"){
                stats.parsedQueryMeta = queryMeta as Map
                queryMeta[0].date_interval.fromDate.value = "0-" + param.type.toLowerCase()
            }

            def jsonOutput = new JsonOutput()
            def result = jsonOutput.toJson(queryMeta)
            log.info("queryMetaAfter: ${result}")
            stats.queryMeta = result
            def statsResp = dashboardQueryService.query(stats)
            def cmsResp = genericCmsRestService.getForObject("/marketingCampaign/list", null)
            def cmsMap = [:]
            if (cmsResp) {
                cmsResp.each {
                    if (it.uuid) {
                        cmsMap.put(it.uuid, it.title)
                    }
                }
            }
            log.info("cmsMap: ${cmsMap}")
            statsResp?.data?.top?.each {
                if (it.c0) {
                    if (cmsMap[it.c0]) {
                        it.title = cmsMap[it.c0]
                    } else {
                        it.title = "未知"
                    }
                } else {
                    it.title = "未知"
                }
            }
            resp = [errcode: ErrorCode.SUCCESS, errmsg: "success", data: statsResp?.data]
        } else {
            resp = [errcode: ErrorCode.NOT_FIND_ERROR, errmsg: "top10 DashboardQuery not find!"]
        }

        log.info("map resp $resp")

        render resp as JSON
    }

    def map() {
        def types = [BusinessType.map_cust.toString(), BusinessType.map_pros.toString()]
        def stats = DashboardQuery.findAllByTenantIdAndTypeInListAndIsValid(currentTenant.get(), types, true)
        log.info("$types query param: ${stats}")
        def data = [:]
        def resp
        if (stats) {
            stats.each { query ->
                def statsResp = dashboardQueryService.query(query)
                log.info("$types stats query $query.type resp: ${statsResp as JSON}")
                data.put(query.type, statsResp?.data)
            }
            data.map_cust.each { cust ->
                data.map_pros.each { pros ->
                    if (pros.c0 == cust.c0) {
                        pros.customer_customer_sum = pros.customer_customer_sum + cust.customer_customer_sum
                    }
                }
            }
            resp = [errcode: ErrorCode.SUCCESS, errmsg: "success", data: [area: data.map_pros]]
        } else {
            resp = [errcode: ErrorCode.NOT_FIND_ERROR, errmsg: "map DashboardQuery not find!"]
        }

        log.info("map resp $resp")

        render resp as JSON
    }

    def rt_cp() {
        def types = [BusinessType.rt_cp_sent.toString(), BusinessType.rt_cp_delivered.toString(), BusinessType.rt_cp_response.toString(), BusinessType.rt_cp_totalCampaign.toString(), BusinessType.rt_cp_ongoingCampaign.toString()]
        def stats = DashboardQuery.findAllByTenantIdAndTypeInListAndIsValid(currentTenant.get(), types, true)
        log.info("$types query param: ${stats}")

        def data = [:]

        if (stats) {
            stats.each { query ->
                def statsResp = dashboardQueryService.query(query)
                log.info("$types stats query $query.type resp: ${statsResp as JSON}")
                if (query.type == BusinessType.rt_cp_totalCampaign.toString() || query.type == BusinessType.rt_cp_ongoingCampaign.toString()) {
                    def campaignsum = 0
                    for (Map m : statsResp ? statsResp.data : null) {
                        campaignsum += m.campaign_statistics_inbound_sum
                    }
                    data.put(query.type, campaignsum)
                } else {
                    data.put(query.type, statsResp ? statsResp.data?.get(0).customer_customer_sum : 0)
                }
            }
            def map = [sent: data.rt_cp_sent, delivered: data.rt_cp_delivered, response: data.rt_cp_response, totalCampaign: data.rt_cp_totalCampaign ? data.rt_cp_totalCampaign : 11920, ongoingCampaign: data.rt_cp_ongoingCampaign ? data.rt_cp_ongoingCampaign : 120293]
            def resp = [errcode: ErrorCode.SUCCESS, errmsg: "success", data: map]
            log.info("map resp $resp")
            render resp as JSON
        } else {
            def resp = [errcode: ErrorCode.NOT_FIND_ERROR, errmsg: "rtcp DashboardQuery not find!"]
            render resp as JSON
        }
    }

    def cp_data_overview() {
        def param = request.JSON
        // 检查必填字段
        def checkFields = ReqUtils.checkMissingFields(param, ["type"])
        if (checkFields) {
            render checkFields as JSON
            return
        }

        def types = [BusinessType.cp_data_overview_total.toString(), BusinessType.cp_data_overview_conversions.toString()]
        log.info("currentTenantId: ${currentTenant.get()}")
        def stats = DashboardQuery.findAllByTenantIdAndTypeInListAndIsValid(currentTenant.get(), types, true)
        log.info("$types query param: ${stats}")

        def data = [:]
        if (stats) {
            stats.each { query ->
                log.info("queryMetaBefore: ${query.queryMeta}")
                def queryMeta = new JsonSlurper().parseText(query.queryMeta)
                query.parsedQueryMeta = queryMeta as Map
                queryMeta.filters.subFilters[0].conditions[0].constraint.dateFrom = "0-" + param.type
                def jsonOutput = new JsonOutput()
                def result = jsonOutput.toJson(queryMeta)
                log.info("queryMetaAfter: ${result}")
                query.queryMeta = result
                def statsResp = dashboardQueryService.query(query)
                log.info("$types stats query $query.type resp: ${statsResp as JSON}")
                data.put(query.type, statsResp ? statsResp.data?.get(0).customer_customer_sum : 0)
            }
            def map = [total: data.cp_data_overview_total, conversions: data.cp_data_overview_conversions]
            def resp = [errcode: ErrorCode.SUCCESS, errmsg: "success", data: map]
            log.info("map resp $resp")
            render resp as JSON
        } else {
            def resp = [errcode: ErrorCode.NOT_FIND_ERROR, errmsg: "overview DashboardQuery not find!"]
            render resp as JSON
        }


    }

    def cp_data_channel() {
        def param = request.JSON
        // 检查必填字段
        def checkFields = ReqUtils.checkMissingFields(param, ["type"])
        if (checkFields) {
            render checkFields as JSON
            return
        }
        def types = [BusinessType.cp_data_channel_sms.toString(), BusinessType.cp_data_channel_mms.toString(), BusinessType.cp_data_channel_wechat.toString(), BusinessType.cp_data_channel_push.toString()]
        log.info("currentTenantId: ${currentTenant.get()}")
        def stats = DashboardQuery.findAllByTenantIdAndTypeInListAndIsValid(currentTenant.get(), types, true)
        log.info("$types query param: ${stats}")

        def data = [:]

        if (stats) {
            stats.each { query ->
                log.info("queryMetaBefore: ${query.queryMeta}")
                def queryMeta = new JsonSlurper().parseText(query.queryMeta)
                query.parsedQueryMeta = queryMeta as Map
                queryMeta.filters.subFilters[0].conditions[0].constraint.dateFrom = "0-" + param.type
                def jsonOutput = new JsonOutput()
                def result = jsonOutput.toJson(queryMeta)
                log.info("queryMetaAfter: ${result}")
                query.queryMeta = result
                def statsResp = dashboardQueryService.query(query)
                log.info("$types stats query $query.type resp: ${statsResp as JSON}")
                data.put(query.type, statsResp ? statsResp.data?.get(0).customer_customer_sum : 0)
            }
            def map = [sms: data.cp_data_channel_sms, mms: data.cp_data_channel_mms, wechat: data.cp_data_channel_wechat, push: data.cp_data_channel_push]
            def resp = [errcode: ErrorCode.SUCCESS, errmsg: "success", data: map]
            log.info("map resp $resp")
            render resp as JSON
        } else {
            def resp = [errcode: ErrorCode.NOT_FIND_ERROR, errmsg: "channel DashboardQuery not find!"]
            render resp as JSON
        }
    }

    def cp_data_by_sector() {

        def param = request.JSON
        // 检查必填字段
        def checkFields = ReqUtils.checkMissingFields(param, ["type"])
        if (checkFields) {
            render checkFields as JSON
            return
        }
        def types = [BusinessType.sector_aftersales.toString(), BusinessType.sector_crm.toString(), BusinessType.sector_mybmw.toString()]
        log.info("currentTenantId: ${currentTenant.get()}")
        def stats = DashboardQuery.findAllByTenantIdAndTypeInListAndIsValid(currentTenant.get(), types, true)
        log.info("$types query param: ${stats}")

        def data = [:]

        if (stats) {
            stats.each { query ->
                log.info("queryMetaBefore: ${query.queryMeta}")
                def queryMeta = new JsonSlurper().parseText(query.queryMeta)
                query.parsedQueryMeta = queryMeta as Map
                queryMeta.filters.subFilters[0].conditions[0].constraint.dateFrom = "0-" + param.type
                def jsonOutput = new JsonOutput()
                def result = jsonOutput.toJson(queryMeta)
                log.info("queryMetaAfter: ${result}")
                query.queryMeta = result
                def statsResp = dashboardQueryService.query(query)
                log.info("$types stats query $query.type resp: ${statsResp as JSON}")
                data.put(query.type, statsResp ? statsResp.data?.get(0).customer_customer_sum : 0)
            }
            def map = [["c0": "Aftersales", "campaign_statistics_allbound_sum": data.sector_aftersales, "events": 295], ["c0": "CRM", "campaign_statistics_allbound_sum": data.sector_crm, "events": 303], ["c0": "MyBMW", "campaign_statistics_allbound_sum": data.sector_mybmw, "events": 198]]
            def resp = [errcode: ErrorCode.SUCCESS, errmsg: "success", data: map]
            log.info("map resp $resp")
            render resp as JSON
        } else {
            def resp = [errcode: ErrorCode.NOT_FIND_ERROR, errmsg: "sector DashboardQuery not find!"]
            render resp as JSON
        }

    }

    def funnel() {
        def param = request.JSON

        def types = [BusinessType.funnel_total.toString(), BusinessType.funnel_success.toString(), BusinessType.funnel_interaction.toString()]
        def stats = DashboardQuery.findAllByTenantIdAndTypeInListAndIsValid(currentTenant.get(), types, true)
        log.info("$types query param: ${stats}")
        def data = [:]
        if (stats) {
            stats.each { query ->
                def statsResp = dashboardQueryService.query(query)
                log.info("$types stats query $query.type resp: ${statsResp as JSON}")
                data.put(query.type, statsResp ? statsResp.data?.get(query.type).get(0).customer_customer_sum : 0)
            }
            def map = [total: data.funnel_total, success: data.funnel_success, interaction: data.funnel_interaction]
            def resp = [errcode: ErrorCode.SUCCESS, errmsg: "success", data: map]
            log.info("funnel resp $resp")
            render resp as JSON
        } else {
            def resp = [errcode: ErrorCode.NOT_FIND_ERROR, errmsg: "funnel DashboardQuery not find!"]
            render resp as JSON
        }
    }
}
