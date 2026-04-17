package mock

import grails.converters.JSON


class MyBMWController {

    def sendUowNotification() {
        def data = request.JSON
        log.info("send_uow_notification with data: ${data as JSON}")
        render ([code: 0, data: null, msg: "操作成功", sussess: true] as JSON)
    }

    def batchSendUowNotification() {
        def data = request.JSON
        log.info("batch_send_uow_notification with data: ${data as JSON}")
        render ([code: 0, data: null, msg: "操作成功", sussess: true] as JSON)
    }
}
