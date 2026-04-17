package consumer.group

import com.convertlab.cd.kafka.KafkaConsumerManager
import model.PageView
import org.joda.time.format.DateTimeFormat
import org.springframework.beans.factory.annotation.Value

class PageViewFileDataService extends KafkaConsumerManager {

    @Value('${kafkaServer.bootstrap.servers}')
    String bootstrapServers

    @Value('${kafkaServer.page_view.topic}')
    String topic

    @Value('${kafkaServer.page_view.groupId}')
    String groupId

    @Value('${kafkaServer.page_view.numConsumers}')
    Integer numConsumers

    @Value('${kafkaServer.event_map.topic}')
    String eventMapTopic

    def redisService

    def dataConvertorService

    def kafkaProducerService

    @Override
    void processKafkaMessage(String key, Map message) {
        def dates = message.datas
        if (dates instanceof Map) {
            dates = [message.datas]
        }
        try {
            dates.each { record ->
                if (record) {
                    PageView pageView = dataConvertorService.toPageView(record)
                    if (pageView) {
                        //收集批量添加事件信息
                        def externalId = pageView.cdmId + pageView.cl_campaign + pageView.c_viewTime.toString(DateTimeFormat.forPattern("yyyyMMddHHmmss"))
                        def eventDate = pageView.date.toString()
                        def eventMap = [identityType          : "c_cdmid", identityValue: pageView.cdmId, externalId: externalId, date: eventDate, event: "c_1to1_pageview",
                                        c_url                 : pageView.url, c_cl_campaign: pageView.cl_campaign, c_cl_sr: pageView.cl_sr,
                                        c_cl_bid              : pageView.cl_bid, c_cl_cid: pageView.cl_cid, c_cl_tid: pageView.cl_tid,
                                        c_cl_event            : pageView.cl_event, c_cl_pageId: pageView.cl_pageId, c_cl_targetId: pageView.cl_targetId,
                                        c_cl_targetName       : pageView.cl_targetName, c_cl_srt: pageView.cl_srt, c_cl_contentName: pageView.cl_contentName,
                                        c_cl_system_click_link: pageView.cl_system_click_link, c_mz_ca: pageView.mz_ca, c_mz_sp: pageView.mz_sp,
                                        c_mz_kw               : pageView.mz_kw, c_mz_cm: pageView.mz_cm, c_viewTime: pageView.c_viewTime.toString()]
                        log.info("PageView eventMap: ${eventMap.event} ${eventMap}")
                        kafkaProducerService.send(eventMapTopic, UUID.randomUUID(), [datas: eventMap])
                    } else {
                        log.error("UowPageViewRecord:${record} PageViewRecordGetCustomerIdFail")
                    }
                }
            }
        } catch (Exception e) {
            log.error("PageViewConsumerException:${e.message}", e)
        }

    }
}
