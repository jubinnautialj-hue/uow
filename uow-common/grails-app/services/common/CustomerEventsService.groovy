package common

import com.convertlab.rest.HttpClient
import grails.converters.JSON
import org.joda.time.DateTime
import org.joda.time.format.DateTimeFormat
import org.springframework.beans.factory.annotation.Value
import redis.clients.jedis.Jedis

import java.text.SimpleDateFormat


class CustomerEventsService {

    @Value('${uow.serviceUrl}')
    String serviceUrl

    @Value('${nlp.serviceUrl}')
    String nlpServiceUrl

    def uowApiService

    def redisService

    def sendNlp(Map data, tid) {
        log.info("[sendNLP] CustomerEvents start  data:${data as JSON}")
        def task_fetching_key = data.customerId + ":" + data.pageId + ":" + new DateTime().toString("yyyyMMdd")
        try {
            def fetching = false
            redisService.withRedis { Jedis jedis ->
                fetching = jedis.setnx(task_fetching_key, '1') == 0
            }
            if (fetching) {
                log.info("[sendNLP] task fetching, skip! key: ${task_fetching_key}")
                return
            }
            def resp = sendToNlp(data, tid)
            if (resp && resp.code == "100000") {
                redisService.withRedis { Jedis jedis ->
                    jedis.expire(task_fetching_key, 3600 * 24)
                }
            } else {
                redisService.withRedis { Jedis jedis ->
                    jedis.del(task_fetching_key)
                }
            }
            return resp
        } catch (Exception e) {
            log.error("[sendNLP] failed", e)
            return ([error_code: 400, errmsg: e.message] as JSON)
        }
    }

    def sendToNlp(data, tid) {
        def resp = getCustomerEvents(data.customerId, "c_voc_sent_message", data.pageId, tid)
        if (!resp) {
            log.error("[sendNLP] data not found, customerId:${data.customerId}")
            return ([error_code: 400, errmsg: "data not found"])
        }

        log.info("[sendNLP] CustomerEvents customerId:${data.customerId}, formUuid:${data.formUuid}, resp:${resp as JSON}")
        //取cdmid
        def cdmid
        def customerIdsMap = [customerIds: [data.customerId]]
        def identityResp = uowApiService.bulkGetByCustomerId(customerIdsMap)
        identityResp.data.each { identity ->
            if (identity.type == "c_cdmid") {
                cdmid = identity.value
            }
        }

        def args = "${data.formUuid}?rows=1&pageNo=1&distinct=true&sidx=dateCreated&sord=desc&pageUuid=${data.pageId}"
        def formData = uowApiService.getFormData(args, tid)
        def caseScore, allDescription, isFollow
        if (formData && formData.labels) {
            for (def i = 0; i < formData.labels.size(); i++) {
                if (formData.labels.get(i).contains("推荐")) {
                    def score = formData.names.get(i)
                    if (data.get(score)) {
                        caseScore = data.get(score)
                    }
                }
                if (formData.labels.get(i).contains("意见")) {
                    def description = formData.names.get(i)
                    if (data.get(description)) {
                        allDescription = data.get(description)
                    }
                }
                if (formData.labels.get(i).contains("跟进")) {
                    def follow = formData.names.get(i)
                    if (data.get(follow)) {
                        isFollow = data.get(follow) == "需要" ? 1 : 0
                    }
                }
            }
        }

        //计算签名值
        def signature = "3049FC9FE5CC3D4D42086E3B4CFC2CC7"

        //构造发送参数
        def map = [:]
        println resp
        def businessId = data.pageId + data.MESSAGEID
        def caseEndTime = DateTime.parse(data.submitDate, DateTimeFormat.forPattern("yyyy-MM-dd'T'HH:mm:ssZ")).plusHours(8).toString().replace("Z", "").replace("T", " ").substring(0, 19)
        def caseBeginTime = DateTime.parse(resp.lastUpdated, DateTimeFormat.forPattern("yyyy-MM-dd'T'HH:mm:ss.SSSZ")).plusHours(8).toString().replace("Z", "").replace("T", " ").substring(0, 19)
        if (resp.event == "c_invoice_complete") {
            //工单完成事件
            map = [signature: signature, source: "JOYINDEX_OL", timeStamp: new DateTime().getMillis(), data: [businessId: businessId, dealerId: resp.c_placeid, carType: resp.c_brand, carModel: resp.c_e_series_code, handoverData: resp.c_invoice_date == null ? null : DateTime.parse(resp.c_invoice_date, DateTimeFormat.forPattern("yyyy-MM-dd'T'HH:mm:ss.SSSZ")).plusHours(8).toString().replace("Z", "").replace("T", " ").substring(0, 19), businessIdLists: [[idName: "cdmid", idValue: cdmid], [idName: "invoicedeallerid", idValue: resp.c_invoice_dealler_id]], caseBaseInfo: [caseId: businessId, caseType: data.cl_formType, caseBeginTime: caseBeginTime, caseEndTime: caseEndTime, caseScore: caseScore, allDescription: allDescription, isFollow: isFollow]]]
        } else if (resp.event == "c_hand_over_new") {
            //交车事件
            map = [signature: signature, source: "JOYINDEX_OL", timeStamp: new DateTime().getMillis(), data: [businessId: businessId, dealerId: resp.c_placeid, carType: resp.c_brand, carModel: resp.c_eseries, invoiceData: resp.c_hand_over_time == null ? null : DateTime.parse(resp.c_hand_over_time, DateTimeFormat.forPattern("yyyy-MM-dd'T'HH:mm:ss.SSSZ")).plusHours(8).toString().replace("Z", "").replace("T", " ").substring(0, 19), businessIdLists: [[idName: "cdmid", idValue: cdmid], [idName: "retallid", idValue: resp.c_retail_id]], caseBaseInfo: [caseId: businessId, caseType: data.cl_formType, caseBeginTime: caseBeginTime, caseEndTime: caseEndTime, caseScore: caseScore, allDescription: allDescription, isFollow: isFollow]]]
        }

        //调用NLP接口
        log.info("[sendNLP] request body:${map as JSON}, nlpServiceUrl:${nlpServiceUrl}")
        def nlpResp = HttpClient.postForObject(nlpServiceUrl, map)
        log.info("[sendNLP] resp:${nlpResp as JSON}")
        return nlpResp

    }

