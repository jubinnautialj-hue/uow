package common

import com.convertlab.rest.HttpClient
import constants.ErrorCode
import grails.converters.JSON
import grails.gorm.transactions.Transactional
import groovy.json.JsonBuilder
import groovy.json.JsonSlurper
import org.apache.commons.lang3.StringUtils
import org.springframework.beans.factory.annotation.Value
import org.springframework.util.LinkedMultiValueMap
import org.springframework.web.util.UriComponentsBuilder
import redis.clients.jedis.Jedis

import java.lang.reflect.Field

@Transactional
class CommonService {
    def redisService
    def currentTenant
    def TWO_HOUR_TO_SECOND= 0.8 * 60 * 60 as int //宝马token过期时间 60*60，设置0.8 * 60 * 60是防止时间临界点token过期不可用

    @Value('${bmwToken.url}')
    String url
    @Value('${bmwToken.oauthKey}')
    String oauthKey
    @Value('${bmwToken.serverName}')
    String serverName
    @Value('${bmwToken.serverKey}')
    String serverKey

    @Value('${convertlab.apiUrl}')
    String appUrl
    @Value('${convertlab.appId}')
    String appId
    @Value('${convertlab.appSecret}')
    String appSecret

    @Value('${apiServer.serverUrl}')
    String apiServerUrl
    @Value('${uow.appIdv2}')
    String appIdv2
    @Value('${uow.appSecretv2}')
    String appSecretV2

    def ONE_HOUR_AND_A_HALF = 2 * 60 * 60 as int

    @Value('${shortUrlService.url}')
    String surlPublicUrl
    def dmhubInternalService
    def uowDataToPopupService
    def accessTokenCacheService
    //参数校验
    def validateParams(params, requeryKey) {
        def loseKey
        requeryKey.any {  //any 返回布尔类型
            if (!params."$it") {
                loseKey = it
                return true
            }
        }
        if (loseKey) {
            return RespUtils.errMsg(ErrorCode.GENERAL_ERROR, "$loseKey not found in requery params!!".toString())
        }
        return [code: "SUCCESS"]
    }

    //短信模板boy校验
    def validateData(data, requireKey) {
        def lackKey
        requireKey.any {
            if (!data."$it") {
                lackKey = it
                return true
            }
        }
        if (lackKey) {
            return RespUtils.errMsg(ErrorCode.GENERAL_ERROR, "$lackKey not found in request body!".toString())
        }
        return [code: "SUCCESS"]
    }

    //短信变量值(拆变量)
    static def getVariable(arrs) {
//        def text = new JsonSlurper().parseText(arrs)
        def text = arrs
        def aa = [:]
        text.each { k, v ->
            if (v instanceof Map) {
                v.each { k1, v1 ->
                    if ("${k1.split("@").first()}" != null) {
                        aa."${k1.split("@").first()}" = v1
                    }

                }

            }
            if ("${k.split("@").first()}" != null && v instanceof String) {
                aa."${k.split("@").first()}" = v
            }
        }
        if(aa._audienceId){
            aa.mobile=aa._audienceId
        }
        if(aa.surl){
            aa.url = aa.surl
        }
        return new JsonBuilder(aa).toPrettyString()
    }

