package mock

import grails.converters.JSON

class ModalController {

    def messagetemplate() {
        def data = request.JSON
        log.info("messagetemplate with data: ${data as JSON}")
        render([code: 20000, error: false, description: "ok", data: [id: 20, title: data.title, media: data.media, mediaType: data.media, aspectRatio: data.aspectRatio, content: data.content, layout: data.layout, actions: data.actions, actionLayout: data.actionLayout, serviceTypeId: data.serviceTypeId, isEnabled: false, isDeleted: false, createdAt: "2021-08-08T14:42:55.9633407Z", updatedAt: "2021-08-08T14:42:55.9633424Z", deletedAt: null, createdBy: null, updatedBy: null, serviceType: null]] as JSON)
    }

    def message() {
        def data = request.JSON
        log.info("message with data: ${data as JSON}")
        render([code: 20000, error: false, description: "ok", data: [id: 20, templateID: data.templateID, prirotiy: data.prirotiy, popupTime: data.popupTime, serviceTypeId: data.serviceTypeId, brand: data.brand, platform: data.platform, language: data.language, version: data.version, status: 0, startTime: data.startTime, endTime: data.endTime, publishedTime: null, userOriented: false, isEnabled: true, isDeleted: false, createdAt: "2021-08-08T14:42:56.7300442Z", updatedAt: "2021-08-08T14:42:56.7300449Z", deletedAt: null, createdBy: null, updatedBy: null, serviceType: null]] as JSON)
    }

    def usidmapping() {
        def data = request.JSON
        log.info("usidmapping with data: ${data as JSON}")
        render([code: 20000, error: false, description: "ok", data: true] as JSON)
    }

    def publish() {
        def data = request.JSON
        log.info("publish with data: ${data as JSON}")
        render([code: 20000, error: false, description: "ok", data: true] as JSON)
    }

    def disable() {
        def data = request.JSON
        log.info("disable with data: ${data as JSON}")
        render([code: 20000, error: false, description: "ok", data: true] as JSON)
    }

    def upload() {
        def data = request.JSON
        log.info("upload with data: ${data as JSON}")
        render([isSuccess: true, data: [url: "https://mybmwclub-media.bmw-emall.cn/mybmw-public/default/banner/5ab75d55-911b-4f51-867e-0b556f3650d4.jpg"]] as JSON)
    }

    def authtoken() {
        def data = request.JSON
        log.info("authtoken with data: ${data as JSON}")
        render([isSuccess: true, code: 20000, msg: "", result: [accessToken: "NGFiYzViYzAtOGY4OC00NDFmLTgwZDgtYjNjNThhY2NkZTA0XzIwMjEtMDgtMDU=", tokenType: "Bearer", expiresIn: 3600, refreshToken: "YjZmZGJmNjAtMjM1Mi00YWE0LTg1NzQtOTE0MzBjMWJmM2U2XzIwMjEtMDgtMDU=", usid: null, tokenSession: null], errMsg: "", subCode: "", subMsg: ""] as JSON)
    }

}
