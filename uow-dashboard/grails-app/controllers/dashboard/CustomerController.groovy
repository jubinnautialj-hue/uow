package dashboard

import common.ErrorCode
import grails.converters.JSON

/**
 * Created by tengfei on 2020/5/27.
 */
class CustomerController {
    def currentTenant

    def dashboardQueryService

    def user() {
        def types = [BusinessType.overall.toString(), BusinessType.wechat.toString(), BusinessType.mybmw.toString(), BusinessType.sms_mms.toString()]
        def stats = DashboardQuery.findAllByTenantIdAndTypeInListAndIsValid(currentTenant.get(), types, true)
        log.info("$types query param: ${stats}")

        def data = [:]

        if (stats) {
            stats.each { query ->
                def statsResp = dashboardQueryService.query(query)
                log.info("$types stats query $query.type resp: ${statsResp as JSON}")
                data.put(query.type, statsResp?.data.customer_customer_sum ? statsResp.data.customer_customer_sum.get(0) : 0)
            }
            def resp = [errcode: ErrorCode.SUCCESS, errmsg: "success", data: data]
            log.info("$types resp $resp")
            render resp as JSON
        } else {
            def resp = [errcode: ErrorCode.NOT_FIND_ERROR, errmsg: "user DashboardQuery not find!"]
            render resp as JSON
        }
    }

    def customer() {
        def types = [BusinessType.overall.toString(), BusinessType.wechat.toString(), BusinessType.mybmw.toString(), BusinessType.sms_mms.toString(),
                     BusinessType.customer_all.toString(), BusinessType.customer_wechat.toString(), BusinessType.customer_mybmw.toString(), BusinessType.customer_sms.toString()]

        log.info("currentTenant: ${currentTenant.get()}")
        def stats = DashboardQuery.findAllByTenantIdAndTypeInListAndIsValid(currentTenant.get(), types, true)
        log.info("$types query param: ${stats}")

        def data = [:]

        if (stats) {
            stats.each { query ->
                def statsResp = dashboardQueryService.query(query)
                log.info("$types stats query $query.type resp: ${statsResp as JSON}")
                data.put(query.type, statsResp?.data?.get(0).customer_customer_sum ? statsResp?.data?.get(0).customer_customer_sum : 0)
            }
            log.info("dataMap: $data")

            def overall_num = data[BusinessType.customer_all.toString()]
            def overall_addressable_pt = "100%"
            def overall_channel_pt = "NA"

            def wechat_num = data[BusinessType.customer_wechat.toString()]
            def wechat_addressable_pt = Integer.valueOf(overall_num) == 0 ? "0%" : String.format("%.2f", (Integer.valueOf(wechat_num) / Integer.valueOf(overall_num)) * 100) + "%"
            def wechat_channel_pt = Integer.valueOf(data[BusinessType.wechat.toString()]) == 0 ? "0%" : String.format("%.2f", (Integer.valueOf(wechat_num) / Integer.valueOf(data[BusinessType.wechat.toString()])) * 100) + "%"


            def mybmw_num = data[BusinessType.customer_mybmw.toString()]
            def mybmw_addressable_pt = Integer.valueOf(overall_num) == 0 ? "0%" : String.format("%.2f", (Integer.valueOf(mybmw_num) / Integer.valueOf(overall_num)) * 100) + "%"
            def mybmw_channel_pt = Integer.valueOf(data[BusinessType.mybmw.toString()]) == 0 ? "0%" : String.format("%.2f", (Integer.valueOf(mybmw_num) / Integer.valueOf(data[BusinessType.mybmw.toString()])) * 100) + "%"

            def sms_mms_num = data[BusinessType.customer_sms.toString()]
            def sms_mms_addressable_pt = Integer.valueOf(overall_num) == 0 ? "0%" : String.format("%.2f", (Integer.valueOf(sms_mms_num) / Integer.valueOf(overall_num)) * 100) + "%"
            def sms_mms_channel_pt = Integer.valueOf(data[BusinessType.sms_mms.toString()]) == 0 ? "0%" : String.format("%.2f", (Integer.valueOf(sms_mms_num) / Integer.valueOf(data[BusinessType.sms_mms.toString()])) * 100) + "%"

            def datas = [overall: ["overall_num": overall_num, "overall_addressable_pt": overall_addressable_pt, "overall_channel_pt": overall_channel_pt],
                         wechat : ["wechat_num": wechat_num, "wechat_addressable_pt": wechat_addressable_pt, "wechat_channel_pt": wechat_channel_pt],
                         mybmw  : ["mybmw_num": mybmw_num, "mybmw_addressable_pt": mybmw_addressable_pt, "mybmw_channel_pt": mybmw_channel_pt],
                         sms_mms: ["sms_mms_num": sms_mms_num, "sms_mms_addressable_pt": sms_mms_addressable_pt, "sms_mms_channel_pt": sms_mms_channel_pt]]

            def resp = [errcode: ErrorCode.SUCCESS, errmsg: "success", data: datas]
            log.info("customerAll resp $resp")
            render resp as JSON
        } else {
            def resp = [errcode: ErrorCode.NOT_FIND_ERROR, errmsg: "customer DashboardQuery not find!"]
            render resp as JSON
        }

    }

