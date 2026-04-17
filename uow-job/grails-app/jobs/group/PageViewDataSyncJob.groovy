package group

import constants.DataType
import constants.DbStatus
import groovy.io.FileType
import org.joda.time.DateTime
import org.springframework.beans.factory.annotation.Value

import java.security.MessageDigest

class PageViewDataSyncJob {
    static triggers = {
        cron name: "PageViewDataSyncJob", cronExpression: "0 0/10 * * * ?"
    }

    @Value('${filePath.page_view}')
    String filePath

    @Value('${kafkaServer.page_view.topic}')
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
                    def checkStatusSuccess = dataTransferService.checkTask(file.name, DataType.PAGE_VIEW.toString(), currentDay, [DbStatus.SUCCESS])
                    if (checkStatusSuccess) {
                        return
                    }
                    //1、算文件的md5
                    def md5 = MessageDigest.getInstance("MD5").digest(file.readBytes()).encodeHex().toString().toLowerCase()
                    boolean checkTask = dataTransferService.checkTaskByRemark(file.name, DataType.PAGE_VIEW.toString(), currentDay, md5, DbStatus.INIT)
                    if (checkTask) {
                        dataTransferService.saveTaskSync(file.name, DataType.PAGE_VIEW.toString(), DbStatus.PROCESS.toString(), "")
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
                        dataTransferService.saveTaskSync(file.name, DataType.PAGE_VIEW.toString(), DbStatus.SUCCESS.toString(), "")
                    } else {
                        dataTransferService.saveTaskSync(file.name, DataType.PAGE_VIEW.toString(), DbStatus.INIT.toString(), md5)
                    }
                }
            }
        } catch (Exception e) {
            log.error("${DataType.PAGE_VIEW} DataSyncJobFail:${e.message}", e)
        }
    }
}
