package consumer.group

import com.convertlab.cd.kafka.KafkaConsumerManager
import common.AES
import constants.Constants
import grails.converters.JSON
import org.joda.time.DateTime
import org.joda.time.format.DateTimeFormat
import org.springframework.beans.factory.annotation.Value

class MessageSendFileDataService extends KafkaConsumerManager {

    @Value('${kafkaServer.bootstrap.servers}')
    String bootstrapServers

    @Value('${kafkaServer.message_send.topic}')
    String topic

    @Value('${kafkaServer.message_send.groupId}')
    String groupId

    @Value('${kafkaServer.message_send.numConsumers}')
    Integer numConsumers

    @Value('${convertlab.mobileKey}')
    String mobileKey

    @Value('${logFilePath}')
    String logFilePath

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
                    log.info("[MessageSendLog]Record:${data}")

                    def cdmIdentityInfo = clApiService.getCustomerIdentity(Constants.IDENTITY_COPID, data.c_copid)
                    String cdmIdentityInfoStr = cdmIdentityInfo.toString()
                    log.info("[MessageSendLog]copid:${data.c_copid} getCustomer:${cdmIdentityInfo} customerStr:${cdmIdentityInfoStr}")
                    def customerId
                    if (cdmIdentityInfoStr.indexOf("c_copid") >= 0) {
                        //有copid
                        customerId = cdmIdentityInfo[0].customerId

                        //根据customerId 查询客户所有身份
                        def copIdentityInfo = clApiService.getCustomerIdentityByCustomerId(customerId)
                        String copIdentityInfoStr = copIdentityInfo.toString()

                        if (data.c_unionid) {
                            if (copIdentityInfoStr.indexOf(Constants.IDENTITY_UNIONID.toString()) < 0) {
                                def unionCustomerId = getUnionCustomerId(data.c_unionid)
                                if (!unionCustomerId) {
                                    def customerIdentity = [customerId: customerId, identityType: Constants.IDENTITY_UNIONID, identityValue: data.c_unionid]
                                    def identities = clApiService.addCustomerIdentity(customerIdentity)
                                    log.info("[MessageSendLog]addunionId:${data.c_unionid} customerIdentity:${customerIdentity} identities:${identities}")
                                } else if (unionCustomerId != customerId) {
                                    log.warn("existsUnionIdIsDifferent,customerId:$customerId,dataUnionid:$data.c_unionid")
                                    return
                                }
                            } else {
                                if (copIdentityInfoStr.indexOf(data.c_unionid) >= 0) {
                                    log.info("[MessageSendLog]unionIdIsidentical:$customerId")
                                } else {
                                    log.warn("[MessageSendLog]existsUnionIdIsDifferent,customerId:$customerId,copIdentity:$copIdentityInfoStr,dataUnionid:$data.c_unionid")
                                    return
                                }
                            }
                        }

                        if (data.c_openid) {
                            if (copIdentityInfoStr.indexOf(Constants.IDENTITY_OPENID2.toString()) < 0) {
                                def openCustomerId = getOpenCustomerId(data.c_openid)
                                if (!openCustomerId) {
                                    def customerOpenIdentity = [customerId: customerId, identityType: Constants.IDENTITY_OPENID2, identityValue: data.c_openid]
                                    def openIdentities = clApiService.addCustomerIdentity(customerOpenIdentity)
                                    log.info("[MessageSendLog]addopenId:${data.c_openid} customerIdentity:${customerOpenIdentity} identities:${openIdentities}")
                                } else if (openCustomerId != customerId) {
                                    log.warn("[MessageSendLog]existsOpenIdIsDifferent,customerId:$customerId,dataOpenid:$data.c_openid")
                                    return
                                }
                            } else {
                                if (copIdentityInfoStr.indexOf(data.c_openid) >= 0) {
                                    log.info("[MessageSendLog]openIdIsidentical:$customerId")
                                } else {
                                    log.warn("[MessageSendLog]existsOpenIdIsDifferent,customerId:$customerId,copIdentity:$copIdentityInfoStr,dataOpenid:$data.c_openid")
                                    return
                                }
                            }
                        }
                        //根据customerId 查询所有属性
                        ismobileChange(data, customerId)
                        //更新属性
                        def name = getName(data)
                        def customer = [mobile: data.c_phone, name: name, attr: [attr8: data.c_lastname, attr20: data.c_copid]]
                        clApiService.updateCustomerInfo(customerId, customer)
                        log.info("[MessageSendLog]Updatebycopid:${data.c_copid} customerId:${customerId}")
                    } else {
                        //无copid 用unionid做判断
                        def unionIdentityInfo = clApiService.getCustomerIdentity(Constants.IDENTITY_UNIONID, data.c_unionid)
                        String unionIdentityInfoStr = unionIdentityInfo.toString()
                        log.info("[MessageSendLog]unionid:${data.c_unionid} getCustomer:${unionIdentityInfo} customerStr:${unionIdentityInfoStr}")
                        if (unionIdentityInfoStr.indexOf(Constants.IDENTITY_UNIONID.toString()) >= 0) {
                            //有unionid身份

                            customerId = unionIdentityInfo[0].customerId
                            //根据customerId 查询客户所有身份
                            def copIdentityInfo = clApiService.getCustomerIdentityByCustomerId(customerId)
                            String copIdentityInfoStr = copIdentityInfo.toString()

                            //根据openId查询customerId 如果 openCustomerId 为空新增身份,如果两个customerId不相等入异常
                            if (data.c_openid) {
                                if (copIdentityInfoStr.indexOf(Constants.IDENTITY_OPENID2.toString()) < 0) {
                                    def openCustomerId = getOpenCustomerId(data.c_openid)
                                    if (!openCustomerId) {
                                        def customerOpenIdentity = [customerId: customerId, identityType: Constants.IDENTITY_OPENID2, identityValue: data.c_openid]
                                        def openIdentities = clApiService.addCustomerIdentity(customerOpenIdentity)
                                        log.info("[MessageSendLog]addopenId:${data.c_openid} customerIdentity:${customerOpenIdentity} identities:${openIdentities}")
                                    } else if (openCustomerId != customerId) {
                                        log.warn("[MessageSendLog]existsOpenIdIsDifferent,customerId:$customerId,copIdentity:$copIdentityInfoStr,dataOpenid:$data.c_openid")
                                        return
                                    }
                                } else {
                                    if (copIdentityInfoStr.indexOf(data.c_openid) >= 0) {
                                        log.info("[MessageSendLog]openIdIsidentical:$customerId")
                                    } else {
                                        log.warn("[MessageSendLog]existsOpenIdIsDifferent,customerId:$customerId,copIdentity:$copIdentityInfoStr,dataOpenid:$data.c_openid")
                                        return
                                    }
                                }
                            }
                            //新增copid身份
                            def customerIdentity = [customerId: customerId, identityType: Constants.IDENTITY_COPID, identityValue: data.c_copid]
                            def identities = clApiService.addCustomerIdentity(customerIdentity)
                            log.info("[MessageSendLog]addcopId:${data.c_copid} customerIdentity:${customerIdentity} identities:${identities}")

                            ismobileChange(data, customerId)
                            def name = getName(data)
                            def customer = [mobile: data.c_phone, name: name, attr: [attr8: data.c_lastname, attr20: data.c_copid]]
                            clApiService.updateCustomerInfo(customerId, customer)
                            log.info("[MessageSendLog]Updatebyunionid:${data.c_unionid} customerId:${customerId}")
                        } else {
                            def name = getName(data)
                            def customer = [mobile: data.c_phone, name: name, attr: [attr8: data.c_lastname, attr20: data.c_copid]]
                            def customerIdentities = []
                            if (data.c_copid) {//copId 身份
                                def identity = [:]
                                identity.identityType = Constants.IDENTITY_COPID
                                identity.identityValue = data.c_copid
                                customerIdentities.add(identity)
                            }
                            if (data.c_openid) {//OPENID 身份
                                def identity = [:]
                                identity.identityType = Constants.IDENTITY_OPENID2
                                identity.identityValue = data.c_openid
                                customerIdentities.add(identity)
                            }
                            if (data.c_unionid) {//UNIONID 身份
                                def identity = [:]
                                identity.identityType = Constants.IDENTITY_UNIONID
                                identity.identityValue = data.c_unionid
                                customerIdentities.add(identity)
                            }
                            def requestData = [customer: customer, customerIdentities: customerIdentities]
                            def identities = clApiService.addCustomerAndIdentities(requestData)
                            customerId = identities.id
                            log.info("[MessageSendLog]addcopid:${data.c_copid} requestData:${requestData} customerId:${customerId}")
                        }
                    }

