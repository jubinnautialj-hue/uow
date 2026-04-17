package dashboard
/**
 * Created by cc on 2020/5/28.
 */
class UserStatsService {
    def genericQueryRestService

    def overall() {
        try {
            def payload = '{"udo":{"objId":"customer","tableName":"customer","columnName":"customer_id"},"measures":[{"name":"customer","label":"人数总和","category":"customer","operator":"sum"}],"contrastiveConditions":[],"name":"所有人","filters":{"logicalOperator":"and","subFilters":[],"version":2},"widget_type":{"widget_type":"num","analytics_type":"customer"},"dimensions":[]}'
            def resp = genericQueryRestService.post("/ads/query/2", payload)
            log.info("overall resp: ${resp}")

            return resp ? resp.data?.customer_customer_sum?.get(0) : 0
        } catch (Exception e) {
            log.info("overall failed", e)
        }
        return null
    }

    def wechat() {
        try {
            def payload = '{"udo":{"objId":"customer","tableName":"customer","columnName":"customer_id"},"measures":[{"name":"customer","label":"人数总和","category":"customer","operator":"sum"}],"contrastiveConditions":[],"name":"所有人","filters":{"logicalOperator":"and","subFilters":[{"logicalOperator":"and","conditions":[{"parameter":{"operator":"not_empty"},"property":"wechat","description":{"property":"客户身份-微信openid","constraint":{"descStr":"","descArr":[]},"value":"不为空"},"constraint":{},"category":"identity","to_string":"客户身份-微信openid → 不为空"}]},{"logicalOperator":"or","conditions":[{"parameter":{"parameter":{},"value":2,"operator":"equal"},"property":"equal","description":{"property":"关注公众号-当前关注","constraint":{"descStr":"","descArr":[]},"value":"金石商贸"},"constraint":{"subscribe":true},"category":"channel.wechat","to_string":"关注公众号-当前关注 → 金石商贸"}]}],"version":2},"widget_type":{"widget_type":"num","analytics_type":"customer"},"dimensions":[]}'
            def resp = genericQueryRestService.post("/ads/query/2", payload)
            log.info("wechat resp: ${resp}")

            return resp ? resp.data.customer_customer_sum?.get(0) : 0
        } catch (Exception e) {
            log.info("wechat failed", e)
        }
        return null
    }

    def mybmw() {
        try {
            def payload = '{"udo":{"objId":"customer","tableName":"customer","columnName":"customer_id"},"measures":[{"name":"customer","label":"人数总和","category":"customer","operator":"sum"}],"contrastiveConditions":[],"name":"所有人","filters":{"logicalOperator":"and","subFilters":[{"logicalOperator":"and","conditions":[{"parameter":{"dateType":"","dateTo":"","dateFrom":"","value":"","operator":"not_empty"},"property":"attr30","property_type":"Text","description":{"property":"客户属性-usid","constraint":{"descStr":"","descArr":[]},"value":"不为空"},"constraint":{},"category":"customer","cdpColumn":"attr30","to_string":"客户属性-usid → 不为空"}]}],"version":2},"widget_type":{"widget_type":"num","analytics_type":"customer"},"dimensions":[]}'
            def resp = genericQueryRestService.post("/ads/query/2", payload)
            log.info("mybmw resp: ${resp}")

            return resp ? resp.data?.customer_customer_sum?.get(0) : 0
        } catch (Exception e) {
            log.info("mybmw failed", e)
        }
        return null
    }

