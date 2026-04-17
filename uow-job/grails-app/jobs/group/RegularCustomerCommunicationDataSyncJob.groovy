package group

import constants.DataType
import constants.DbStatus
import groovy.io.FileType
import groovy.util.logging.Slf4j
import org.joda.time.DateTime
import org.springframework.beans.factory.annotation.Value

import java.security.MessageDigest

@Slf4j
class RegularCustomerCommunicationDataSyncJob {

    static triggers = {
        cron name: "RegularCustomerCommunicationDataSyncJob", cronExpression: "0 0/10 * * * ?"
    }

    @Value('${filePath.regular_customer_communication}')
    String filePath

    @Value('${kafkaServer.regular_customer_communication.topic}')
    String topic

    Integer limit = 50

    def dataTransferService

    def kafkaProducerService

    def execute() {
        try {
            def currentDay = DateTime.now().toString("yyyy-MM-dd")
            def dir = new File(filePath + "/" + currentDay)
            if (dir.exists()) {
                dir.traverse(type: FileType.FILES, nameFilter: ~/.*\.csv/) { file ->
                    def checkStatusSuccess = dataTransferService.checkTask(file.name, DataType.REGULAR_CUSTOMER_COMMUNICATION.toString(), currentDay, [DbStatus.SUCCESS])
                    if (checkStatusSuccess) {
                        return
                    }
                    //1、算文件的md5
                    def md5 = MessageDigest.getInstance("MD5").digest(file.readBytes()).encodeHex().toString().toLowerCase()
                    boolean checkTask = dataTransferService.checkTaskByRemark(file.name, DataType.REGULAR_CUSTOMER_COMMUNICATION.toString(), currentDay, md5, DbStatus.INIT)
                    if (checkTask) {
                        dataTransferService.saveTaskSync(file.name, DataType.REGULAR_CUSTOMER_COMMUNICATION.toString(), DbStatus.PROCESS.toString(), "")
                        def records = []
                        file.eachLine("UTF-8") { record ->
                            records.add(record)
                            if (records.size() > 0 && records.size() % limit == 0) {
                                kafkaProducerService.send(topic, UUID.randomUUID(), [datas: records])
                                records.clear()
                            }
                        }
                        if (records.size() > 0) {
                            kafkaProducerService.send(topic, UUID.randomUUID(), [datas: records])
                        }
                        dataTransferService.saveTaskSync(file.name, DataType.REGULAR_CUSTOMER_COMMUNICATION.toString(), DbStatus.SUCCESS.toString(), "")
                    } else {
                        dataTransferService.saveTaskSync(file.name, DataType.REGULAR_CUSTOMER_COMMUNICATION.toString(), DbStatus.INIT.toString(), md5)
                    }
                }
            }
        } catch (Exception e) {
            log.error("${DataType.REGULAR_CUSTOMER_COMMUNICATION} DataSyncJobFail:${e.message}", e)
        }
    }
}
