package group

import constants.DataType
import constants.DbStatus
import groovy.io.FileType
import org.joda.time.DateTime
import org.springframework.beans.factory.annotation.Value

import java.security.MessageDigest

class QualifiedLeadsDataSyncJob {
    static triggers = {
        cron name: "QualifiedLeadsDataSyncJob", cronExpression: "0 0/10 * * * ?"
    }

    @Value('${filePath.qualified_leads}')
    String filePath

    @Value('${kafkaServer.qualified_leads.topic}')
    String topic

    Integer limit = 50

    def dataTransferService

    def kafkaProducerService

    def execute() {
        try {
            def currentDay = DateTime.now().toString("yyyy-MM-dd");

            def dir = new File(filePath + "/" + currentDay)
            if (dir.exists()) {
                dir.traverse(type: FileType.FILES, nameFilter: ~/.*\.csv/) { file ->
                    def md5 = MessageDigest.getInstance("MD5").digest(file.readBytes()).encodeHex().toString().toLowerCase()
                    boolean checkTask = dataTransferService.checkTaskByRemark(file.name, DataType.QUALIFIED_LEADS.toString(), currentDay, md5, DbStatus.INIT)
                    if (checkTask) {
                        dataTransferService.saveTaskSync(file.name, DataType.QUALIFIED_LEADS.toString(), DbStatus.PROCESS.toString(), "")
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
                        dataTransferService.saveTaskSync(file.name, DataType.QUALIFIED_LEADS.toString(), DbStatus.SUCCESS.toString(), "")
                    }
                }
            }
        } catch (Exception e) {
            log.error("${DataType.QUALIFIED_LEADS} DataSyncJobFail:${e.message}", e)
        }
    }

}