    def customerAll() {
        def overall_num = "8448000"
        def overall_addressable_pt = "100%"
        def overall_channel_pt = "NA"

        def wechat_num = "99000"
        def wechat_addressable_pt = "12.5%"
        def wechat_channel_pt = "17.5%"

        def mybmw_num = "76040"
        def mybmw_addressable_pt = "12.5%"
        def mybmw_channel_pt = "17.5%"

        def sms_mms_num = "3228074"
        def sms_mms_addressable_pt = "80%"
        def sms_mms_channel_pt = "70%"

        def data = [overall: ["overall_num": overall_num, "overall_addressable_pt": overall_addressable_pt, "overall_channel_pt": overall_channel_pt],
                    wechat : ["wechat_num": wechat_num, "wechat_addressable_pt": wechat_addressable_pt, "wechat_channel_pt": wechat_channel_pt],
                    mybmw  : ["mybmw_num": mybmw_num, "mybmw_addressable_pt": mybmw_addressable_pt, "mybmw_channel_pt": mybmw_channel_pt],
                    sms_mms: ["sms_mms_num": sms_mms_num, "sms_mms_addressable_pt": sms_mms_addressable_pt, "sms_mms_channel_pt": sms_mms_channel_pt]]
        def resp = [errcode: ErrorCode.SUCCESS, errmsg: "success", data: data]
        log.info("customerAll resp $resp")

        render resp as JSON
    }

