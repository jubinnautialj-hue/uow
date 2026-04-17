package iframe

import com.convertlab.rest.HttpClient
import org.joda.time.DateTimeZone

class BootStrap {

    def cdpKafkaConsumerService
    def redisService

    def uowAsyncListService
    def uowCdmIdCustomerService
    def topicDeclarerService
    def uowAsyncVehicleService
    def uowAsyncTaskService
    def asyncFileService
    def uowEventNotificationService
    def uowAsyncGoodsService
    def uowAsyncCustService
    def asyncCsvFileService
    def asyncCustCsvFileService
    def asyncCustomerOnceService
    def asyncCustomerListTopicService
    def cdpKafkaProducerService
    def uowCdmIdDeleteCustomerService
    def asyncCustomerDeleteOnceService
    def asyncCustomerDeleteListService
    def asyncCustomerMergeOnceService
    def asyncCustomerMergeListService
    def cdpIdentityLogConsumerService
    def cdpListMappingService
    def init = { servletContext ->
        log.info("=== bootstrap ===")
        HttpClient.service = 'uow-cdp-iframe'
        DateTimeZone.setDefault(DateTimeZone.UTC)
        TimeZone.setDefault(TimeZone.getTimeZone('UTC'))
        topicDeclarerService.run()
        cdpKafkaConsumerService.start()

        redisService.init()

        uowAsyncListService.start()
        uowCdmIdCustomerService.start()
        uowAsyncVehicleService.start()
        uowAsyncTaskService.start()
        asyncFileService.start()
        uowEventNotificationService.start()
        uowAsyncGoodsService.start()
        uowAsyncCustService.start()
        asyncCsvFileService.start()
        asyncCustCsvFileService.start()
        asyncCustomerOnceService.start()
        asyncCustomerListTopicService.start()
        cdpKafkaProducerService.init()
        uowCdmIdDeleteCustomerService.start()
        asyncCustomerDeleteOnceService.start()
        asyncCustomerDeleteListService.start()
        asyncCustomerMergeOnceService.start()
        asyncCustomerMergeListService.start()
        cdpIdentityLogConsumerService.start()
        cdpListMappingService.init()
    }

    def destroy = {
        uowAsyncListService.shutdown()
        uowCdmIdCustomerService.shutdown()
        uowAsyncVehicleService.shutdown()
        uowAsyncTaskService.shutdown()
        asyncFileService.shutdown()
        uowEventNotificationService.shutdown()
        uowAsyncGoodsService.shutdown()
        uowAsyncCustService.shutdown()
        asyncCsvFileService.shutdown()
        asyncCustCsvFileService.shutdown()
        asyncCustomerOnceService.shutdown()
        asyncCustomerListTopicService.shutdown()
        uowCdmIdDeleteCustomerService.shutdown()
        asyncCustomerDeleteOnceService.shutdown()
        asyncCustomerDeleteListService.shutdown()
        asyncCustomerMergeOnceService.shutdown()
        asyncCustomerMergeListService.shutdown()
        cdpIdentityLogConsumerService.shutdown()
    }
}
