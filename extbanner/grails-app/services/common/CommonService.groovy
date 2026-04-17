package common

import constants.ErrorCode
import grails.gorm.transactions.Transactional
import groovy.json.JsonBuilder
import org.springframework.beans.factory.annotation.Value
import org.springframework.util.LinkedMultiValueMap
import org.springframework.web.util.UriComponentsBuilder

@Transactional
class CommonService {
    @Value('${shortUrlService.url}')
    String surlPublicUrl
    def dmhubInternalService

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
        params.add("cl_srt", "banner")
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
}
