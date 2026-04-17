import constants.DataType
import constants.DbStatus
import grails.converters.JSON
import grails.gorm.transactions.Transactional
import org.joda.time.DateTime
import uow.job.DataTransferTask

class DataTransferService {

    /**
     * 按照当前日期创建任务
     * @param taskName
     * @param type
     * @param status
     * @param remark
     * @return
     */
    def synchronized saveTaskSync(String taskName, String type, String status, String remark) {
        createTask(taskName, type, status, remark)
    }

    @Transactional
    def createTask(String taskName, String type, String status, String remark) {
        def today = DateTime.now();
        def task = DataTransferTask.findByTaskNameAndTypeAndPeriod(taskName, type, today.toString("yyyy-MM-dd"));
        if (task == null) {
            task = new DataTransferTask()
            task.setTaskName(taskName)
            task.setType(type)
            task.setStatus(status ? status : DbStatus.INIT.toString())
            task.setPeriod(today.toString("yyyy-MM-dd"))
            task.setRemark(remark)
            task.setCreateDate(today.toDate())
            task.setUpdateDate(today.toDate())
            task.save(flush: true)
        } else {
            task.setTaskName(taskName)
            task.setStatus(status)
            task.setRemark(remark)
            task.setUpdateDate(today.toDate())
            task.save(flush: true)
        }

        log.info("saveTask: ${task}")
    }

    @Transactional
    def boolean checkTask(String taskName, String type, String period, List<DbStatus> status) {
        def tasks = DataTransferTask.findAllByTaskNameAndTypeAndPeriodAndStatusInList(taskName, type, period, status)
        log.info("${period} ${type} checkTask(${tasks.size() > 0}) ${taskName} ${status}")
        return tasks.size() > 0
    }

    @Transactional
    def boolean checkTaskByType(String type, String period, List<DbStatus> status) {
        def tasks = DataTransferTask.findAllByTypeAndPeriodAndStatusInList(type, period, status)
        log.info("${period} ${type} checkTask(${tasks.size() > 0}) ${type} ${status}")
        return tasks.size() > 0
    }

    /**
     *
     * @param taskName
     * @param type
     * @param period
     * @param remark
     * @param status
     * @return
     */
    @Transactional
    def boolean checkTaskByRemark(String taskName, String type, String period, String remark, DbStatus status) {
        def task = DataTransferTask.findByTaskNameAndTypeAndPeriod(taskName, type, period)
        def flag = task ? (status.toString() == task.status && remark == task.remark) : false
        if (!task) {
            def today = DateTime.now()
            task = new DataTransferTask()
            task.setTaskName(taskName)
            task.setType(type)
            task.setStatus(DbStatus.INIT.toString())
            task.setPeriod(today.toString("yyyy-MM-dd"))
            task.setRemark(remark)
            task.setCreateDate(today.toDate())
            task.setUpdateDate(today.toDate())
            task.save(flush: true)
        }
        log.info("${period} ${type} checkTaskByRemark(${flag}) ${taskName} ${status}:${task?.status} ${remark}:${task?.remark}")
        return flag
    }

    @Transactional
    def boolean checkTaskByTypeAndCreateDate(String type, String period, List<DbStatus> status, Date lowerCreateDate, Date upperCreateDate) {
        def tasks = DataTransferTask.findAllByTypeAndPeriodAndStatusInListAndCreateDateBetween(type, period, status, lowerCreateDate, upperCreateDate)
        log.info("${period} ${type} checkTask(${tasks.size() > 0}) ${type} ${status}")
        return tasks.size() > 0
    }
}
