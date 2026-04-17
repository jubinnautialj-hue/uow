package mms

import app.Token
import com.convertlab.cd.http.HttpClient
import grails.converters.JSON
import org.springframework.beans.factory.annotation.Value
import redis.clients.jedis.Jedis

class MassReceiptJob {
    @Value('${ums86.url}')
    String url
    /*@Value('${marketing.marketing_spCode}')
    String marketing_spCode
    @Value('${marketing.marketing_loginName}')
    String marketing_loginName
    @Value('${marketing.marketing_password}')
    String marketing_password

    @Value('${notification.notification_spCode}')
    String notification_spCode
    @Value('${notification.notification_loginName}')
    String notification_loginName
    @Value('${notification.notification_password}')
    String notification_password
*/
    @Value('${kafka.receiptReport.topic}')
    String receiptReportTopic
    def tenantHelper
    def kafkaProducerService
    def redisService

    def mmsAccountService
    static triggers = {
        simple name:"MassReceiptJob", startDelay : 5000, repeatInterval : 60000
        //cron name:"MassReceiptJob", cronExpression: "0 0/1 * * * ?"
    }
    def execute() {
        log.info("MassReceiptJob job start1!")
        List<MmsAccount> notificationAccounts = MmsAccount.findAllByType("notification")
        List<MmsAccount> marketingAccounts = MmsAccount.findAllByType("marketing")


        tenantHelper.doWithoutTenant {
            log.info("receiptMmsGo")
            def reportUrl = url + "/api/mms/report"
            log.info("reportUrl:"+reportUrl)
            //log.info("MmsReceiptService addEvent reportUrl:${reportUrl}, request:${request as JSON},req:${req  as JSON}")

            marketingAccounts?.each {
                def mmsAccount = mmsAccountService.getFromCache(it.getTenantId(), it.getType(),it.getSignature())
                if (!mmsAccount) {
                    log.warn("MassReceiptJob no marketingAccounts found with sign: ${it.getSignature()},type: ${it.getType()},tenantId: ${it.getTenantId()}")
                    return
                }
                def pwd = mmsAccount.password;
                marketingReceipt(reportUrl,it.getSpCode(),it.getLoginName(),pwd);
            }
            notificationAccounts?.each {
                def mmsAccount = mmsAccountService.getFromCache(it.getTenantId(), it.getType(),it.getSignature())
                if (!mmsAccount) {
                    log.warn("MassReceiptJob no notificationAccounts found with sign: ${it.getSignature()},type: ${it.getType()},tenantId: ${it.getTenantId()}")
                    return
                }
                def pwd = mmsAccount.password;
                notificationReceipt(reportUrl,it.getSpCode(),it.getLoginName(),pwd);
            }


        }
        log.info("MassReceiptJob job end!")
    }

    def marketingReceipt(reportUrl,marketingSpCode,marketingLoginName,marketingPassword){
        //彩信回执接口
        def request = [
                spCode:marketingSpCode,
                loginName:marketingLoginName,
                password:marketingPassword,
        ]
        log.info("requestParm:"+request)
        def resonse
        try {
            resonse = HttpClient.postForObject(reportUrl, request)
            log.info("receiptGetResonse: ${resonse as JSON} ")
            def datas = resonse.data;
            if (resonse.code==0 && datas.size>0){
                //避免两台服务器重复发送
                def keyData = datas[0];
                def key = keyData.serialNumber+keyData.userNumber+keyData.result
                def flag = "mms:getResonse:receiptSend:${key}"
                log.info("MassFlag:${flag}")
                def notBlocked = false
                redisService.withRedis { Jedis jedis ->
                    log.info("resonseRedisStart")
                    def time = System.currentTimeMillis().toString()
                    notBlocked = jedis.set(flag, time, "nx", "ex", 100)
                }
                log.info("getResonseNotBlocked:${notBlocked}")
                if (notBlocked) {
                    log.info("getResonseRunKafka")
                    //添加发送事件
                    kafkaProducerService.send(receiptReportTopic, UUID.randomUUID().toString(), resonse)
                }
            }

        } catch (Exception e) {
            log.error("marketing 彩信回执异常！",e)
            return
        }
    }

    def notificationReceipt(reportUrl,notificationSpCode,notificationLoginName,notificationPassword){
        def req = [
                spCode:notificationSpCode,
                loginName:notificationLoginName,
                password:notificationPassword,
        ]
        log.info("reqParm:"+req)
        def res
        try {
            res = HttpClient.postForObject(reportUrl, req);
            log.info("receiptGetResult ${res as JSON} ")
            def data = res.data;
            if (res.code==0 && data.size>0){
                //避免两台服务器重复发送
                def keyData = data[0];
                def key = keyData.serialNumber+keyData.userNumber+keyData.result
                def flag = "mms:getRes:receiptSend:${key}"
                log.info("MassReceiptJob flag:${flag}")
                def notBlocked = false
                redisService.withRedis { Jedis jedis ->
                    log.info("resultRedisStart")
                    def time = System.currentTimeMillis().toString()
                    notBlocked = jedis.set(flag, time, "nx", "ex", 100)
                }
                log.info("getResultNotBlocked:${notBlocked}")
                if (notBlocked) {
                    log.info("getResultRunKafka")
                    //添加发送事件
                    kafkaProducerService.send(receiptReportTopic, UUID.randomUUID().toString(), res)
                }
            }
        }catch (Exception e) {
            log.error("notification 彩信回执异常！",e)
            return
        }
    }
}
