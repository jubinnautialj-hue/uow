import dashboard.MyCacheService
import grails.testing.services.ServiceUnitTest
import spock.lang.Specification

class TestService extends Specification implements ServiceUnitTest<MyCacheService> {
    void "test"() {
        when:
        def result = service.getFromCache("123", "456")
        then:
        println(result)
    }

}