    def dealWithContent(postData,channelType,sign,url){
        def xml = '<?xml version="1.0" encoding="UTF-8"?><mms>'

        def varNumber = 1
        if(url){
            varNumber = 2
        }
        def vars = [
                customer:[],
                customerAttr:[]
        ]
        def params = [:]
        postData.each {k,v ->
            def subject = '<'+k+'>'
            if(k == "pages"){
                def pagesContent = v
                pagesContent.each {item ->
                    def pageXml = '<page>'

                    def pageItem = item['page']
                    if(pageItem["text"]){
                        def val = pageItem["text"]
                        if(url){
                            val = pageItem["text"].replace(url,"[[param01]]")
                        }
                        def valArr = val.split('\\$')
//                        log.info("valArr is ${valArr}")
                        valArr.each {string ->
                            def index1 = string.indexOf('{')
                            def index2 = string.indexOf('!"')
                            if(index1>=0 && index2>=0){
                                val = val.replace('$'+string,"[[param0${varNumber}]]")
//                                log.info("val is ${val}")
                                def attr = string.substring(index1+1,index2)
                                def attrs = string.split("\\!")[1].split('}')
                                def defaultValue = attrs[0].replace("\\","")
                                def paramVar = ""
                                if(attr.indexOf('.') >=0 ){
                                    def splitArr = attr.split('\\.')
                                    if(splitArr[0] == 'attr'){
                                        vars["customerAttr"].push(splitArr[1])
                                        paramVar = "customerAttr." + splitArr[1]
                                    }else {
                                        vars[splitArr[0]].push(splitArr[1])
                                        paramVar = splitArr[0] + "." + splitArr[1]
                                    }
                                }else{
                                    vars["customer"].push(attr)
                                    paramVar = attr
                                }
                                params["[[param0${varNumber}]]"] = [
                                        var:paramVar,
                                        defaultValue:defaultValue
                                ]
                                varNumber ++
                            }
                        }
                        log.info("last val is ${val},vars is ${vars},params is ${params}")
                        pageXml = pageXml + '<text>' + val + '</text>'
                    }
                    if(pageItem["img"]){
                        pageXml = pageXml + '<img type="image/'+pageItem["img"].type+'">' + pageItem["img"].val + '</img>'
                    }
                    pageXml += '</page>'
                    subject += pageXml
                }
            }else{
                if(channelType == "share"){
                    subject += "来自【${sign}】:${v}"
                }else {
                    subject += v
                }
            }
            subject += '</'+k+'>'
            xml += subject
        }

        xml += '</mms>'
        def res = [:]
        res.xml = xml
        res.params = params
        res.vars = vars
        return res
    }


    def getShortUrl(url,event,tenantId,customerId,templateId,templateName,batchId="",pageId="",pageName=""){
        def req = [:]
        req.long_urls = []

        def params = new LinkedMultiValueMap()
        def rawUri = UriComponentsBuilder.fromUriString(url).build()
        def queryParams = rawUri.queryParams
        params.putAll(queryParams)

        def tenantCode = dmhubInternalService.getTenantCode(tenantId)
        params.add("cl_tid", tenantCode)
        params.add("cl_event", event)
        if(customerId){
            params.add("cl_cid", dmhubInternalService.getCid(customerId,tenantId))
        }
        if(batchId){
            params.add("cl_bid", batchId)
        }
//        if(pageId){
//            params.add("cl_pageId", pageId)
//        }
        if(templateName){
            params.add("cl_contentName", templateName as String)
        }
//        if(templateId){
//            params.add("cl_targetId", templateId)
//            params.add("cl_targetName", templateName)
//        }
        params.add("cl_srt", "popup")
        def uri = UriComponentsBuilder.newInstance()
                .scheme(rawUri.getScheme())
                .host(rawUri.getHost())
                .port(rawUri.getPort())
                .path(rawUri.getPath())
                .queryParams(params)
                .fragment(rawUri.getFragment())
                .build()

        req.long_urls.add(uri.toUriString())

        log.info("request to create short link $req")

        def res = dmhubInternalService.createShortUrl(req,tenantId)
        def shortUrl = ("${surlDomain()}" + res.hash_vals[0]) as String
        log.info("shortUrl is ${shortUrl}")

        return shortUrl
    }

    def surlDomain() {
        String domain = surlPublicUrl.replaceFirst('^https?://', "")
        domain = domain.endsWith('/') ? domain : (domain + '/')
        return domain
    }

    def getToken(tenantId){
        log.info("get cache:${tenantId.toString()}")
        def token = ""
        def key = "uow::token::${currentTenant.get()}".toString()
        log.info("the key is ${key}")
        redisService.withRedis{ jedis->
            token = jedis.get(key)
            log.info("token is $token")
        }
        return token
    }

