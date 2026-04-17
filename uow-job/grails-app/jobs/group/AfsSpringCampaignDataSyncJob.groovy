package group


import constants.DataType
import constants.DbStatus
import groovy.io.FileType
import groovy.util.logging.Slf4j
import org.joda.time.DateTime
import org.springframework.beans.factory.annotation.Value

import java.security.MessageDigest

@Slf4j
class AfsSpringCampaignDataSyncJob {

    static triggers = {
        cron name: "AfsSpringCampaignDataSyncJob", cronExpression: "0 0/10 * * * ?"
    }

    @Value('${filePath.spring_campaign}')
    String filePath

    @Value('${kafkaServer.spring_campaign.topic}')
    String topic

    Integer limit = 10

    def dataTransferService

    def kafkaProducerService

    def execute() {
        try {
            def currentDay = DateTime.now().toString("yyyy-MM-dd");
            def dir = new File(filePath + "/" + currentDay)
            if (dir.exists()) {
                dir.traverse(type: FileType.FILES, nameFilter: ~/.*\.csv/) { file ->
                    def checkStatusSuccess = dataTransferService.checkTask(file.name, DataType.SPRING_CAMPAIGN.toString(), currentDay, [DbStatus.SUCCESS])
                    if (checkStatusSuccess) {
                        return
                    }
                    //1、算文件的md5
                    def md5 = MessageDigest.getInstance("MD5").digest(file.readBytes()).encodeHex().toString().toLowerCase()
                    boolean checkTask = dataTransferService.checkTaskByRemark(file.name, DataType.SPRING_CAMPAIGN.toString(), currentDay, md5, DbStatus.INIT)
                    if (checkTask) {
                        dataTransferService.saveTaskSync(file.name, DataType.SPRING_CAMPAIGN.toString(), DbStatus.PROCESS.toString(), "")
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
                        dataTransferService.saveTaskSync(file.name, DataType.SPRING_CAMPAIGN.toString(), DbStatus.SUCCESS.toString(), "")
                    } else {
                        dataTransferService.saveTaskSync(file.name, DataType.SPRING_CAMPAIGN.toString(), DbStatus.INIT.toString(), md5)
                    }
                }
            }
        } catch (Exception e) {
            log.error("${DataType.SPRING_CAMPAIGN} DataSyncJobFail:${e.message}", e)
        }
    }
}