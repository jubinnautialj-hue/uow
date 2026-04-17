package sms

import common.HttpClient
import grails.converters.JSON
import grails.gorm.transactions.Transactional
import groovy.json.JsonSlurper
import org.springframework.beans.factory.annotation.Value
import org.springframework.http.HttpEntity
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpMethod
import org.springframework.http.ResponseEntity
import org.springframework.web.client.RestTemplate
import redis.clients.jedis.Jedis

class SmsReportJob {

    @Value('${ums.reportUrl}')
    String reportUrl

    def redisService

    static triggers = {
        cron name: "SmsReportJob", cronExpression: "0/3 * * * * ?"
    }

    def rabbitMQService

    def execute() {
        List<SmsNotificationChannel> channels = this.getNotificationChannel()
        channels.each { channel ->
            def map = [SpCode: "${channel.spCode}", LoginName: "${channel.loginName}", Password: "${channel.passWord}"]
            def res = HttpClient.post(reportUrl, map)
            log.info("res:${res}") //result=0&out=20200520083446291604,18910481650,0;
            def result = HttpClient.stringToMap(res)
            log.info("===SmsReportJob-stringToMap-result:${result as JSON}")
            if (!result.out) {
                log.info("===no-report-data")
            } else {
                def list = HttpClient.stringToMapForReport(result.out)
                log.info("get-smsReportResult:${list as JSON}")
                list.collate(500).each { lists ->
                    def message = [data: lists]
                    rabbitMQService.sendMessageToConsumer("bmwsms-report-exchange", "sms_report_key", message)
                }
            }
        }
    }


    @Transactional
    def getNotificationChannel() {
        def resp
        def redisResp
        def key = "sms:channel:smsReport"
        redisService.withRedis { Jedis jedis ->
            redisResp = jedis.get(key)
            log.info("smsReportChannelCode redis get ($key) resp: $redisResp")
        }
        if (redisResp) {
            resp = new JsonSlurper().parseText(redisResp) as List<SmsNotificationChannel>
        } else {
            List<SmsNotificationChannel> notificationChannels = SmsNotificationChannel.findAll()
            log.info("smsReportChannelCode impala resp: ${notificationChannels}")

            def channels=[];
            if(notificationChannels){
                notificationChannels.each {channel ->
                    log.info("repeat begain")
                    def smsNotificationChannel =new SmsNotificationChannel();
                    smsNotificationChannel.tenantId=channel.tenantId
                    smsNotificationChannel.signature=channel.signature
                    smsNotificationChannel.smsType=channel.smsType
                    smsNotificationChannel.spCode=channel.spCode
                    smsNotificationChannel.loginName=channel.loginName
                    smsNotificationChannel.dateCreated=channel.dateCreated
                    smsNotificationChannel.lastUpdated=channel.lastUpdated
                    def pwd = channel.passWord
                    def tenantId = channel.tenantId as String
                    def url = "http://uow-common:18023/decodeClCid?str='${pwd}'"
                    def header=["accept":"application/json","x_tenant_id":tenantId];
                    def resDec = reqHttp(url,null, header);
                    log.info("decode result SmsReportJob: ${resDec}")
                    def resData = new JsonSlurper().parseText(resDec) as HashMap;
                    smsNotificationChannel.passWord=resData.id
                    channels << smsNotificationChannel
                }
            }
            redisService.withRedis { Jedis jedis ->
                def result = jedis.setex(key, 300, (channels as JSON).toString())
                log.info("smsReportChannelCode redis psetex ($key) resp: $result")
            }
            resp = channels
        }
        return resp
    }

    def reqHttp(String url,String reqStr,Map header){
        RestTemplate restTemplate = new RestTemplate();
        HttpHeaders headers = new HttpHeaders();
        if(header == null){
            return null;
        }
        header.each {
            headers.add(it.key,it.value);
        }

        HttpEntity<String> requestEntity = new HttpEntity<>(reqStr, headers);
        ResponseEntity<String> resEntity = restTemplate.exchange(url.toString(), HttpMethod.GET, requestEntity, String.class);
        return resEntity.getBody();
    }

}
