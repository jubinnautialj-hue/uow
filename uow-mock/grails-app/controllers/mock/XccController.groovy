package mock

import grails.converters.JSON
import org.joda.time.DateTime


class XccController {

    def imageInfos() {
        def data = request.JSON
        def name = request.parts[0].submittedFileName
        log.info("image-infos with data: ${data as JSON}, fileName: ${name}")
        render([id: 826, name: name, modificationDate: new DateTime().millis, imageUrl: "https://udsxcc.e2e.cd-cn.bmw.cloud:6435/bmw-uds-xcc-cn-e2e/e6f78117-e549-4ff0-ac63-d5baf3811c42", resourceId: "e6f78117-e549-4ff0-ac63-d5baf3811c42", status: "NEW"] as JSON)
    }

    def serviceinformation() {
        def data = request.JSON
        log.info("serviceinformation data: ${data as JSON}")
        def buttons = data?.commandButtons?.get(0)
        buttons?.id = 906
        render([id: 826, startDate: data.startDate, hasPopup: false, modificationDate: new DateTime().millis, endDate: data.endDate, size: 1662, status: "PLANNED", deleted: false, category: "SERVICE_INFORMATION", tags: [], createdBy: "cdp_cn_e2e", modifiedBy: "cdp_cn_e2e", shortText: data.shortText, imageInfo: data.imageInfo, commandButtons: buttons, defaultLanguage: data.defaultLanguage, languages: data.languages] as JSON)
    }

    def campaign() {
        def data = request.JSON
        log.info("campaign data: ${data as JSON}")
        def num = data.vinsNumber.size()
        render([amountVinsInRequest: num, amountAddedVins: num, amountAllAssignedActiveVinsToCampaign: num, amountAllAssignedDeactiveVinsToCampaign: 0, warnings: []] as JSON)
    }

    def conversionRates() {
        def info = request.pathInfo
        def header = request.getHeader("Authorization")
        log.info("conversion-rates info: ${info}")
        log.info("conversion-rates header: ${header}")
        render([callButtonPerCampaignDownloadPercent: "100 %", campaignDownloadNumber: 1, callButtonClickNumber: 1, campaignDeletedByUserID5And6Number: 0, campaignUniqueOpenCount: 1] as JSON)
    }
}
