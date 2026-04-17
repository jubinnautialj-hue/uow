package mock

import grails.converters.JSON

class MmsController {

    def report() {
        def data = request.JSON
        log.info("messagetemplate with data: ${data as JSON}")
        render([code: 0, data: [], message: "发送成功", ok: true, dataCount: null] as JSON)
    }

    def send() {
        def data = request.JSON
        log.info("send with data: ${data as JSON}")
        render([code: 0, data: [failList: [], taskId: "2281183735235158"], message: "发送成功", ok: true] as JSON)
    }

}
