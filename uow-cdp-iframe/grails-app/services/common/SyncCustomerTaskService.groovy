package common

import grails.gorm.transactions.Transactional
import iframe.SyncCustomerTask
import org.springframework.beans.factory.annotation.Value

class SyncCustomerTaskService {

    @Value('${uow.tenantId}')
    Integer tenantId

    @Transactional
    def boolean checkTaskByRemark(segmentId, listId, remark, DbStatus status) {
        def task = SyncCustomerTask.findBySegmentIdAndListIdAndStatusAndTenantId(segmentId, listId, status, tenantId)
        def flag = task ? (status.toString() == task.status && remark == task.remark) : false
        if (!flag) {
            task.setRemark(remark)
            task.save(flush: true)
        }
        log.info("${segmentId},${listId} checkTaskByRemark(${flag}):${task?.remark}")
        return flag
    }
}