    /**
     * 获取宝马token
     * @return
     */
    def getBmw() {
        def token
        def key = "uow::api:modal::token"
        redisService.withRedis {
            Jedis jedis ->
                token = jedis.get(key)
                if (!token) {
                    token = createToken()
                    if (token) {
                        jedis.setex(key, TWO_HOUR_TO_SECOND-100, token)
                    }
                }
        }
        return token
    }

    def  createToken() {
        try {
            //def res = HttpClientUtil.doPost("${url}/api/gateway/authtoken",,"utf-8",[OauthKey: oauthKey])
            def res = HttpClientUtil.doPost("${url}/api/gateway/authtoken",([ServerName: serverName,ServerKey: serverKey]  as JSON) as String,oauthKey)
            def re = new JsonSlurper().parseText(res)

            return re.result.accessToken
        } catch (Exception e) {
            return ""
        }


    }

    /**
     * 获取产品token
     * @return
     */
    def getConvertlabToken() {
        def token
        def key = "convertlab::api::bmw::token"
        redisService.withRedis {
            Jedis jedis ->
                token = jedis.get(key)
                if (!token) {
                    token = createConvertlabToken()
                    if (token) {
                        jedis.setex(key, ONE_HOUR_AND_A_HALF-100, token)
                    }
                }
        }
        return token
    }

    def createConvertlabToken() {
        try {
            def res = HttpClient.getForObject("${appUrl}/security/accesstoken?grant_type=client_credentials&appid=${appId}&secret=${appSecret}")
            log.info("==>get token result ${res as JSON}")
            return res.access_token
        } catch (Exception e) {
            return ""
        }
    }


    /**
     * 根据群组ID获取群组客户id
     * @param groupIds
     */
    def getUsers(listId,id){
        def rows = 1000
        def total = 0
        def sinceId = 0
        def pid = 1
        log.info("getUsers customers request data listId:${listId},")
        def customers = getCustomersByListId(listId, rows, sinceId)
        if(!customers || customers.size()==0){
            log.info("dmhubInternalService.getCustomersByListId is ${customers} By listId: $listId")
            return
        }
        total += customers?.size()
        getCustomerData(customers,id)
        while(customers.size() > 0){
            def length = customers.size() - 1
            sinceId = customers[length].customerId
            pid++
            customers = getCustomersByListId(listId, rows, sinceId)
            total += customers.size()
            getCustomerData(customers,id)
        }
        log.info("total ${total} customers found in list ${listId}")
    }

    def getCustomerData(customers,id){
        def customerIds = []
        customers.each {it->
            customerIds.add(it.customerId)
        }
        if(customerIds.size()>0){
            customerIds.collate(100)each {item->
                //通过客户ID查询客户usid身份
                customerIdentityService(item,id)
            }
        }
    }

    /**
     * 根据客户ids获取身份
     * @param cusotmers
     */
    def customerIdentityService(cusotmers,id){
        def token = getConvertlabToken()
        def str = StringUtils.join(cusotmers.toArray(),",")
        def url = "${appUrl}/v1/customeridentities?access_token=${token}&customerIds=${str}&identityType=c_gcid"
        def res = HttpClient.getForObject(url)
        def gcids = []
        res.findAll { it->
            if(it && it.identityType=="c_gcid"){
                gcids.add(it.identityValue)
            }
        }
        gcids?.collate(100).each {item->
            def res1 = uowDataToPopupService.gcidmapping(id,item)
            log.info("customerIdentityService usidmapping res: ${res1}")
        }
    }

