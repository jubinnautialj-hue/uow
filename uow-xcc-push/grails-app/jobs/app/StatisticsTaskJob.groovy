package app

import grails.converters.JSON
import grails.gorm.transactions.Transactional
import org.joda.time.DateTime
import redis.clients.jedis.Jedis

/**
 * Created by look on 2021/3/08.
 */
class StatisticsTaskJob {

    static triggers = {
        cron name: "StatisticsTaskJob", cronExpression: "0 0/10 * * * ?"
    }

    static task_statistics_key = "xccpush:task:statistics"

    def redisService

    def tenantHelper

    def campaignService

    def execute() {
        log.info("[StatisticsTaskJob]")
        try {
            def fetching = false
            redisService.withRedis { Jedis jedis ->
                fetching = jedis.setnx(task_statistics_key, '1') == 0
                if (!fetching) {
                    jedis.expire(task_statistics_key, 7200)
                }
            }
            if (fetching) {
                log.info("[StatisticsTaskJob] report fetching, skip!")
                return
            }
            fetchStatisticsTask()
        } catch (Exception e) {
            log.info("[StatisticsTaskJob] failed:${e.message}")
        } finally {
            redisService.withRedis { Jedis jedis ->
                jedis.del(task_statistics_key)
            }
        }
    }

    @Transactional
    def fetchStatisticsTask() {
        def today = new DateTime().plusDays(-100)
        log.info("[StatisticsTaskJob] fetching statistics campaigns param: ${today}")
        def campaigns

        tenantHelper.doWithoutTenant {
            campaigns = CampaignTemplate.findAllByStatusAndVisibleToGreaterThan("ACTIVE", today)
            log.info("[StatisticsTaskJob] fetching statistics campaigns resq: ${campaigns as JSON}")
        }

        campaigns.each { campaign ->
            def resp = campaignService.statistics(campaign.xccCampaignId)

            log.info("${campaign.id} ${campaign.title} ${campaign.vinsListName} statistics resp:${resp}")
            if (resp) {
                campaign.downloads = resp.campaignDownloadNumber
                campaign.opens = resp.campaignUniqueOpenCount
                campaign.actionsTaken = resp.callButtonClickNumber
                campaign.deletions = resp.campaignDeletedByUserID5And6Number
                campaign.save(flush: true)
                log.info("[StatisticsTaskJob] update statistics campaigns: ${campaign as JSON}")
            }
        }
    }
}
