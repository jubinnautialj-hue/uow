package cdp

class CdpKafkaConsumerService {
    def bmwSeoDataService
    def customerCommunicationDataService
    def afsSpringCampaignService
    def regularCustomerCommunicationDataService
    def teleServiceThirtyV2DataService
    def teleServiceV2DataService

    public void start() {

        new Thread(new Runnable() {
            @Override
            public void run() {
                bmwSeoDataService.init()
            }
        }).start();

        new Thread(new Runnable() {
            @Override
            public void run() {
                customerCommunicationDataService.init()
            }
        }).start();
        new Thread(new Runnable() {
            @Override
            public void run() {
                afsSpringCampaignService.init()
            }
        }).start();
        new Thread(new Runnable() {
            @Override
            public void run() {
                regularCustomerCommunicationDataService.init()
            }
        }).start();
        new Thread(new Runnable() {
            @Override
            public void run() {
                teleServiceThirtyV2DataService.init()
            }
        }).start();
        new Thread(new Runnable() {
            @Override
            public void run() {
                teleServiceV2DataService.init()
            }
        }).start();
    }
}
