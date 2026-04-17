package mms

import com.convertlab.cd.http.HttpClient
import com.convertlab.cd.kafka.KafkaConsumerManager
import grails.async.Promises
import grails.converters.JSON
import grails.gorm.transactions.ReadOnly
import grails.transaction.Transactional
import org.springframework.beans.factory.annotation.Value

class MmsReceiptService extends KafkaConsumerManager {
    @Value('${kafkaServer.bootstrap.servers}')
    String bootstrapServers

    @Value('${kafka.receiptReport.topic}')
    String topic

    @Value('${kafka.receiptReport.groupId}')
    String groupId

    @Value('${kafka.receiptReport.numConsumers}')
    Integer numConsumers
    def redisService
    def dmhubService

    @Override
    void processKafkaMessage(String key, Map message) {
        def data = message.data
        log.info("receiptConsumer receive message is ${data},key:${key}");
        data?.each{ item ->
                    def reqData = [:]
                    def sendCode = item.result
                    def userNumber = item.userNumber
                    def serialNumber = item.serialNumber
                    def report = findBatch(serialNumber,userNumber);
                    if (report){
                        log.info("allReceipt");
                        //群发回执
                        reqData.tenantId = report.tenantId;
                        reqData.templateId = report.templateId;
                        reqData.messageId = report.messageId;
                        reqData.batchId = report.batchId;
                        reqData.phone = report.phone;
                        reqData.customerId = report.customerId;
                        reqData.campaignUuid = report.campaignUuid;
                        if (sendCode == 0){
                            reqData.type= "delivered";
                            report.status = "delivered";
                        }else{
                    reqData.type= "failed";
                    report.status = "failed";
                }
                report.errCode = sendCode;
                dmhubService.addEvent(reqData.type,reqData,reqData.type);
                updateBatchReport(report);
            }else{
                 log.info("oneReceipt");
                //单发回执
                def single = findSingle(serialNumber,userNumber);
                if (single){
                    reqData.tenantId = single.tenantId;
                    reqData.templateId = single.templateId;
                    reqData.messageId = single.messageId;
                    reqData.phone = single.phone;
                    reqData.customerId = single.customerId;
                    reqData.campaignUuid = single.campaignUuid;
                    if (sendCode == 0){
                        reqData.type= "delivered";
                        single.status = "delivered";
                    }else{
                        reqData.type= "failed";
                        single.status = "failed";
                    }
                    single.errCode = sendCode;
                    dmhubService.addEvent(reqData.type,reqData,reqData.type);
                    updateSingleReport(single);
                }
            }
        }
    }
    @Transactional
    def updateBatchReport(report) {
        def batchId = report.batchId;
        def status = report.status;
        report.sendDate = new Date()
        if ("delivered".equals(status)){
            MmsMassSend massSend = MmsMassSend.findByBatchId(batchId);
            massSend.deliveredCount =  massSend.deliveredCount+1;
            report.save(flush:true);
            massSend.save(flush:true)
        }else{
            report.save(flush:true);
        }
    }
    @Transactional
    def updateSingleReport(single) {
        single.sendDate = new Date()
        single.save(flush:true);
    }
    @ReadOnly
    def findBatch(serialNumber,userNumber) {
        def batchReports = BatchReport.findAllByMessageIdAndPhone(serialNumber,userNumber);
        BatchReport report = batchReports[0];
        return report;
    }
    @ReadOnly
    def findSingle(serialNumber,userNumber) {
        def singleReports = SingleSendLog.findAllByMessageIdAndPhone(serialNumber,userNumber);
        SingleSendLog single = singleReports[0];
        return single;
    }
}
