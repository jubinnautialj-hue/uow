package app

import grails.converters.JSON
import grails.gorm.transactions.Transactional
import org.joda.time.DateTime
import redis.clients.jedis.Jedis

/**
 * Created by look on 2021/3/08.
 */
class ExtractTaskJob {

    static triggers = {
        cron name: "ExtractTaskJob", cronExpression: "0 * * * * ?"
    }

    static task_fetching_key = "xccpush:task:fetching"

    def redisService

    def tenantHelper

    def vehicleService

    def execute() {
        log.info("[ExtractTaskJob]")
        try {
            def fetching = false
            redisService.withRedis { Jedis jedis ->
                fetching = jedis.setnx(task_fetching_key, '1') == 0
                if (!fetching) {
                    jedis.expire(task_fetching_key, 7200)
                }
            }
            if (fetching) {
                log.info("[ExtractTaskJob] report fetching, skip!")
                return
            }
            fetchExtractTask()
        } catch (Exception e) {
            log.info("[ExtractTaskJob] failed:${e.message}")
        } finally {
            redisService.withRedis { Jedis jedis ->
                jedis.del(task_fetching_key)
            }
        }
    }

    @Transactional
    def fetchExtractTask() {
        def today = new DateTime().plusDays(-100)
        log.info("[ExtractTaskJob] fetching ACTIVE campaigns param: ${today}")
        def campaigns

        tenantHelper.doWithoutTenant {
            campaigns = CampaignTemplate.findAllByStatusAndVisibleToGreaterThan("ACTIVE", today)
            log.info("[ExtractTaskJob] fetching ACTIVE campaigns resq: ${campaigns as JSON}")
        }



        redisService.withRedis { Jedis jedis ->

            campaigns.each { campaign ->
//            def total = vehicleService.totals(campaign)
                def tempId=campaign.id
                def templateSendCountKey = "xccpush:template:sendkey:" + tempId;
                def res=jedis.get(templateSendCountKey)
                def vinsTotal = campaign.vinsTotal
                if(res){
                    def sendCount= res as long
                    log.info("fetchExtractTask get sendCount key:${templateSendCountKey} ,sendCount:${sendCount}")
                    if(!vinsTotal || (vinsTotal != sendCount)){
                        campaign.vinsTotal = sendCount
                        campaign.save(flush: true)
                        log.info("[ExtractTaskJob] update ACTIVE campaigns ${res}: ${campaign as JSON}")
                    }else {
                        log.info("none update ACTIVE vinsTotal:${vinsTotal} .sendCount: ${sendCount} ,tempId:${tempId}")
                    }
                }else {
                    log.info("send count is null")
                }
            }

        }

    }
}
