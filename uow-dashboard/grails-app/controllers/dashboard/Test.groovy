package dashboard

class Test {
    /* public static void main(String[] args) {
       def ddd='[{"dimensions":[],"measures":[{"name":"customer","label":"人数总和","category":"customer","operator":"sum"}],"widget_type":{"selections":[],"widget_type":"num","analytics_type":"segmentation"},"date_interval":{"fromDate":{"type":"dynamic","value":""},"toDate":{"type":"any","value":""}},"need_relative":false,"date_interval_relative":{"fromDate":{"type":"static","value":"Invalid date"},"toDate":{"type":"static","value":"Invalid date"}},"offlineCompute":false,"udo":{"objId":"customer","tableName":"customer","columnName":"customer_id"},"name":"conversions","filters":{"logicalOperator":"and","subFilters":[{"conditions":[{"parameter":{},"property":"customer.event","name":"任意事件","description":{"property":"任意事件","constraint":{"descStr":"","descArr":[]},"value":""},"constraint":{},"category":"customer.event","to_string":"任意事件"}],"logicalOperator":"and"},{"logicalOperator":"or","conditions":[{"parameter":{"useValueAs":"pageId","value":"","operator":"any"},"property":"click_link_in_sms","description":{"property":"客户事件-点击短消息中链接","constraint":{"descStr":"[起止时间: 上线至今]","descArr":[{"property":"起止时间","value":"上线至今"}]},"value":"/--不限--"},"constraint":{"dateType":"dynamic","groupId":"","dateTo":"any","dateFrom":"any","pageId":""},"category":"event.sms","to_string":"客户事件-点击短消息中链接 → /--不限--[起止时间: 上线至今]"},{"parameter":{},"display":{"category":"cp_mms"},"property":"cp_mms_event_mms_clicked","description":{"property":"客户事件-点击彩信链接","constraint":{"descStr":"[起止时间: 上线至今]","descArr":[{"property":"起止时间","value":"上线至今"}]},"value":""},"constraint":{"dateType":"dynamic","dateTo":"any","dateFrom":"any"},"category":"event.cp_mms","to_string":"客户事件-点击彩信链接 → [起止时间: 上线至今]"},{"parameter":{"useValueAs":"targetId","value":"2","operator":"equal"},"property":"wechat_mass_send_comment","description":{"property":"客户事件-评论公众号图文","constraint":{"descStr":"[起止时间: 上线至今]","descArr":[{"property":"起止时间","value":"上线至今"}]},"value":"[来自:宝马客户服务中心]"},"constraint":{"dateType":"dynamic","dateTo":"any","dateFrom":"any"},"category":"event.wechat","to_string":"客户事件-评论公众号图文 → [来自:宝马客户服务中心][起止时间: 上线至今]"}]}],"version":2},"contrastiveConditions":[]}]'
        println(ddd)
        def ss=  new JsonSlurper().parseText(ddd);
        println(ss)
        ss[0].date_interval.fromDate.value="123"
        println(ss)
        def jsonOutput = new JsonOutput()
        def result = jsonOutput.toJson(ss)
        println(result)
    }*/
}
