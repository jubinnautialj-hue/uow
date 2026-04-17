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
        if (aa._audienceId) {
            aa.mobile = aa._audienceId
        }
        if (aa.surl) {
            aa.url = aa.surl
        }
        return new JsonBuilder(aa).toPrettyString()
    }

    def dealWithContent(postData, channelType, sign, url) {
        def xml = '<?xml version="1.0" encoding="UTF-8"?><mms>'

        postData.each { k, v ->
            def subject = '<' + k + '>'
            if (k == "pages") {
                def pagesContent = v
                pagesContent.each { item ->
                    def pageXml = '<page>'

                    def pageItem = item['page']
                    if (pageItem["text"]) {
                        def val = pageItem["text"]
                        if (url) {
                            val = pageItem["text"].replace(url, "[[param01]]")
                        }
                        pageXml = pageXml + '<text>' + val + '</text>'
                    }
                    if (pageItem["img"]) {
                        pageXml = pageXml + '<img type="image/' + pageItem["img"].type + '">' + pageItem["img"].val + '</img>'
                    }
                    pageXml += '</page>'
                    subject += pageXml
                }
            } else {
                if (channelType == "share") {
                    subject += "来自【${sign}】:${v}"
                } else {
                    subject += v
                }
            }
            subject += '</' + k + '>'
            xml += subject
        }

        xml += '</mms>'
        return xml
    }

    def getShortUrl(url, event, tenantId, customerId, templateId, templateName, batchId = "", pageId = "", pageName = "", campaign) {
        def req = [:]
        req.long_urls = []

        def params = new LinkedMultiValueMap()
        def rawUri = UriComponentsBuilder.fromUriString(url).build()
        def queryParams = rawUri.queryParams
        params.putAll(queryParams)

        def tenantCode = dmhubInternalService.getTenantCode(tenantId)
        params.add("cl_tid", tenantCode)
        params.add("cl_event", event)
        if (customerId) {
            params.add("cl_cid", dmhubInternalService.getCid(customerId, tenantId))
        }
        if (batchId) {
            params.add("cl_bid", batchId)
        }
        if (pageId) {
            params.add("cl_pageId", pageId)
        }
        if (templateName) {
            params.add("cl_contentName", templateName as String)
        }
        if (templateId) {
            params.add("cl_targetId", templateId)
            params.add("cl_targetName", templateName)
        }
        if (campaign) {
            params.add("cl_campaign", campaign)
        }
        params.add("cl_srt", "mms")
        def uri = UriComponentsBuilder.newInstance()
                .scheme(rawUri.getScheme())
                .host(rawUri.getHost())
                .port(rawUri.getPort())
                .path(rawUri.getPath())
                .queryParams(params)
                .fragment(rawUri.getFragment())
                .build()

        req.long_urls.add(uri.toUriString())

        def res = dmhubInternalService.createShortUrl(req, tenantId)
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
