package banner

import grails.converters.JSON
import org.joda.time.DateTimeZone

class BootStrap {

    def kafkaDeclarer
    def kafkaProducerService
    def refreshModelCacheService

    def init = { servletContext ->
        DateTimeZone.setDefault(DateTimeZone.UTC)
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"))

        kafkaDeclarer.run()
        kafkaProducerService.init()
        refreshModelCacheService.start()

        JSON.registerObjectMarshaller(Date) {
            return it?.format("yyyy-MM-dd'T'HH:mm:ss'Z'")
        }
    }

    def destroy = {
        refreshModelCacheService.shutdown()
        kafkaProducerService.close()
    }

}
