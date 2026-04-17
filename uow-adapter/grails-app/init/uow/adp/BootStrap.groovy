package uow.adp

import com.convertlab.cd.http.HttpClient
import org.joda.time.DateTimeZone

class BootStrap {

    def redisService
    def cdpKafkaConsumerService

    def bmwSeoFileDataService
    def customerCommunicationFileDataService
    def messageSendFileDataService
    def userCarFileDataService
    def pageViewFileDataService
    def qualifiedLeadsFIleDataService
    def eventMapDataService
    def voucherEventFileDataService
    def eventSyncFileDataService
    def afsSpringCampaignFileDataService
    def ubrFileDataService
    def regularCustomerCommunicationFileDataService

    def teleServiceFileV2DataService
    def teleServiceThirtyFileV2DataService


    def init = { servletContext ->
        log.info("--bootstrap start")
        //项目中默认使用时区 0 时区
        DateTimeZone.setDefault(DateTimeZone.UTC)
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"))
        HttpClient.service = "uow-adapter"
        cdpKafkaConsumerService.start();

        redisService.init()

        bmwSeoFileDataService.start()
        customerCommunicationFileDataService.start()
        messageSendFileDataService.start()
        userCarFileDataService.start()
        pageViewFileDataService.start()
        qualifiedLeadsFIleDataService.start()
        eventMapDataService.start()
        voucherEventFileDataService.start()
        eventSyncFileDataService.start()
        afsSpringCampaignFileDataService.start()
        ubrFileDataService.start()
        regularCustomerCommunicationFileDataService.start()
        teleServiceFileV2DataService.start()
        teleServiceThirtyFileV2DataService.start()
    }
    def destroy = {
        bmwSeoFileDataService.shutdown()
        customerCommunicationFileDataService.shutdown()
        messageSendFileDataService.shutdown()
        userCarFileDataService.shutdown()
        pageViewFileDataService.shutdown()
        qualifiedLeadsFIleDataService.shutdown()
        eventMapDataService.shutdown()
        voucherEventFileDataService.shutdown()
        eventSyncFileDataService.shutdown()
        afsSpringCampaignFileDataService.shutdown()
        ubrFileDataService.shutdown()
        regularCustomerCommunicationFileDataService.shutdown()
        teleServiceFileV2DataService.shutdown()
        teleServiceThirtyFileV2DataService.shutdown()
    }
}