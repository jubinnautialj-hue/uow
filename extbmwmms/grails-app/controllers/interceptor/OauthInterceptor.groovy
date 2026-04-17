package interceptor

import grails.converters.JSON
import groovy.transform.CompileStatic

/*
 * Created by zdg on 2019/7/31 上午11:40
 * 触达适配系统   请求公共参数
 * ${url}/${type}/${scenario}?appId=${appId}&${timestamp}&signature=${signature}* */
@CompileStatic
class OauthInterceptor {

    def commonService

    public OauthInterceptor() {

        match(controller: ~/(message)/)
                .except(uri:"/dist/**")
                .except(uri:"/scripts/**")
                .except(uri:"/public/**")
                .except(uri:"/static/**")
                .except(uri: "/setting")
    }

    boolean before() {
        return true
    }


    boolean after() { true }

    void afterView() {
        // no-op
    }
}