                    def dateStr = DateTime.now().toString("yyyy-MM-dd HH:mm:ss");
                    def eventDate = DateTime.parse(dateStr, DateTimeFormat.forPattern("yyyy-MM-dd HH:mm:ss")).toString()

                    if (data.eventid == "c_rss_send_successfully") {
                        def eventMap = [identityType: "c_copid", identityValue: data.c_copid, event: "c_rss_send_successfully",
                                        date        : eventDate, c_brand: data.c_brand, c_send_time: DateTime.parse(data.c_send_time, DateTimeFormat.forPattern("yyyy-MM-dd HH:mm:ss")).plusHours(-8).toString()]

                        def eventResult = clApiService.pushCustomerEvent(eventMap)
                        log.info("[MessageSendLog]EventMap:${eventMap as JSON} EventResult:${eventResult as JSON}")
                    }

                    if (data.eventid == "c_afs_h5_book_successfully") {
                        def eventMap = [identityType   : "c_copid", identityValue: data.c_copid, date: eventDate, event: "c_afs_h5_book_successfully",
                                        c_campaign_name: data.c_campaign_name, c_coupon_name: data.c_coupon_name,
                                        c_brand        : data.c_brand, c_dealer_name: data.c_dealer_name, c_dealer_add: data.c_dealer_add,
                                        c_dealer_phone : data.c_dealer_phone, c_dealer_id: data.c_dealer_id,
                                        c_send_time    : DateTime.parse(data.c_send_time, DateTimeFormat.forPattern("yyyy-MM-dd HH:mm:ss")).plusHours(-8).toString()]
                        def eventResult = clApiService.pushCustomerEvent(eventMap)
                        log.info("[MessageSendLog]EventMap:${eventMap as JSON} EventResult:${eventResult as JSON}")
                    }

