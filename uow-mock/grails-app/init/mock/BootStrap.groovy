package mock

import com.convertlab.rest.HttpClient
import org.joda.time.DateTimeZone

class BootStrap {

    def init = { servletContext ->
        log.info("=== bootstrap ===")
        HttpClient.service = 'uow-mock'
        DateTimeZone.setDefault(DateTimeZone.UTC)
        TimeZone.setDefault(TimeZone.getTimeZone('UTC'))
    }

    def destroy = {
    }
}