    /**
     * 根据客户ids获取身份
     * @param cusotmers
     */
    def customerIdentityService(cusotmers){
        def token = getConvertlabToken()
        def str = StringUtils.join(cusotmers.toArray(),",")
        def url = "${appUrl}/v1/customeridentities?access_token=${token}&customerIds=${str}&identityType=c_usid"
        def res = HttpClient.getForObject(url)
        def finList=[]
        def usidIdentityValus = []
        Set customers=new HashSet()
        res?.each {it ->
            def identityType = it.identityType
            def identityValue = it.identityValue
            def customerId = it.customerId

            if(identityType == "c_usid"){
                usidIdentityValus.add(identityValue.concat("usid").concat(customerId))
                customers.add(customerId)
            }
            if(identityType == "c_gcid"){
                usidIdentityValus.add(identityValue.concat("gcid").concat(customerId))
                customers.add(customerId)
            }
        }
        customers?.each { cust ->
            def finCustomer=[:];
            usidIdentityValus.each {users->
                def ucustId="usid".concat(cust);
                def gcustId="gcid".concat(cust);
                if(users.contains(ucustId)){
                    finCustomer.usid=users.substring(0,users.indexOf("usid"))
                }
                if(users.contains(gcustId)){
                    finCustomer.gcid=users.substring(0,users.indexOf("gcid"))
                }
            }
            if(finCustomer.size() == 2){
                finList.add(finCustomer)
            }
        }
        /*
        返回报文：
            [
              {
                "gcid": "01584c85-e1d9-4a30-92a3-06500ae7aea1",
                "usid": "01584c85-e1d9-4a30-92a3-06500ae7aea1"
              },
              {
                "gcid": "5555",
                "usid": "6666"
              }
            ]

        * */
        return finList
    }


    def bulkGetByCustomerId(customerId) {
        def event = [customerIds: [customerId]]
        def token = accessTokenCacheService.get(Constants.CLTOKENV2)
        def url = "${apiServerUrl}/v2/customerIdentityService/bulkGetByCustomerId?access_token=${token}"
        def res = HttpClient.postForObject(url, event)
        log.info("bulkGetByCustomerId res is ${res as JSON}")
        def customer=[:]
        res.data.each {it ->
            def identityType = it.type
            def identityValue = it.value
//            if(identityType == "c_usid"){
//                customer.usid=""
//            }
            if(identityType == "c_gcid"){
                customer.gcid=identityValue
            }
        }
        customer.usid=""
        return customer
    }

    def bulkAddCustomerEvents(event) {
        def token = accessTokenCacheService.get(Constants.CLTOKENV2)
        def url = "${apiServerUrl}/v2/customerEvents/bulkAdd?access_token=${token}"
        def res = HttpClient.postForObject(url, event)
        return res
    }

    def customerIdentityServiceById(cusotmerId){
        def token = getConvertlabToken()
        def str = StringUtils.join(cusotmers.toArray(),",")
        def url = "${appUrl}/v1/customeridentities?access_token=${token}&customerIds=${str}&identityType=c_usid"
        def res = HttpClient.getForObject(url)
        def customer=[:]
        res?.each {it ->
            def identityType = it.identityType
            def identityValue = it.identityValue

            if(identityType == "c_usid"){
                customer.usid=identityValue
            }
            if(identityType == "c_gcid"){
                customer.gcid=identityValue
            }
        }

        /*
        返回报文：
            {
                "gcid": "01584c85-e1d9-4a30-92a3-06500ae7aea1",
                "usid": "01584c85-e1d9-4a30-92a3-06500ae7aea1"
              }
        * */
        return customer
    }
    /**
     * 通过群组Id获取客户id
     * @param list
     * @param rows
     * @param sinceId
     * @param tenantId
     * @return
     */
    def getCustomersByListId(list, rows, sinceId){
        def token = getConvertlabToken()
        def url = "${appUrl}/v1/listMembers?access_token=${token}&listId=${list}&rows=${rows}&sinceId=${sinceId}&sidx=customerId"
        def res = HttpClient.getForObject(url)
        log.info("get list members res is ${res as JSON}")
        return res?.items
    }

    /**
     * 返回实体属性字段
     * @param model
     * @return
     */
    def getField(def model){
        def res = []
        Field[] field = model.getClass().getDeclaredFields()
        if(field.length>0){
            res = Arrays.asList(field)
        }
        return res
    }
}