    def sms_mms() {
        try {
            def payload = '{"udo":{"objId":"customer","tableName":"customer","columnName":"customer_id"},"measures":[{"name":"customer","label":"人数总和","category":"customer","operator":"sum"}],"contrastiveConditions":[],"name":"所有人","filters":{"logicalOperator":"and","subFilters":[{"logicalOperator":"and","conditions":[{"parameter":{"dateType":"","dateTo":"","dateFrom":"","value":"","operator":"not_empty"},"property":"mobile","property_type":"String","description":{"property":"客户属性-手机号码","constraint":{"descStr":"","descArr":[]},"value":"不为空"},"constraint":{},"category":"customer","to_string":"客户属性-手机号码 → 不为空"}]}],"version":2},"widget_type":{"widget_type":"num","analytics_type":"customer"},"dimensions":[]}'
            def resp = genericQueryRestService.post("/ads/query/2", payload)
            log.info("sms_mms resp: ${resp}")

            return resp ? resp.data.customer_customer_sum?.get(0) : 0
        } catch (Exception e) {
            log.info("sms_mms failed", e)
        }
        return null
    }

    def customerAll() {
        try {
            def all_payload = '{"udo":{"objId":"customer","tableName":"customer","columnName":"customer_id"},"measures":[{"name":"customer","label":"人数总和","category":"customer","operator":"sum"}],"contrastiveConditions":[],"name":"所有人","filters":{"logicalOperator":"and","subFilters":[{"logicalOperator":"and","conditions":[{"parameter":{},"property":"c_hand_over","description":{"property":"客户事件-交车","constraint":{"descStr":"[起止时间: 上线至今]","descArr":[{"property":"起止时间","value":"上线至今"}]},"value":""},"constraint":{"dateType":"dynamic","dateTo":"any","dateFrom":"any"},"category":"event.c_events","to_string":"客户事件-交车 → [起止时间: 上线至今]"}]}],"version":2},"widget_type":{"widget_type":"num","analytics_type":"customer"},"dimensions":[]}'
            def all_resp = genericQueryRestService.post("/ads/query/2", all_payload)
            def overall_num = all_resp ? all_resp.data?.get(0)?.customer_customer_sum : 0

            def wechat_payload = '{"udo":{"objId":"customer","tableName":"customer","columnName":"customer_id"},"measures":[{"name":"customer","label":"人数总和","category":"customer","operator":"sum"}],"contrastiveConditions":[],"name":"所有人","filters":{"logicalOperator":"and","subFilters":[{"logicalOperator":"and","conditions":[{"parameter":{"operator":"not_empty"},"property":"wechat","description":{"property":"客户身份-微信openid","constraint":{"descStr":"","descArr":[]},"value":"不为空"},"constraint":{},"category":"identity","to_string":"客户身份-微信openid → 不为空"}]},{"logicalOperator":"or","conditions":[{"parameter":{"parameter":{},"value":2,"operator":"equal"},"property":"equal","description":{"property":"关注公众号-当前关注","constraint":{"descStr":"","descArr":[]},"value":"金石商贸"},"constraint":{"subscribe":true},"category":"channel.wechat","to_string":"关注公众号-当前关注 → 金石商贸"}]},{"logicalOperator":"and","conditions":[{"parameter":{},"property":"c_hand_over","description":{"property":"客户事件-交车","constraint":{"descStr":"[起止时间: 上线至今]","descArr":[{"property":"起止时间","value":"上线至今"}]},"value":""},"constraint":{"dateType":"dynamic","dateTo":"any","dateFrom":"any"},"category":"event.c_events","to_string":"客户事件-交车 → [起止时间: 上线至今]"}]}],"version":2},"widget_type":{"widget_type":"num","analytics_type":"customer"},"dimensions":[]}'
            def wechat_resp = genericQueryRestService.post("/ads/query/2", wechat_payload)
            def wechat_num = wechat_resp ? wechat_resp.data?.get(0)?.customer_customer_sum : 0

            def mybmw_payload = '{"udo":{"objId":"customer","tableName":"customer","columnName":"customer_id"},"measures":[{"name":"customer","label":"人数总和","category":"customer","operator":"sum"}],"contrastiveConditions":[],"name":"所有人","filters":{"logicalOperator":"and","subFilters":[{"logicalOperator":"and","conditions":[{"parameter":{"dateType":"","dateTo":"","dateFrom":"","value":"","operator":"not_empty"},"property":"attr30","property_type":"Text","description":{"property":"客户属性-usid","constraint":{"descStr":"","descArr":[]},"value":"不为空"},"constraint":{},"category":"customer","cdpColumn":"attr30","to_string":"客户属性-usid → 不为空"},{"parameter":{},"property":"c_hand_over","description":{"property":"客户事件-交车","constraint":{"descStr":"[起止时间: 上线至今]","descArr":[{"property":"起止时间","value":"上线至今"}]},"value":""},"constraint":{"dateType":"dynamic","dateTo":"any","dateFrom":"any"},"category":"event.c_events","to_string":"客户事件-交车 → [起止时间: 上线至今]"}]}],"version":2},"widget_type":{"widget_type":"num","analytics_type":"customer"},"dimensions":[]}'
            def mybmw_resp = genericQueryRestService.post("/ads/query/2", mybmw_payload)
            def mybmw_num = mybmw_resp ? mybmw_resp.data?.get(0)?.customer_customer_sum : 0

            def sms_mms_payload = '{"udo":{"objId":"customer","tableName":"customer","columnName":"customer_id"},"measures":[{"name":"customer","label":"人数总和","category":"customer","operator":"sum"}],"contrastiveConditions":[],"name":"所有人","filters":{"logicalOperator":"and","subFilters":[{"logicalOperator":"and","conditions":[{"parameter":{"dateType":"","dateTo":"","dateFrom":"","value":"","operator":"not_empty"},"property":"mobile","property_type":"String","description":{"property":"客户属性-手机号码","constraint":{"descStr":"","descArr":[]},"value":"不为空"},"constraint":{},"category":"customer","to_string":"客户属性-手机号码 → 不为空"},{"parameter":{},"property":"c_hand_over","description":{"property":"客户事件-交车","constraint":{"descStr":"[起止时间: 上线至今]","descArr":[{"property":"起止时间","value":"上线至今"}]},"value":""},"constraint":{"dateType":"dynamic","dateTo":"any","dateFrom":"any"},"category":"event.c_events","to_string":"客户事件-交车 → [起止时间: 上线至今]"}]}],"version":2},"widget_type":{"widget_type":"num","analytics_type":"customer"},"dimensions":[]}'
            def sms_mms_resp = genericQueryRestService.post("/ads/query/2", sms_mms_payload)
            def sms_mms_num = sms_mms_resp ? sms_mms_resp.data?.get(0)?.customer_customer_sum : 0
            def data = [overall_num: overall_num, wechat_num: wechat_num, mybmw_num: mybmw_num, sms_mms_num: sms_mms_num]
            return data
        } catch (Exception e) {
            log.info("customerAll failed", e)
        }
        return null
    }

