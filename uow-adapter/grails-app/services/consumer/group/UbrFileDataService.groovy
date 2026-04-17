package consumer.group

import com.convertlab.cd.kafka.KafkaConsumerManager
import constants.Constants
import grails.converters.JSON
import org.joda.time.DateTime
import org.joda.time.format.DateTimeFormat
import org.springframework.beans.factory.annotation.Value

class UbrFileDataService extends KafkaConsumerManager {

    @Value('${kafkaServer.bootstrap.servers}')
    String bootstrapServers

    @Value('${kafkaServer.ubr.topic}')
    String topic

    @Value('${kafkaServer.ubr.groupId}')
    String groupId

    @Value('${kafkaServer.ubr.numConsumers}')
    Integer numConsumers

    @Value('${logFilePath}')
    String logFilePath

    @Value('${kafkaServer.event_map.topic}')
    String EventMapTopic

    def kafkaProducerService

    def redisService

    def clApiService

    @Override
    void processKafkaMessage(String key, Map message) {
        def data = message.datas
        try {
            if (data) {
                log.info("[UbrLog]Record:${data}")
                def cdmIdentityInfo = clApiService.getCustomerIdentity(Constants.IDENTITY_COPID, data.ubr_copid)
                log.info("[UbrLog]copid:${data.ubr_copid} getCustomer:${cdmIdentityInfo}")
                def parallel = cdmIdentityInfo.stream().filter { a -> a.get("identityType") == Constants.IDENTITY_COPID.toString() }
                        .findAny().isPresent()
                def customerId
                if (parallel) {
                    //有copid
                    customerId = cdmIdentityInfo[0].customerId
                    //根据customerId 查询客户所有身份
                    def copIdentityInfo = clApiService.getCustomerIdentityByCustomerId(customerId)

                    if (data.ubr_unionid) {
                        def present = copIdentityInfo.stream().filter { a -> a.get("identityType") == Constants.IDENTITY_UNIONID.toString() }
                                .findAny().isPresent()
                        if (!present) {
                            def customerOpenIdentity = [customerId: customerId, identityType: Constants.IDENTITY_UNIONID, identityValue: data.ubr_unionid]
                            def openIdentities = clApiService.addCustomerIdentity(customerOpenIdentity)
                            log.info("[UbrLog]unionid:${data.ubr_unionid} customerIdentity:${customerOpenIdentity} identities:${openIdentities}")
                        }
                    }

                    if (data.ubr_openid) {
                        def present = copIdentityInfo.stream().filter { a -> a.get("identityType") == Constants.IDENTITY_OPENID3.toString() }
                                .findAny().isPresent()
                        if (!present) {
                            def customerOpenIdentity = [customerId: customerId, identityType: Constants.IDENTITY_OPENID3, identityValue: data.ubr_openid]
                            def openIdentities = clApiService.addCustomerIdentity(customerOpenIdentity)
                            log.info("[UbrLog]openid:${data.ubr_openid} customerIdentity:${customerOpenIdentity} identities:${openIdentities}")
                        }
                    }

                    def customer = [attr: [attr20: data.ubr_copid]]
                    if (data.ubr_phone) {
                        customer.mobile = data.ubr_phone
                    }
                    clApiService.updateCustomerInfo(customerId, customer)
                    log.info("[UbrLog]Updatebycopid:${data.ubr_copid} customerId:${customerId}")

                } else {
                    //无copid 用unionid做判断
                    def unionIdentityInfo = clApiService.getCustomerIdentity(Constants.IDENTITY_UNIONID, data.ubr_unionid)
                    log.info("[UbrLog]unionid:${data.ubr_unionid} getCustomer:${unionIdentityInfo}")
                    def unionParallel = unionIdentityInfo.stream().filter { a -> a.get("identityType") == Constants.IDENTITY_UNIONID.toString() }
                            .findAny().isPresent()
                    if (unionParallel) {
                        //有unionid身份
                        customerId = unionIdentityInfo[0].customerId
                        //根据customerId 查询客户所有身份
                        def copIdentityInfo = clApiService.getCustomerIdentityByCustomerId(customerId)

                        if (data.ubr_openid) {
                            def present = copIdentityInfo.stream().filter { a -> a.get("identityType") == Constants.IDENTITY_OPENID3.toString() }
                                    .findAny().isPresent()
                            if (!present) {
                                def customerOpenIdentity = [customerId: customerId, identityType: Constants.IDENTITY_OPENID3, identityValue: data.ubr_openid]
                                def openIdentities = clApiService.addCustomerIdentity(customerOpenIdentity)
                                log.info("[UbrLog]openid:${data.ubr_openid} customerIdentity:${customerOpenIdentity} identities:${openIdentities}")
                            }
                        }
                        //新增copId身份
                        def customerIdentity = [customerId: customerId, identityType: Constants.IDENTITY_COPID, identityValue: data.ubr_copid]
                        def identities = clApiService.addCustomerIdentity(customerIdentity)
                        log.info("[UbrLog]addcopId:${data.ubr_copid} customerIdentity:${customerIdentity} identities:${identities}")


                        def customer = [attr: [attr20: data.ubr_copid]]
                        if (data.ubr_phone) {
                            customer.mobile = data.ubr_phone
                        }
                        clApiService.updateCustomerInfo(customerId, customer)
                        log.info("[UbrLog]Updatebyunionid:${data.ubr_copid} customerId:${customerId}")

                    } else {
                        def customer = [mobile: data.ubr_phone, attr: [attr20: data.ubr_copid]]
                        def customerIdentities = []
                        if (data.ubr_copid) {//copId 身份
                            def identity = [:]
                            identity.identityType = Constants.IDENTITY_COPID
                            identity.identityValue = data.ubr_copid
                            customerIdentities.add(identity)
                        }
                        if (data.ubr_openid) {//OPENID 身份
                            def identity = [:]
                            identity.identityType = Constants.IDENTITY_OPENID3
                            identity.identityValue = data.ubr_openid
                            customerIdentities.add(identity)
                        }
                        if (data.ubr_unionid) {//UNIONID 身份
                            def identity = [:]
                            identity.identityType = Constants.IDENTITY_UNIONID
                            identity.identityValue = data.ubr_unionid
                            customerIdentities.add(identity)
                        }
                        def requestData = [customer: customer, customerIdentities: customerIdentities]
                        def identities = clApiService.addCustomerAndIdentities(requestData)
                        customerId = identities.id
                        log.info("[MessageSendLog]addcopid:${data.ubr_copid} requestData:${requestData} customerId:${customerId}")
                    }
                }
                def dateStr = new DateTime(Long.valueOf(data.event_ts)).toString("yyyy-MM-dd HH:mm:ss")
                def eventDate = DateTime.parse(dateStr, DateTimeFormat.forPattern("yyyy-MM-dd HH:mm:ss")).toString()
                def list = ["ubr_phone", "ubr_openid", "ubr_unionid", "ubr_copid", "ubr_send_time", "event_ts"]
                def eventMap = [identityType: "c_copid", identityValue: data.ubr_copid, date: eventDate, c_ubr_send_time: eventDate]
                data.keySet().each { attr ->
                    if (!list.contains(attr)) {
                        if (attr == "eventid") {
                            eventMap.event = "c_" + data.(attr.toString())
                        } else {
                            eventMap.("c_" + (attr.toString())) = data.(attr.toString())
                        }
                    }
                }
                if (eventMap) {
                    log.info("[Ubr]eventMap: ${eventMap.event} ${eventMap as JSON}")
                    kafkaProducerService.send(EventMapTopic, UUID.randomUUID(), [datas: eventMap])
                }
            }
        } catch (Exception e) {
            log.error("UbrException:${e.message}", e)
        }
    }
}
