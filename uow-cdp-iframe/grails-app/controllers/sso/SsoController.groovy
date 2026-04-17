package sso

import common.Constants
import common.EncryptUtil
import grails.converters.JSON

class SsoController {

    def ssoService

    def getToken() {
        def data = request.JSON
        if (!(data instanceof Map)) {
            log.warn("data must be a Map!")
            def errorCode = [error_code: 400, errmsg: 'data must be a Map!']
            render errorCode as JSON
            return
        }
        if (!(data.user && data.password)) {
            log.warn("Request failed!")
            def errorCode = [errcode: 400, errmsg: 'data Request Must fill in!']
            render errorCode as JSON
            return
        }
        def appId = EncryptUtil.decrypt(data.user, Constants.CDP_DECRYPT_KEY)
        def appSecret = EncryptUtil.decrypt(data.password, Constants.CDP_DECRYPT_KEY)

        if (!(appId && appSecret)) {
            log.warn("Request failed!")
            def errorCode = [errcode: 400, errmsg: 'data Request warn!']
            render errorCode as JSON
            return
        }

        log.info("==request /cdp_iframe/getToken: ${data as JSON}")
        try {
            def value = ssoService.getToken(appId, appSecret)
            render value
        } catch (Exception e) {
            def errorCode = [errcode: 400, errmsg: 'data Request warn!']
            render errorCode as JSON
        }
    }


    def createAccount() {
        def header = request.getHeader("access_toke")

        if (!header) {
            log.warn("Request failed!")
            def errorCode = [errcode: 400, errmsg: 'access_toke Must fill in!']
            render errorCode as JSON
            return
        }

        def request = request.JSON

        if (!(request instanceof Map)) {
            log.warn("data must be a Map!")
            def errorCode = [errcode: 400, errmsg: 'data must be a Map!']
            render errorCode as JSON
            return
        }

        if (!request.data) {
            log.warn("Request failed!")
            def errorCode = [errcode: 400, errmsg: 'data Request Must fill in!']
            render errorCode as JSON
            return
        }

        def decrypt = EncryptUtil.decrypt(request.data, Constants.CDP_DECRYPT_KEY)
        if (!decrypt) {
            log.warn("Request failed!")
            def errorCode = [errcode: 400, errmsg: 'data Request warn!']
            render errorCode as JSON
            return
        }
        log.info("==request /cdp_iframe/createAccount: ${request as JSON}, ${decrypt}")
        def value = ssoService.createAccount(header, decrypt)

        if (value.id) {
            def errorCode = [errcode: 200, errmsg: 'SUCCESS']
            render errorCode as JSON
            return
        }
        render value as JSON
        return

    }

    def sign() {
        def sign = ssoService.composeSign()
        render sign as JSON
    }
}