    //NLP数据回传------
    //sort  lastUpdated
    def getCustomerEvents(customerId, event, uuid, tid) {
        log.info("[sendNLP] getCustomerEvents  start")
        //获取满足事件的信息
        def urlReturnEvent = getCustomerEventsUrlReturn(customerId, event, "lastUpdated")
        log.info("[sendNLP] getCustomerEvents rerurn1 ${urlReturnEvent as JSON}")
        if (urlReturnEvent == null || urlReturnEvent.error != null) {
            return null
        }
        log.info("[sendNLP] url is ${urlReturnEvent as JSON}")
        def map

        //遍历集合 找出最近的一次事件
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSZ", Locale.US)
        urlReturnEvent.data.each { mapList ->
            //事件上的uuid与表单uuid一致
            if (mapList.c_uuid && mapList.c_uuid == uuid) {
                if (map == null) {
                    map = mapList
                } else {
                    if (-1 == dateFormat.parse(map.lastUpdated.replace("Z", "+0000"))
                            .compareTo(dateFormat.parse(mapList.lastUpdated.replace("Z", "+0000")))) {
                        map = mapList
                    }
                }
            }
        }
        log.info("[sendNLP] getCustomerEvents rerurn1 - map ${map as JSON}")

        if (map == null) {
            return null
        }
        //事件判断 工单类型 ---

        log.info("[sendNLP] getCustomerEvents rerurn2  ${map as JSON}")
        def eventAFSMap = null
        def eventAFSMapRetuen = null
        if (map.c_formType != null && (("MINIAFS").equals(map.c_formType) || ("BMWAFS").equals(map.c_formType))) {
            //转换时间- yyyy-MM-dd 时间格式时间
            def dateSubSting = DateTime.parse(map.date, DateTimeFormat.forPattern("yyyy-MM-dd'T'HH:mm:ss.SSSZ"))
                    .plusHours(8).toString().replace("Z", "")
                    .replace("T", " ").substring(0, 19)
            log.info("[sendNLP] AFS dateSubSting  ${dateSubSting}")
            //转换时间- 获取前两天的时间 用于筛选
            def data = DataUtils.transUtcTimeFromDateStr(DataUtils.toString(
                    DataUtils.zeroTime(DataUtils.add(DataUtils.strToDateFormat(dateSubSting), -3)))).toString().substring(0, 11)+"16:00:00.000Z"
            log.info("[sendNLP] AFS data  ${data}")
            //获取满足事件的数据
            def eventAFS = getCustomerEventsUrlReturn(customerId, "c_invoice_complete", "lastUpdated")
            log.info("[sendNLP] AFS resp  ${eventAFS as JSON}")
            if (eventAFS.data.size() == 0) {
                return null
            }
            //第一次筛选 筛选出来满足条件的最后一条时间的数据
            eventAFS.data.each { mapList ->
                //事件上的uuid与表单uuid一致
                if (eventAFSMap == null && data.compareTo(mapList.date) >= 0) {
                    eventAFSMap = mapList
                } else {

                    if (data.compareTo(mapList.date) >= 0 && eventAFSMap.date.compareTo(mapList.date) <= 0) {
                        eventAFSMap = mapList
                    }
                }
            }
            if (eventAFSMap == null) {
                return null
            }
            log.info("[sendNLP] AFS eventAFSMap  ${eventAFSMap as JSON}")
            //第二次筛选 筛选出来满足条件的当天第一条时间的数据
            //时间参数为 第一条筛选的数据时间 eventAFSMap.date
            def substring = DateTime.parse(eventAFSMap.date, DateTimeFormat.forPattern("yyyy-MM-dd'T'HH:mm:ss.SSSZ"))
                    .plusHours(8).toString().replace("Z", "")
                    .replace("T", " ").substring(0, 19)
            log.info("[sendNLP] AFS substring  ${substring}")
            def dataTime = DataUtils.transUtcTimeFromDateStr(DataUtils.toString(DataUtils.zeroTime(DataUtils.add(DataUtils.strToDateFormat(substring),-1)))).toString().substring(0, 11)+"16:00:00.000Z"
            log.info("[sendNLP] AFS dataTime  ${dataTime}")
            //第二次筛选 时间参数为 第一条筛选的数据时间 eventAFSMap.date  零点零分零秒
            //下一个方法 逻辑相同 入参和时间不同
            eventAFS.data.each { mapList ->
                if (eventAFSMapRetuen == null && dataTime.compareTo(mapList.date) <= 0) {
                    eventAFSMapRetuen = mapList
                } else {
                    if (dataTime.compareTo(mapList.date) <= 0 && eventAFSMapRetuen.date.compareTo(mapList.date) >= 0) {
                        eventAFSMapRetuen = mapList
                    }
                }
            }
            log.info("[sendNLP] getCustomerEvents rerurn3 eventAFSMapRetuen ${eventAFSMapRetuen as JSON}")
            return eventAFSMapRetuen
        }

        //事件判断 新车/二手车类型 ---
        log.info("[sendNLP] getCustomerEvents rerurn3  ${map as JSON}")
        def eventCarMap = null
        def eventCarMapRetuen = null
        if (map.c_formType != null && (("MININewCar").equals(map.c_formType) || ("MINIUsedCar").equals(map.c_formType)
                || ("BMWNewCar").equals(map.c_formType) || ("BMWUsedCar").equals(map.c_formType))) {
            def dateSubSting = DateTime.parse(map.date, DateTimeFormat.forPattern("yyyy-MM-dd'T'HH:mm:ss.SSSZ"))
                    .plusHours(8).toString().replace("Z", "")
                    .replace("T", " ").substring(0, 19)
            log.info("[sendNLP] NewCar dateSubSting  ${dateSubSting}")
            def data = DataUtils.transUtcTimeFromDateStr(DataUtils.toString(
                    DataUtils.zeroTime(DataUtils.add(DataUtils.strToDateFormat(dateSubSting), -7)))).toString().substring(0, 11)+"16:00:00.000Z"
            log.info("[sendNLP] NewCar data  ${data}")

            def eventCar = getCustomerEventsUrlReturn(customerId, "c_hand_over_new", "lastUpdated")
            log.info("[sendNLP] getCustomerEvents rerurn3 resp ${eventCar as JSON}")
            if (eventCar.data.size() == 0) {
                return null
            }
            eventCar.data.each { mapList ->
                //事件上的uuid与表单uuid一致
                if (eventCarMap == null && data.compareTo(mapList.date) >= 0) {
                    eventCarMap = mapList
                } else {
                    if (data.compareTo(mapList.date) >= 0 && eventCarMap.date.compareTo(mapList.date) <= 0) {
                        eventCarMap = mapList
                    }
                }
            }
            if (eventCarMap == null) {
                return null
            }
            log.info("[sendNLP] NewCar data  ${eventCarMap as JSON}")
            def substring = DateTime.parse(eventCarMap.date, DateTimeFormat.forPattern("yyyy-MM-dd'T'HH:mm:ss.SSSZ"))
                    .plusHours(8).toString().replace("Z", "")
                    .replace("T", " ").substring(0, 19)
            log.info("[sendNLP] NewCar substring ${substring}")
            def dataTime = DataUtils.transUtcTimeFromDateStr(DataUtils.toString(DataUtils.zeroTime(DataUtils.add(DataUtils.strToDateFormat(substring),-1)))).toString().substring(0, 11)+"16:00:00.000Z"
            log.info("[sendNLP] NewCar dataTime ${dataTime}")
            eventCar.data.each { mapList ->
                if (eventCarMapRetuen == null && dataTime.compareTo(mapList.date) <= 0) {
                    eventCarMapRetuen = mapList
                } else {
                    if (dataTime.compareTo(mapList.date) <= 0 && eventCarMapRetuen.date.compareTo(mapList.date) >= 0) {
                        eventCarMapRetuen = mapList
                    }
                }
            }
            log.info("[sendNLP] getCustomerEvents rerurn3 eventCarMapRetuen ${eventCarMapRetuen as JSON}")
            return eventCarMapRetuen
        }
        log.info("[sendNLP] getCustomerEvents return4 ${urlReturnEvent as JSON}")

        return null
    }

    //NLP数据回传------url

    def getCustomerEventsUrlReturn(customerId, event, sort) {
        def url = ""
        if (customerId != null) {
            url += "&customerId=${customerId}"
        }
        if (event != null) {
            url += "&event=${event}"
        }
        if (sort != null) {
            url += "&sort=${sort}"
        }

        def events = uowApiService.customerEvents(url)

        return events
    }


}