                    if (data.eventid == "c_afs_h5_get_successfully") {
                        def eventMap = [identityType   : "c_copid", identityValue: data.c_copid, date: eventDate, event: "c_afs_h5_get_successfully",
                                        c_campaign_name: data.c_campaign_name, c_coupon_name: data.c_coupon_name,
                                        c_brand        : data.c_brand, c_url: data.c_url,
                                        c_send_time    : DateTime.parse(data.c_send_time, DateTimeFormat.forPattern("yyyy-MM-dd HH:mm:ss")).plusHours(-8).toString()]
                        def eventResult = clApiService.pushCustomerEvent(eventMap)
                        log.info("[MessageSendLog]EventMap:${eventMap as JSON} EventResult:${eventResult as JSON}")
                    }

                    if (data.eventid == "c_usedcar_h5_book_successfully") {
                        def eventMap = [identityType  : "c_copid", identityValue: data.c_copid, date: eventDate, event: "c_usedcar_h5_book_successfully",
                                        c_brand       : data.c_brand, c_dealer_name: data.c_dealer_name, c_dealer_add: data.c_dealer_add,
                                        c_dealer_phone: data.c_dealer_phone, c_dealer_id: data.c_dealer_id,
                                        c_send_time   : DateTime.parse(data.c_send_time, DateTimeFormat.forPattern("yyyy-MM-dd HH:mm:ss")).plusHours(-8).toString()]
                        def eventResult = clApiService.pushCustomerEvent(eventMap)
                        log.info("[MessageSendLog]EventMap:${eventMap as JSON} EventResult:${eventResult as JSON}")
                    }

