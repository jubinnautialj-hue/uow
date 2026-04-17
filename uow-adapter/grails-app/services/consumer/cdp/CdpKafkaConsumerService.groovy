package consumer.cdp

class CdpKafkaConsumerService {
    def messageSendDataService
    def voucherEventDataService
    def ubrDataService

    void start() {
        new Thread(new Runnable() {
            @Override
            void run() {
                messageSendDataService.init()
            }
        }).start();
        new Thread(new Runnable() {
            @Override
            void run() {
                voucherEventDataService.init()
            }
        }).start();
        new Thread(new Runnable() {
            @Override
            void run() {
                ubrDataService.init()
            }
        }).start();
    }
}