    def prospectAll() {
        try {
            //取的近1000天
            def all_payload = '[{"dimensions":[],"measures":[{"name":"customer","label":"人数总和","category":"customer","operator":"sum"}],"widget_type":{"selections":[],"widget_type":"num","analytics_type":"segmentation"},"date_interval":{"fromDate":{"type":"dynamic","value":"1000-day"},"toDate":{"type":"dynamic","value":"0-day"}},"need_relative":false,"date_interval_relative":{"fromDate":{"type":"static","value":"Invalid date"},"toDate":{"type":"static","value":"Invalid date"}},"offlineCompute":false,"udo":{"objId":"customer","tableName":"customer","columnName":"customer_id"},"name":"all","filters":{"logicalOperator":"and","subFilters":[{"conditions":[{"parameter":{},"property":"customer.event","name":"关注公众号","description":{"property":"任意事件","constraint":{"descStr":"","descArr":[]},"value":""},"constraint":{},"category":"customer.event","to_string":"任意事件"}],"logicalOperator":"and"},{"logicalOperator":"and","conditions":[{"parameter":{},"property":"c_hand_over","description":{"property":"客户事件-交车","constraint":{"descStr":"[起止时间: 上线至今] [发生次数: 一次也没有]","descArr":[{"property":"起止时间","value":"上线至今"},{"property":"发生次数","value":"一次也没有"}]},"value":""},"constraint":{"dateType":"dynamic","dateTo":"any","dateFrom":"any","operator":"none"},"category":"event.c_events","to_string":"客户事件-交车 → [起止时间: 上线至今] [发生次数: 一次也没有]"}]}],"version":2},"contrastiveConditions":[]}]'
            def all_resp = genericQueryRestService.post("/ads/query_segment/2", all_payload)
            def pros_overall = all_resp ? all_resp.data?.all?.get(0)?.customer_customer_sum : 0
            //取的近1000天
            def wechat_payload = '[{"dimensions":[],"measures":[{"name":"customer","label":"人数总和","category":"customer","operator":"sum"}],"widget_type":{"selections":[],"widget_type":"num","analytics_type":"segmentation"},"date_interval":{"fromDate":{"type":"dynamic","value":"1000-day"},"toDate":{"type":"dynamic","value":"0-day"}},"need_relative":false,"date_interval_relative":{"fromDate":{"type":"static","value":"Invalid date"},"toDate":{"type":"static","value":"Invalid date"}},"offlineCompute":false,"udo":{"objId":"customer","tableName":"customer","columnName":"customer_id"},"name":"wechat","filters":{"logicalOperator":"and","subFilters":[{"conditions":[{"parameter":{},"property":"customer.event","name":"关注公众号","description":{"property":"任意事件","constraint":{"descStr":"","descArr":[]},"value":""},"constraint":{},"category":"customer.event","to_string":"任意事件"}],"logicalOperator":"and"},{"logicalOperator":"and","conditions":[{"parameter":{},"property":"c_hand_over","description":{"property":"客户事件-交车","constraint":{"descStr":"[起止时间: 上线至今] [发生次数: 一次也没有]","descArr":[{"property":"起止时间","value":"上线至今"},{"property":"发生次数","value":"一次也没有"}]},"value":""},"constraint":{"dateType":"dynamic","dateTo":"any","dateFrom":"any","operator":"none"},"category":"event.c_events","to_string":"客户事件-交车 → [起止时间: 上线至今] [发生次数: 一次也没有]"},{"parameter":{"parameter":{},"value":2,"operator":"equal"},"property":"equal","description":{"property":"关注公众号-当前关注","constraint":{"descStr":"","descArr":[]},"value":"金石商贸"},"constraint":{"subscribe":true},"category":"channel.wechat","to_string":"关注公众号-当前关注 → 金石商贸"},{"parameter":{"operator":"not_empty"},"property":"wechat","description":{"property":"客户身份-微信openid","constraint":{"descStr":"","descArr":[]},"value":"不为空"},"constraint":{},"category":"identity","to_string":"客户身份-微信openid → 不为空"}]}],"version":2},"contrastiveConditions":[]}]'
            def wechat_resp = genericQueryRestService.post("/ads/query_segment/2", wechat_payload)
            def pros_wechat = wechat_resp ? wechat_resp.data?.wechat?.get(0)?.customer_customer_sum : 0
            //取的近1000天
            def mybmw_payload = '[{"dimensions":[],"measures":[{"name":"customer","label":"人数总和","category":"customer","operator":"sum"}],"widget_type":{"selections":[],"widget_type":"num","analytics_type":"segmentation"},"date_interval":{"fromDate":{"type":"dynamic","value":"1000-day"},"toDate":{"type":"dynamic","value":"0-day"}},"need_relative":false,"date_interval_relative":{"fromDate":{"type":"static","value":"Invalid date"},"toDate":{"type":"static","value":"Invalid date"}},"offlineCompute":false,"udo":{"objId":"customer","tableName":"customer","columnName":"customer_id"},"name":"mybmw","filters":{"logicalOperator":"and","subFilters":[{"conditions":[{"parameter":{},"property":"customer.event","name":"关注公众号","description":{"property":"任意事件","constraint":{"descStr":"","descArr":[]},"value":""},"constraint":{},"category":"customer.event","to_string":"任意事件"}],"logicalOperator":"and"},{"logicalOperator":"and","conditions":[{"parameter":{},"property":"c_hand_over","description":{"property":"客户事件-交车","constraint":{"descStr":"[起止时间: 上线至今] [发生次数: 一次也没有]","descArr":[{"property":"起止时间","value":"上线至今"},{"property":"发生次数","value":"一次也没有"}]},"value":""},"constraint":{"dateType":"dynamic","dateTo":"any","dateFrom":"any","operator":"none"},"category":"event.c_events","to_string":"客户事件-交车 → [起止时间: 上线至今] [发生次数: 一次也没有]"},{"parameter":{"dateType":"","dateTo":"","dateFrom":"","value":"","operator":"not_empty"},"property":"attr30","property_type":"Text","description":{"property":"客户属性-usid","constraint":{"descStr":"","descArr":[]},"value":"不为空"},"constraint":{},"category":"customer","cdpColumn":"attr30","to_string":"客户属性-usid → 不为空"}]}],"version":2},"contrastiveConditions":[]}]'
            def mybmw_resp = genericQueryRestService.post("/ads/query_segment/2", mybmw_payload)
            def pros_mybmw = mybmw_resp ? mybmw_resp.data?.mybmw?.get(0)?.customer_customer_sum : 0
            //取的近1000天
            def sms_mms_payload = '[{"dimensions":[],"measures":[{"name":"customer","label":"人数总和","category":"customer","operator":"sum"}],"widget_type":{"selections":[],"widget_type":"num","analytics_type":"segmentation"},"date_interval":{"fromDate":{"type":"dynamic","value":"1000-day"},"toDate":{"type":"dynamic","value":"0-day"}},"need_relative":false,"date_interval_relative":{"fromDate":{"type":"static","value":"Invalid date"},"toDate":{"type":"static","value":"Invalid date"}},"offlineCompute":false,"udo":{"objId":"customer","tableName":"customer","columnName":"customer_id"},"name":"sms","filters":{"logicalOperator":"and","subFilters":[{"conditions":[{"parameter":{},"property":"customer.event","name":"关注公众号","description":{"property":"任意事件","constraint":{"descStr":"","descArr":[]},"value":""},"constraint":{},"category":"customer.event","to_string":"任意事件"}],"logicalOperator":"and"},{"logicalOperator":"and","conditions":[{"parameter":{},"property":"c_hand_over","description":{"property":"客户事件-交车","constraint":{"descStr":"[起止时间: 上线至今] [发生次数: 一次也没有]","descArr":[{"property":"起止时间","value":"上线至今"},{"property":"发生次数","value":"一次也没有"}]},"value":""},"constraint":{"dateType":"dynamic","dateTo":"any","dateFrom":"any","operator":"none"},"category":"event.c_events","to_string":"客户事件-交车 → [起止时间: 上线至今] [发生次数: 一次也没有]"},{"parameter":{"dateType":"","dateTo":"","dateFrom":"","value":"","operator":"not_empty"},"property":"mobile","property_type":"String","description":{"property":"客户属性-手机号码","constraint":{"descStr":"","descArr":[]},"value":"不为空"},"constraint":{},"category":"customer","to_string":"客户属性-手机号码 → 不为空"}]}],"version":2},"contrastiveConditions":[]}]'
            def sms_mms_resp = genericQueryRestService.post("/ads/query_segment/2", sms_mms_payload)
            def pros_sms = sms_mms_resp ? sms_mms_resp.data?.sms?.get(0)?.customer_customer_sum : 0
            def data = [pros_overall: pros_overall, pros_wechat: pros_wechat, pros_mybmw: pros_mybmw, pros_sms: pros_sms]
            return data
        } catch (Exception e) {
            log.info("prospectAll failed", e)
        }
        return null
    }
}
