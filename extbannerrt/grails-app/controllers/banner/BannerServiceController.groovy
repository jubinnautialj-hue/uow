package banner

import com.convertlab.errors.CommonErrors
import common.CheckUtils
import common.ParamsHandler
import common.UrlParamUtils
import grails.converters.JSON
import groovy.json.JsonSlurper

class BannerServiceController {

    def modelService
    def resourceService
    def customerService
    def configService

    def currentTenant

    def index() {
        //def requiredParams = ["banner", "user_id", "user_type"]
        def requiredParams = ["banner"]
        def lackParams = CheckUtils.checkRequiredParams(requiredParams, params)
        if (lackParams) {
            return render(CommonErrors.MISSING_FIELD.errorObject("missing params ${lackParams}.") as JSON)
        }

        def bannerKey = params.banner
        def channelId = params.channel

        def userId = request.getHeader("user_id")
        if(!userId){
            userId = request.getHeader("user-id")
        }
        def userType = params.user_type

//        def model = modelService.findByBannerKey(bannerKey)

        // published
//        if (model.status != "P") {
//            return render(CommonErrors.GENERAL_ERROR.errorObject("banner not found.") as JSON)
//        }

        def resources = resourceService.findAvailableResourcesForBanner(bannerKey)
        if (!resources) {
            return render(CommonErrors.GENERAL_ERROR.errorObject("banner not found.") as JSON)
        }
        log.info("available resources for banner ${bannerKey}: ${resources as JSON}")
        def result = resources.findAll {
            def listIdsObj = new JsonSlurper().parseText(it.listIds)
            if("all".equals(listIdsObj.type.toLowerCase())){
                return true
            }else{
                if(userType&&userId) {
                    if ("all-customer".equals(listIdsObj.type.toLowerCase())) {
                        def res =customerService.findCustomerByIdentity(currentTenant.get(), userType, userId)
                        if (res&&res.id){
                            return true
                        }else{
                            return false
                        }
                    } else{
                        def listMemberRequest = [
                                listIds           : listIdsObj.lists.listId.collect { listId -> listId as Long },
                                customerIdentities: [
                                        [
                                                type : userType,
                                                value: userId
                                        ]
                                ]

                        ]
                        log.info("listMemberRequest: ${listMemberRequest as JSON}")
                        def listMemberResponse = customerService.bulkGetListMembers(currentTenant.get(), listMemberRequest)
                        log.info("listMemberResponse: ${listMemberResponse as JSON}")
                        if ("in".equals(listIdsObj.type.toLowerCase())) {
                            if (listMemberResponse) {
                                return true
                            } else {
                                return false
                            }
                        } else if ("not-in".equals(listIdsObj.type.toLowerCase())) {
                            if (listMemberResponse) {
                                return false
                            } else {
                                return true
                            }
                        }
                    }
                }else{
                    if ("not-in".equals(listIdsObj.type.toLowerCase())) {
                        return true
                    }else {
                        return false
                    }
                }
            }
            /*if(it.listIds.size()==0){
                return true
            }
            else if(it.listIds.size()==1)
            {
                if("ALL".equals(it.listIds.get(0).listId)){
                    def res =customerService.findCustomerByIdentity(currentTenant.get(), userType, userId)
                    if (res.id){
                        return true
                    }else{
                        return false
                    }
                }
            }
            if(!userType||!userId) {
                return false
            }
            def listMemberRequest = [
                    listIds           : it.listIds.listId.collect { listId -> listId as Long },
                    customerIdentities: [
                            [
                                    type : userType,
                                    value: userId
                            ]
                    ]

            ]
            log.info("listMemberRequest: ${listMemberRequest as JSON}")
            def listMemberResponse = customerService.bulkGetListMembers(currentTenant.get(), listMemberRequest)
            log.info("listMemberResponse: ${listMemberResponse as JSON}")
            if (listMemberResponse) {
                return true
            } else {
                return false
            }*/
        }
        def model = modelService.findByBannerKey(bannerKey)
        def tenantId = currentTenant.get() as Integer
        def name = "customProperty"
        def confMap = configService.getCustomPropertyMap(tenantId, model.channelId as Long, name)
        def cmcChannelId = model.cmcChannelId;
        

        result = result.collect {
            def paramsLink = ParamsHandler.handleLink(it.link)
            log.info("it: ${it as JSON}")
            def propertyMap = it.customProperty as HashMap
            //log.info("resource customProptery: ${propertyMap as JSON}")
            if(propertyMap) {
                Map<String, String> cpMap = new HashMap<>()
                for (Map.Entry map : propertyMap.entrySet()) {
                    def label = confMap.get(map.key as long)
                    if (label) {
                        cpMap.put(label, map.value)
                    }
                }
                it.customProperty = cpMap
            }
            //log.info("resource: ${it as JSON}")
            it.remove("tagIds")
            it.remove("listIds")
            // 判断link是不是纯数字链接
            if (!(it.link.matches("[0-9]*"))) {
                if (it.campaignUuid) {
                    if (it.link.indexOf("cl_cp") < 0) {
                        it.link = it.link + paramsLink + "cl_cp=" + it.campaignUuid
                    } else {
                        it.link = UrlParamUtils.replaceUrlParam(it.link as String, "cl_cp", it.campaignUuid as String)
                    }
                    paramsLink = "&"
                }
                if (cmcChannelId) {
                    if (it.link.indexOf("mz_cm") < 0) {
                        it.link = it.link + paramsLink + "mz_cm=${cmcChannelId}"
                    } else {
                        it.link = UrlParamUtils.replaceUrlParam(it.link as String, "mz_cm", cmcChannelId as String)
                    }
                    paramsLink = "&"
                }
                if (it.materialId) {
                    if (it.link.indexOf("cl_source2") < 0) {
                        it.link = it.link + paramsLink + "cl_source2=" + it.materialId
                    } else {
                        it.link = UrlParamUtils.replaceUrlParam(it.link as String, "cl_source2", it.materialId as String)
                    }
                }
            }
            it.link = (it.link as String).replace(" ", "")
            it
        }
        log.info("final resource list: ${result as JSON}")

        //result.extra = result.customProperty

        def res = [
                totalCount: result.size(),
                result    : result
        ]
        render res as JSON
    }

}
