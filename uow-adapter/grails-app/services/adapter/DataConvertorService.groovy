package adapter

import common.LogFileUtil
import constants.Constants
import constants.ErrorCode
import model.*
import org.joda.time.DateTime
import org.joda.time.format.DateTimeFormat
import org.springframework.beans.factory.annotation.Value

class DataConvertorService {
    @Value('${logFilePath}')
    String logFilePath

    @Value('${kafka.tele_service.listId01}')
    String teleServiceListId01

    @Value('${kafka.tele_service.listId02}')
    String teleServiceListId02

    @Value('${kafka.tele_service.listId03}')
    String teleServiceListId03

    @Value('${kafka.tele_service.listId04}')
    String teleServiceListId04

    @Value('${kafka.customer_communication.listId}')
    String communicationList

    def clApiService

    def toSEO(def record) {
        record = record.replaceAll("NULL", '')
        def data = record.split(",")
        SEO seo = new SEO()
        try {
            seo.cdmid = data[0]
            seo.externalId = data[1]
            seo.dealerId = data[2]
            seo.vin17 = data[3]
            seo.mileage = data[4]
            seo.invoicedate = DateTime.parse(data[5], DateTimeFormat.forPattern("yyyy-MM-dd")).plusHours(-8)
            seo.dealerName = data[6]
            seo.dealerFullName = data[7]
            seo.orderDate = DateTime.parse(data[8], DateTimeFormat.forPattern("yyyy-MM-dd")).plusHours(-8)

            seo.orderType = data[9]
            seo.listName = data[11]
        } catch (Exception e) {
            log.error("DataConvertorService-toseo-record:${record} fail:", e)
        }
        return seo

    }

    def toTeleService(def record) {
        record = record.replaceAll("NULL", '')
        record = record.replaceAll("null", '')
        def data = record.split(",")
        TeleService teleService = new TeleService()
        try {
            teleService.cdmid = data[0]
            teleService.segment = data[1]
            teleService.model = data[2]
            teleService.brand = data[3]
            teleService.t1XSeries = data[4]
            teleService.vin17 = data[5]
            teleService.handOverTime = DateTime.parse(data[6], DateTimeFormat.forPattern("yyyy-MM-dd HH:mm:ss")).plusHours(-8)
            teleService.startWarrantyDate = data[7] == "" ? null : DateTime.parse(data[7], DateTimeFormat.forPattern("yyyy-MM-dd HH:mm:ss.0"))
            teleService.airFilterElement = data[8]
            teleService.brakeFluid = data[9]
            teleService.engineOil = data[10]
            teleService.frontBrake = data[11]
            teleService.fuelFilter = data[12]
            teleService.microFilter = data[13]
            teleService.rearBrake = data[14]
            teleService.sparkPlugs = data[15]
            teleService.vehicleCheck = data[16]
            teleService.bsiCode = data[17]
            teleService.vspCode = data[18]
            teleService.firstOilMaintenanceDate = data[19] == "" ? null : DateTime.parse(data[19], DateTimeFormat.forPattern("yyyy-MM-dd HH:mm:ss")).plusHours(-8)
            teleService.alarmText = data[20]
            teleService.oilFlag = data[21]
            teleService.bsiFlag = data[22]
            teleService.alarmdate = DateTime.parse(data[23], DateTimeFormat.forPattern("yyyy-MM-dd HH:mm:ss")).plusHours(-8)
            teleService.externalid = data[24]

            teleService.packageType = data[25]

            if (teleService.packageType == "teleservice01") {
                teleService.listId = teleServiceListId04
            } else if (teleService.packageType == "teleservice02") {
                teleService.listId = teleServiceListId03
            } else if (teleService.packageType == "teleservice03") {
                teleService.listId = teleServiceListId02
            } else if (teleService.packageType == "teleservice04") {
                teleService.listId = teleServiceListId01
            }
            return teleService
        } catch (Exception e) {
            log.error("DataConvertorService-toteleService-record:${record} fail:${e.message}", e)
            return null
        }

    }

