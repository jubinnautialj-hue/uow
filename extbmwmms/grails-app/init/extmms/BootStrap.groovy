package extmms

import com.convertlab.cd.http.HttpClient
import org.joda.time.DateTimeZone

class BootStrap {

    def redisService

    def mmsGetCustomersService
    def mmsSendMmsService
    def mmsUpdateReportService
    def mmsFlowSendService
    def mmsTdReportService
    def mmsUpdateStatisticsService
    def mmsUploadFileService
    def mmsPersonSendService
    def kafkaDeclarer
    def mmsReceiptService

    def init = { servletContext ->
        log.info("==> bootstrap start==")
        DateTimeZone.setDefault(DateTimeZone.UTC)
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"))
        HttpClient.service = "uow-mms"

        redisService.init()

        /*mmsGetCustomersService.start()
        mmsSendMmsService.start()
        mmsUpdateReportService.start()*/

        mmsSendMmsService.start()
        mmsGetCustomersService.start()
        mmsFlowSendService.start()
        mmsUploadFileService.start()
        mmsPersonSendService.start()
        mmsReceiptService.start()

/*        mmsTdReportService.start()
        mmsUpdateStatisticsService.start()
        mmsUploadFileService.start()
        mmsPersonSendService.start()*/
//        kafkaDeclarer.run()

    }
    def destroy = {
       /*mmsGetCustomersService.shutdown()
        mmsSendMmsService.shutdown()
        mmsUpdateReportService.shutdown()*/

        mmsSendMmsService.shutdown()
        mmsGetCustomersService.shutdown()
        mmsFlowSendService.shutdown()
        mmsUploadFileService.shutdown()
        mmsPersonSendService.shutdown()
        mmsReceiptService.shutdown()
        /*mmsTdReportService.shutdown()
        mmsUpdateStatisticsService.shutdown()
        mmsUploadFileService.shutdown()
        mmsPersonSendService.shutdown()*/
    }
}