                    if (data.eventid == "c_usedcar_h5_get_successfully") {
                        def eventMap = [identityType: "c_copid", identityValue: data.c_copid, date: eventDate, event: "c_usedcar_h5_get_successfully",
                                        c_brand     : data.c_brand, c_url: data.c_url, c_coupon_name: data.c_coupon_name,
                                        c_send_time : DateTime.parse(data.c_send_time, DateTimeFormat.forPattern("yyyy-MM-dd HH:mm:ss")).plusHours(-8).toString()]
                        def eventResult = clApiService.pushCustomerEvent(eventMap)
                        log.info("[MessageSendLog]EventMap:${eventMap as JSON} EventResult:${eventResult as JSON}")
                    }

                    if (data.eventid == "c_afs_wx_book_successfully") {
                        def eventMap = [identityType : "c_copid", identityValue: data.c_copid, date: eventDate, event: "c_afs_wx_book_successfully",
                                        c_brand      : data.c_brand, c_campaign_name: data.c_campaign_name, c_coupon_name: data.c_coupon_name,
                                        c_dealer_name: data.c_dealer_name, c_dealer_add: data.c_dealer_add, c_dealer_phone: data.c_dealer_phone, c_dealer_id: data.c_dealer_id,
                                        c_send_time  : DateTime.parse(data.c_send_time, DateTimeFormat.forPattern("yyyy-MM-dd HH:mm:ss")).plusHours(-8).toString()]
                        def eventResult = clApiService.pushCustomerEvent(eventMap)
                        log.info("[MessageSendLog]EventMap:${eventMap as JSON} EventResult:${eventResult as JSON}")
                    }


                    if (data.eventid == "c_afs_wx_get_successfully") {
                        def eventMap = [identityType   : "c_copid", identityValue: data.c_copid, date: eventDate, event: "c_afs_wx_get_successfully",
                                        c_campaign_name: data.c_campaign_name, c_coupon_name: data.c_coupon_name,
                                        c_send_time    : DateTime.parse(data.c_send_time, DateTimeFormat.forPattern("yyyy-MM-dd HH:mm:ss")).plusHours(-8).toString()]
                        def eventResult = clApiService.pushCustomerEvent(eventMap)
                        log.info("[MessageSendLog]EventMap:${eventMap as JSON} EventResult:${eventResult as JSON}")
                    }

                    if (data.eventid == "c_usedcar_wx_book_successfully") {
                        def eventMap = [identityType  : "c_copid", identityValue: data.c_copid, date: eventDate, event: "c_usedcar_wx_book_successfully",
                                        c_brand       : data.c_brand, c_dealer_name: data.c_dealer_name, c_dealer_add: data.c_dealer_add,
                                        c_dealer_phone: data.c_dealer_phone, c_dealer_id: data.c_dealer_id,
                                        c_send_time   : DateTime.parse(data.c_send_time, DateTimeFormat.forPattern("yyyy-MM-dd HH:mm:ss")).plusHours(-8).toString()]
                        def eventResult = clApiService.pushCustomerEvent(eventMap)
                        log.info("[MessageSendLog]EventMap:${eventMap as JSON} EventResult:${eventResult as JSON}")
                    }

                    if (data.eventid == "c_usedcar_wx_get_successfully") {
                        def eventMap = [identityType: "c_copid", identityValue: data.c_copid, date: eventDate, event: "c_usedcar_wx_get_successfully",
                                        c_brand     : data.c_brand,
                                        c_send_time : DateTime.parse(data.c_send_time, DateTimeFormat.forPattern("yyyy-MM-dd HH:mm:ss")).plusHours(-8).toString()]
                        def eventResult = clApiService.pushCustomerEvent(eventMap)
                        log.info("[MessageSendLog]EventMap:${eventMap as JSON} EventResult:${eventResult as JSON}")
                    }

