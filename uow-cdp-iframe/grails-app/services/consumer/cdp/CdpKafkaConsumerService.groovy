package consumer.cdp

class CdpKafkaConsumerService {

    def asyncSegmentService
    def uowCdmIdChangeService
    def eventNotificationService

    public void start() {
        new Thread(new Runnable() {
            @Override
            public void run() {
                asyncSegmentService.init()
            }
        }).start();
        new Thread(new Runnable() {
            @Override
            public void run() {
                uowCdmIdChangeService.init()
            }
        }).start();
        new Thread(new Runnable() {
            @Override
            public void run() {
                eventNotificationService.init()
            }
        }).start();
    }
}
