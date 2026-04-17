package m2coupon

import com.convertlab.rest.HttpClient
import org.joda.time.DateTimeZone

class BootStrap {
    def uowCouponConsumerService
    def m2KafkaProducerService
    def m2CouponConsumerService
    def m2CouponNoticeConsumerService
    def cdpCouponConsumerService
    def redisService
    def cdpM2CouponConsumerService
    def init = { servletContext ->
        log.info("=== bootstrap ===")
        HttpClient.service = 'uow-m2-coupon'
        DateTimeZone.setDefault(DateTimeZone.UTC)
        TimeZone.setDefault(TimeZone.getTimeZone('UTC'))
        m2KafkaProducerService.init()
        log.info("redisStart")
        redisService.init()
        log.info("redisEnd")
        new Thread(new Runnable() {
            @Override
            public void run() {
                m2CouponConsumerService.init()
            }
        }).start();
        log.info("m2CouponServiceStart")
        new Thread(new Runnable() {
            @Override
            public void run() {
                m2CouponNoticeConsumerService.init()
            }
        }).start();
        log.info("m2CouponNoticeServiceStart")
        new Thread(new Runnable() {
            @Override
            public void run() {
                cdpCouponConsumerService.init()
            }
        }).start();
        log.info("cdpCouponServiceStart")
        uowCouponConsumerService.start()
        cdpM2CouponConsumerService.start()
    }

    def destroy = {
        uowCouponConsumerService.shutdown()
        cdpM2CouponConsumerService.shutdown()
    }
}
