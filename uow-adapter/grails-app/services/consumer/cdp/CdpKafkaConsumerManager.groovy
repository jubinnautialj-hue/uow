package consumer.cdp

abstract class CdpKafkaConsumerManager {
    abstract void init();

    abstract void processKafkaMessage(def records);
}
