package uow.job

class DataTransferTask {

    String taskName
    String type
    String status
    String period
    String content
    String remark

    Date createDate
    Date updateDate

    static constraints = {
    }
}