                    if (data.eventid == "c_recall_book_successfully") {
                        def dealer_add
                        def postcode
                        if (data.c_dealer_add.indexOf("，") >= 0) {
                            dealer_add = data.c_dealer_add.split("，")[0]
                            postcode = data.c_dealer_add.split("，")[1]
                        } else {
                            dealer_add = data.c_dealer_add.split(",")[0]
                            postcode = data.c_dealer_add.split(",").length > 1 ? data.c_dealer_add.split(",")[1] : null
                        }
                        def eventMap = [identityType  : "c_copid", identityValue: data.c_copid, date: eventDate, event: "c_recall_book_successfully",
                                        c_brand       : data.c_brand, c_dealer_id: data.c_dealer_id, c_dealer_name: data.c_dealer_name, c_dealer_add: dealer_add,
                                        c_dealer_phone: data.c_dealer_phone, c_dealer_postcode: postcode, c_reservation_time: data.c_reservation_time,
                                        c_send_time   : DateTime.parse(data.c_send_time, DateTimeFormat.forPattern("yyyy-MM-dd HH:mm:ss")).plusHours(-8).toString()]
                        def eventResult = clApiService.pushCustomerEvent(eventMap)
                        log.info("[MessageSendLog]EventMap:${eventMap as JSON} EventResult:${eventResult as JSON}")
                    }

                    if (data.eventid == "c_recall_cancel_successfully") {
                        def eventMap = [identityType: "c_copid", identityValue: data.c_copid, date: eventDate, event: "c_recall_cancel_successfully",
                                        c_brand     : data.c_brand,
                                        c_send_time : DateTime.parse(data.c_send_time, DateTimeFormat.forPattern("yyyy-MM-dd HH:mm:ss")).plusHours(-8).toString()]
                        def eventResult = clApiService.pushCustomerEvent(eventMap)
                        log.info("[MessageSendLog]EventMap:${eventMap as JSON} EventResult:${eventResult as JSON}")
                    }
                }
            }
        } catch (Exception e) {
            log.error("[MessageSendLog]customerException:${e.message}", e)
        }
    }

    def getOpenCustomerId(def openid) {
        def customerId
        def openIdentityInfo = clApiService.getCustomerIdentity(Constants.IDENTITY_OPENID2, openid)
        String openIdentityInfoStr = openIdentityInfo.toString()
        if (openIdentityInfoStr.indexOf(Constants.IDENTITY_OPENID2.toString()) >= 0) {
            customerId = openIdentityInfo[0].customerId
        }
        return customerId
    }

    def getUnionCustomerId(def unionid) {
        def customerId
        def unionIdentityInfo = clApiService.getCustomerIdentity(Constants.IDENTITY_UNIONID, unionid)
        String unionIdentityInfoStr = unionIdentityInfo.toString()
        if (unionIdentityInfoStr.indexOf(Constants.IDENTITY_UNIONID.toString()) >= 0) {
            customerId = unionIdentityInfo[0].customerId
        }
        return customerId
    }

    //判断手机号是否有更改
    def ismobileChange(def data, def customerId) {
        def customerAttribute = clApiService.getCustomer(customerId)
        def mobile = customerAttribute.mobile
        def aec = new AES(mobileKey)
        mobile = aec.decrypt(mobile)
        if (mobile != data.c_phone) {
            log.warn("[MessageSendLog]updateMobile-From:$mobile To:$data.c_phone")
        }
    }

    def getName(data) {
        def name
        if (data.c_lastname) {
            name = data.c_lastname
        }
        if (data.c_firstname) {
            name += data.c_firstname
        }
        return name
    }
}
