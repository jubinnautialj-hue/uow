package consumer.group

import com.convertlab.cd.kafka.KafkaConsumerManager
import constants.Constants
import grails.converters.JSON
import org.joda.time.DateTime
import org.joda.time.format.DateTimeFormat
import org.springframework.beans.factory.annotation.Value

class UserCarFileDataService extends KafkaConsumerManager {
    @Value('${kafkaServer.bootstrap.servers}')
    String bootstrapServers

    @Value('${kafkaServer.user_car.topic}')
    String topic

    @Value('${kafkaServer.user_car.groupId}')
    String groupId

    @Value('${kafkaServer.user_car.numConsumers}')
    Integer numConsumers

    def redisService

    def clApiService

    @Override
    void processKafkaMessage(String key, Map message) {
        def datas = message.datas
        if (datas instanceof Map) {
            datas = [message.datas]
        }
        try {
            datas.each { data ->
                if (data) {
                    log.info("[UserCarLog]Record:${data}")
                    def customerId
                    if (data.useridtype == "openid") {
                        def cdmIdentityInfo = clApiService.getCustomerIdentity(Constants.IDENTITY_OPENID, data.userid)
                        String cdmIdentityInfoStr = cdmIdentityInfo.toString()
                        log.info("[UserCarLog]openId:${data.userid} getCustomer:${cdmIdentityInfo} customerStr:${cdmIdentityInfoStr}")
                        if (cdmIdentityInfoStr.indexOf(Constants.IDENTITY_OPENID.toString()) >= 0) {
                            customerId = cdmIdentityInfo[0].customerId
                        } else {
                            def customerIdentities = []
                            if (data.userid) {
                                def identity = [:]
                                identity.identityType = Constants.IDENTITY_OPENID
                                identity.identityValue = data.userid
                                customerIdentities.add(identity)
                            }
                            def customer = [:]
                            def requestData = [customer: customer, customerIdentities: customerIdentities]
                            def identities = clApiService.addCustomerAndIdentities(requestData)
                            customerId = identities.id
                            log.info("[UserCarLog]openId:${data.userid} requestData:${requestData} customerId:${customerId}")
                        }
                    } else if (data.useridtype == "phonenumber") {
                        def cdmIdentityInfo = clApiService.getCustomerIdentity(Constants.IDENTITY_MOBILE, data.userid)
                        String cdmIdentityInfoStr = cdmIdentityInfo.toString()
                        log.info("[UserCarLog]mobile:${data.userid} getCustomer:${cdmIdentityInfo} customerStr:${cdmIdentityInfoStr}")
                        if (cdmIdentityInfoStr.indexOf(Constants.IDENTITY_MOBILE.toString()) >= 0) {
                            customerId = cdmIdentityInfo[0].customerId
                            def customer = [mobile: data.userid]
                            clApiService.updateCustomerInfo(customerId, customer)
                            log.info("[UserCarLog]mobile:${data.userid} customerId:${customerId}")
                        } else {
                            def customerIdentities = []
                            if (data.userid) {
                                def identity = [:]
                                identity.identityType = Constants.IDENTITY_MOBILE
                                identity.identityValue = data.userid
                                customerIdentities.add(identity)
                            }
                            def customer = [mobile: data.userid]
                            def requestData = [customer: customer, customerIdentities: customerIdentities]
                            def identities = clApiService.addCustomerAndIdentities(requestData)
                            customerId = identities.id
                            log.info("[UserCarLog]mobile:${data.userid} requestData:${requestData} customerId:${customerId}")
                        }
                    }
                    def dateStr = DateTime.now().toString("yyyy-MM-dd HH:mm:ss");
                    def eventDate = DateTime.parse(dateStr, DateTimeFormat.forPattern("yyyy-MM-dd HH:mm:ss")).toString()

                    if (data.eventid == "c_usercar_wx_landingpage") {
                        def eventMap = [identityType: "wechat", identityValue: data.userid, event: "c_usercar_wx_landingpage",
                                        date        : eventDate, c_send_time: DateTime.parse(data.context.c_send_time, DateTimeFormat.forPattern("yyyy-MM-dd HH:mm:ss")).plusHours(-8).toString()]
                        def eventResult = clApiService.pushCustomerEvent(eventMap)
                        log.info("[UserCarLog]EventMap:${eventMap as JSON} EventResult:${eventResult as JSON}")

                    }

                    if (data.eventid == "c_usercar_sms_landingpage") {
                        def eventMap = [identityType: "mobile", identityValue: data.userid, event: "c_usercar_sms_landingpage",
                                        date        : eventDate, c_send_time: DateTime.parse(data.context.c_send_time, DateTimeFormat.forPattern("yyyy-MM-dd HH:mm:ss")).plusHours(-8).toString()]
                        def eventResult = clApiService.pushCustomerEvent(eventMap)
                        log.info("[UserCarLog]EventMap:${eventMap as JSON} EventResult:${eventResult as JSON}")
                    }
                }
            }
        } catch (Exception e) {
            log.error("[UserCarLog]customerException:${e.message}", e)
        }
    }
}
