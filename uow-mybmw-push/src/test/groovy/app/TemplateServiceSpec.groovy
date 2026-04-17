package app

import grails.converters.JSON
import grails.testing.services.ServiceUnitTest
import spock.lang.Specification

class TemplateServiceSpec extends Specification implements ServiceUnitTest<TemplateService>{

    def setup() {
    }

    def cleanup() {
    }

    void "test something"() {
        //when 关键字用来描述测试方法
        when:
        //service 为 测试Service

        def template = service.testMethod("2","323");

        //then 关键字用来描述测试结果
        then:
        println "1111";
    }
}
