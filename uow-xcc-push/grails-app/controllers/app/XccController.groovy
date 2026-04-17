package app

import common.ErrorCode
import grails.converters.JSON
import grails.gorm.transactions.Transactional

class XccController {

    def campaignService
    def vehicleService

    def campaigns() {
        def resp = campaignService.campaigns()
        render resp as JSON
    }

    @Transactional(readOnly = true)
    def findById() {
        CampaignTemplate template = CampaignTemplate.findById(params.id)

        def taskId = vehicleService.createExtractTask(template,"findById")
        def total = vehicleService.totals(template)

        def res = [errcode: ErrorCode.SUCCESS, errmsg: "success", vinsListName: template.vinsListName, taskId: taskId, total: total]
        render res as JSON
    }
}