    def toCustomerCommunication(def record) {
        record = record.replaceAll("NULL", '')
        def data = record.split(",")
        CustomerCommunication communication = new CustomerCommunication()
        try {
            communication.cdmId = data[0]
            communication.unionid = data[1]
            communication.gcid = data[2]
            communication.usid = data[3]
            communication.campaignName = data[4]
            communication.groupid = data[5]
            communication.campaignMonth = data[6]
            communication.campaignDate = data[8]
            communication.listId = communicationList
        }
        catch (Exception e) {
            log.error("DataConvertorService-tocommunication-record:${record} fail:${e.message}", e)
        }
        return communication
    }

    def toPageView(def record) {
        record = record.replaceAll("NULL", '')
        def data = record.split(",")
        PageView pageView = new PageView()
        try {
            pageView.cdmId = data[0]
            pageView.url = data[1]
            pageView.cl_campaign = data[2]
            pageView.cl_sr = data[3]
            pageView.cl_bid = data[4]
            pageView.cl_cid = data[5]
            pageView.cl_tid = data[6]
            pageView.cl_event = data[7]
            pageView.cl_pageId = data[8]
            pageView.cl_pageId = data[9]
            pageView.cl_targetName = data[10]
            pageView.cl_srt = data[11]
            pageView.cl_contentName = data[12]
            pageView.cl_system_click_link = data[13]
            pageView.mz_ca = data[14]
            pageView.mz_sp = data[15]
            pageView.mz_kw = data[16]
            pageView.mz_cm = data[17]
            pageView.c_viewTime = DateTime.parse(data[18]).plusHours(-8)
            pageView.mz_ca = data[19]
            pageView.date = DateTime.parse(data[20]).plusHours(-8)
        } catch (Exception e) {
            log.error("DataConvertorService-toPageView-record:${record} fail:${e.message}", e)
        }
        return pageView
    }

    def toQualifiedLeads(def record) {
        record = record.replaceAll("NULL", '')
        def data = record.split(",")
        QualifiedLeads leads = new QualifiedLeads()
        try {
            leads.cdmId = data[0]
            leads.campaignId = data[1]
            leads.c_activity = data[2]
            leads.c_timestamp = DateTime.parse(data[3], DateTimeFormat.forPattern("yyyy/MM/dd HH:mm")).plusHours(-8)
            leads.c_created = DateTime.parse(data[4], DateTimeFormat.forPattern("yyyy/MM/dd HH:mm")).plusHours(-8)
            leads.c_channel = data[5]
            leads.c_source = data[6]
            leads.c_qualification = data[7]
            leads.c_type = data[8]
            leads.c_systemId = data[9]
            leads.c_campaignName = data[10]
            leads.c_origin = data[11]
            leads.c_status01 = data[12]
            leads.c_status02 = data[13]
            leads.c_reason = data[14]
            leads.c_rejection = data[15]
            leads.c_brand = data[16]
            leads.c_createdDate = DateTime.parse(data[17], DateTimeFormat.forPattern("yyyy/MM/dd HH:mm")).plusHours(-8)
            leads.c_comments = data[18]
            leads.c_internationalDealerNumber = data[19]
            leads.c_dealerName = data[20]
            leads.c_salesRegion = data[21]
            leads.c_series_Product_Line = data[22]
            leads.c_constructionSeries = data[23]
            leads.c_cl_campaign = data[1]
        } catch (Exception e) {
            log.error("DataConvertorService-toQualifiedLeads-record:${record} fail:${e.message}", e)
        }
        return leads
    }

