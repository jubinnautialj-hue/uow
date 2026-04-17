package interceptor

import grails.converters.JSON

/*
 * Created by zdg on 2019/7/31 上午11:40
 * 触达适配系统   请求公共参数
 * ${url}/${type}/${scenario}?appId=${appId}&${timestamp}&signature=${signature}* */

class OauthInterceptor {

    def commonService

    public OauthInterceptor() {

        match(controller: ~/(message)/)
                .except(uri:"/dist/**")
                .except(uri:"/scripts/**")
                .except(uri:"/public/**")
                .except(uri:"/static/**")
                .except(controller: 'ping', action: 'pong')
//        match(controller: ~/(template)/)

        /* matchAll()
                 .except(controller: "oauth")
                 .except(controller: 'error')
                 .except(controller: "ping")
                 .except(uri: "/static/**")
        */
    }

    boolean before() {
        //校验参数
        def validateParamsResult = commonService.validateParams(params, ["appId", "timestamp", "signature"])
        if (validateParamsResult.error) {
            log.info("validate params failed :$validateParamsResult")
            render validateParamsResult as JSON
            return false
        }

        def appId = params.appId
        def signature = params.signature
        def timestamp = params.timestamp
        def validateSecretResult = commonService.validateSecret(appId, signature, timestamp)
        if (validateSecretResult.error) {
            log.info("validate secret failed :$validateSecretResult")
            render validateSecretResult as JSON
            return false
        }
        return true
    }


    boolean after() { true }

    void afterView() {
        // no-op
    }
}
