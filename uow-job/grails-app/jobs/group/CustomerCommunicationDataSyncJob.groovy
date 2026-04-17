package group

import constants.DataType
import constants.DbStatus
import groovy.io.FileType
import groovy.util.logging.Slf4j
import org.joda.time.DateTime
import org.springframework.beans.factory.annotation.Value

import java.security.MessageDigest

@Slf4j
class CustomerCommunicationDataSyncJob {

    static triggers = {
        cron name: "CustomerCommunicationSyncJob", cronExpression: "0 0/10 0-6 * * ?"
    }

    @Value('${filePath.customer_communication}')
    String filePath

    @Value('${kafkaServer.customer_communication.topic}')
    String topic

    Integer limit = 50

    def dataTransferService

    def kafkaProducerService

    def execute() {
        try {
            def currentDay = DateTime.now().toString("yyyy-MM-dd")

            //2、同步文件
            def dir = new File(filePath + "/" + currentDay)
            if (dir.exists()) {
                dir.traverse(type: FileType.FILES, nameFilter: ~/.*\.csv/) { file ->
                    def checkStatusSuccess = dataTransferService.checkTask(file.name, DataType.CUSTOMER_COMMUNICATION.toString(), currentDay, [DbStatus.SUCCESS])
                    if (checkStatusSuccess) {
                        return
                    }
                    //1、算文件的md5
                    def md5 = MessageDigest.getInstance("MD5").digest(file.readBytes()).encodeHex().toString().toLowerCase()
                    boolean checkTask = dataTransferService.checkTaskByRemark(file.name, DataType.CUSTOMER_COMMUNICATION.toString(), currentDay, md5, [DbStatus.INIT])
                    if (checkTask) {
                        log.info("${currentDay}|customer_communication start")
                        dataTransferService.saveTaskSync(file.name, DataType.CUSTOMER_COMMUNICATION.toString(), DbStatus.PROCESS.toString(), "")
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
                        dataTransferService.saveTaskSync(file.name, DataType.CUSTOMER_COMMUNICATION.toString(), DbStatus.SUCCESS.toString(), "")
                    } else {
                        dataTransferService.saveTaskSync(file.name, DataType.CUSTOMER_COMMUNICATION.toString(), DbStatus.INIT.toString(), md5)
                    }
                }
            }
        } catch (Exception e) {
            log.error("${DataType.CUSTOMER_COMMUNICATION} DataSyncJobFail:${e.message}", e)
        }
    }
}