    def toSpringCampaign(def record) {
        record = record.replaceAll("NULL", '')
        def data = record.split(",")
        SpringCampaign sc = new SpringCampaign()
        try {
            sc.cdmid = data[0]
            sc.time = DateTime.parse(data[1], DateTimeFormat.forPattern("yyyy-MM-dd HH:mm:ss")).plusHours(-8)
            sc.cvr = data[2]
            def cdmIdentityInfo = clApiService.getCustomerIdentity(Constants.IDENTITY_CDMID, sc.cdmid);
            String cdmIdentityInfoStr = cdmIdentityInfo.toString();
            if (cdmIdentityInfoStr.indexOf("c_cdmid") >= 0) {
                //获取customerId
                def cdmIdCustomerId = cdmIdentityInfo[0].customerId;
                log.info("uowSpringCampaignCustomerId:${cdmIdCustomerId}")
                sc.customerId = cdmIdCustomerId
            } else {
                LogFileUtil.generateLog(logFilePath, "DataConvertorService-SpringCampaign", ErrorCode.NO_CUSTOMER_ID_ERROR, record)
            }
        } catch (Exception e) {
            log.error("DataConvertorService-toSpringCampaign-record:${record} fail:${e.message}", e)
        }
        return sc
    }

    def toRegularCustomerCommunication(def record) {
        record = record.replaceAll("NULL", '')
        def data = record.split(",")
        RegularCustomerCommunication regularCommunication = new RegularCustomerCommunication()
        try {
            regularCommunication.cdmId = data[0]
            regularCommunication.unionid = data[1]
            regularCommunication.gcid = data[2]
            regularCommunication.usid = data[3]
            regularCommunication.campaignName = data[4]
            regularCommunication.groupid = data[5]
            regularCommunication.campaignMonth = data[6]
            regularCommunication.campaignDate = data[8]
            regularCommunication.listId = communicationList
        }
        catch (Exception e) {
            log.error("DataConvertorService-toregularcommunication-record:${record} fail:${e.message}", e)
        }
        return regularCommunication
    }

    def toTeleServiceThirty(def record) {
        record = record.replaceAll("NULL", '')
        record = record.replaceAll("null", '')
        def data = record.split(",")
        TeleServiceThirty teleServiceThirty = new TeleServiceThirty()
        try {
            teleServiceThirty.cdmid = data[0]
            teleServiceThirty.segment = data[1]
            teleServiceThirty.model = data[2]
            teleServiceThirty.brand = data[3]
            teleServiceThirty.t1XSeries = data[4]
            teleServiceThirty.vin17 = data[5]
            teleServiceThirty.handOverTime = DateTime.parse(data[6], DateTimeFormat.forPattern("yyyy-MM-dd HH:mm:ss")).plusHours(-8)
            teleServiceThirty.startWarrantyDate = data[7] == "" ? null : DateTime.parse(data[7], DateTimeFormat.forPattern("yyyy-MM-dd HH:mm:ss.0"))
            teleServiceThirty.airFilterElement = data[8]
            teleServiceThirty.brakeFluid = data[9]
            teleServiceThirty.engineOil = data[10]
            teleServiceThirty.frontBrake = data[11]
            teleServiceThirty.fuelFilter = data[12]
            teleServiceThirty.microFilter = data[13]
            teleServiceThirty.rearBrake = data[14]
            teleServiceThirty.sparkPlugs = data[15]
            teleServiceThirty.vehicleCheck = data[16]
            teleServiceThirty.bsiCode = data[17]
            teleServiceThirty.vspCode = data[18]
            teleServiceThirty.firstOilMaintenanceDate = data[19] == "" ? null : DateTime.parse(data[19], DateTimeFormat.forPattern("yyyy-MM-dd HH:mm:ss")).plusHours(-8)
            teleServiceThirty.alarmText = data[20]
            teleServiceThirty.oilFlag = data[21]
            teleServiceThirty.bsiFlag = data[22]
            teleServiceThirty.alarmdate = DateTime.parse(data[23], DateTimeFormat.forPattern("yyyy-MM-dd HH:mm:ss")).plusHours(-8)
            teleServiceThirty.externalid = data[24]
            teleServiceThirty.isTransform = data[25]
            teleServiceThirty.packageType = data[26]
            return teleServiceThirty
        } catch (Exception e) {
            log.error("DataConvertorService-toteleServiceThirty-record:${record} fail:${e.message}", e)
            return null
        }
    }
}
