package bmw

import common.HttpClient
import grails.converters.JSON
import groovy.json.JsonSlurper
import org.springframework.beans.factory.annotation.Value

class SmsReplyJob {

    @Value('${ums.replyUrl}')
    String replyUrl
    @Value('${ums.replyConfirmUrl}')
    String replyConfirmUrl
    @Value('${ums.spCode}')
    String spCode
    @Value('${ums.loginName}')
    String loginName
    @Value('${ums.password}')
    String password
    static triggers = {
//        cron name: "SmsReplyJob", cronExpression: "0 0/1 * * * ?"
    }

    /**
     * 上行回复内容查询接口和上行回复内容确认接口
     * 如果想下次不拿到这次查询出的结果，需要调用上行回复内容确认接口。
     * @return
     */
    def execute() {
        def map = [SpCode:"${spCode}",LoginName:"${loginName}",Password:"${password}"]
        def res = HttpClient.post(replyUrl,map)
        log.info("reply res:${res}")
        def result = HttpClient.stringToMap(res)
        if(result.replys){
            def parser = new JsonSlurper()
            def replyList = parser.parseText(result.replys)

            // TODO 现在没确定要做啥，先保留
        }
        map.put("id",result.id)
        res = HttpClient.post(replyConfirmUrl,map)
        log.info("reply confirm res:${res}")
    }
}