    def prospect() {
        def types = [BusinessType.overall.toString(), BusinessType.wechat.toString(), BusinessType.mybmw.toString(), BusinessType.sms_mms.toString(),
                     BusinessType.pros_all.toString(), BusinessType.pros_wechat.toString(), BusinessType.pros_mybmw.toString(), BusinessType.pros_sms.toString()]

        log.info("currentTenant: ${currentTenant.get()}")
        def stats = DashboardQuery.findAllByTenantIdAndTypeInListAndIsValid(currentTenant.get(), types, true)
        log.info("$types query param: ${stats}")

        def data = [:]
        if (stats) {
            stats.each { query ->
                def statsResp = dashboardQueryService.query(query)
                log.info("$types prospect query $query.type resp: ${statsResp as JSON}")
                if (query.type == "overall" || query.type == "wechat" || query.type == "mybmw" || query.type == "sms_mms") {
                    data.put(query.type, statsResp?.data?.get(0).customer_customer_sum ? statsResp?.data?.get(0).customer_customer_sum : 0)
                } else if (query.type == "pros_all" || query.type == "pros_wechat" || query.type == "pros_mybmw" || query.type == "pros_sms") {
                    data.put(query.type, statsResp ? statsResp.data?.get(0).customer_customer_sum : 0)
                }
            }
            log.info("prospectDataMap: $data")

            def overall_num = data[BusinessType.pros_all.toString()]
            def overall_addressable_pt = "100%"
            def overall_channel_pt = "NA"

            def wechat_num = data[BusinessType.pros_wechat.toString()]
            def wechat_addressable_pt = Integer.valueOf(overall_num) == 0 ? "0%" : String.format("%.2f", (Integer.valueOf(wechat_num) / Integer.valueOf(overall_num)) * 100) + "%"
            def wechat_channel_pt = Integer.valueOf(data[BusinessType.wechat.toString()]) == 0 ? "0%" : String.format("%.2f", (Integer.valueOf(wechat_num) / Integer.valueOf(data[BusinessType.wechat.toString()])) * 100) + "%"


            def mybmw_num = data[BusinessType.pros_mybmw.toString()]
            def mybmw_addressable_pt = Integer.valueOf(overall_num) == 0 ? "0%" : String.format("%.2f", (Integer.valueOf(mybmw_num) / Integer.valueOf(overall_num)) * 100) + "%"
            def mybmw_channel_pt = Integer.valueOf(data[BusinessType.mybmw.toString()]) == 0 ? "0%" : String.format("%.2f", (Integer.valueOf(mybmw_num) / Integer.valueOf(data[BusinessType.mybmw.toString()])) * 100) + "%"

            def sms_mms_num = data[BusinessType.pros_sms.toString()]
            def sms_mms_addressable_pt = Integer.valueOf(overall_num) == 0 ? "0%" : String.format("%.2f", (Integer.valueOf(sms_mms_num) / Integer.valueOf(overall_num)) * 100) + "%"
            def sms_mms_channel_pt = Integer.valueOf(data[BusinessType.sms_mms.toString()]) == 0 ? "0%" : String.format("%.2f", (Integer.valueOf(sms_mms_num) / Integer.valueOf(data[BusinessType.sms_mms.toString()])) * 100) + "%"

            def datas = [overall: ["overall_num": overall_num, "overall_addressable_pt": overall_addressable_pt, "overall_channel_pt": overall_channel_pt],
                         wechat : ["wechat_num": wechat_num, "wechat_addressable_pt": wechat_addressable_pt, "wechat_channel_pt": wechat_channel_pt],
                         mybmw  : ["mybmw_num": mybmw_num, "mybmw_addressable_pt": mybmw_addressable_pt, "mybmw_channel_pt": mybmw_channel_pt],
                         sms_mms: ["sms_mms_num": sms_mms_num, "sms_mms_addressable_pt": sms_mms_addressable_pt, "sms_mms_channel_pt": sms_mms_channel_pt]]

            def resp = [errcode: ErrorCode.SUCCESS, errmsg: "success", data: datas]
            log.info("customerAll resp $resp")
            render resp as JSON
        } else {
            def resp = [errcode: ErrorCode.NOT_FIND_ERROR, errmsg: "prospect DashboardQuery not find!"]
            render resp as JSON
        }

    }

    def prospectAll() {
        def overall_num = "3448000"
        def overall_addressable_pt = "89%"
        def overall_channel_pt = "NA"

        def wechat_num = "34000"
        def wechat_addressable_pt = "9.5%"
        def wechat_channel_pt = "22.7%"

        def mybmw_num = "34000"
        def mybmw_addressable_pt = "15.5%"
        def mybmw_channel_pt = "8.5%"

        def sms_mms_num = "3448000"
        def sms_mms_addressable_pt = "77%"
        def sms_mms_channel_pt = "68%"

        def data = [overall: ["overall_num": overall_num, "overall_addressable_pt": overall_addressable_pt, "overall_channel_pt": overall_channel_pt],
                    wechat : ["wechat_num": wechat_num, "wechat_addressable_pt": wechat_addressable_pt, "wechat_channel_pt": wechat_channel_pt],
                    mybmw  : ["mybmw_num": mybmw_num, "mybmw_addressable_pt": mybmw_addressable_pt, "mybmw_channel_pt": mybmw_channel_pt],
                    sms_mms: ["sms_mms_num": sms_mms_num, "sms_mms_addressable_pt": sms_mms_addressable_pt, "sms_mms_channel_pt": sms_mms_channel_pt]]

        def resp = [errcode: ErrorCode.SUCCESS, errmsg: "success", data: data]
        log.info("customerAll resp $resp")

        render resp as JSON
    }
}
