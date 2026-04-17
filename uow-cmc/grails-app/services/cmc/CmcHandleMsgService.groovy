package cmc

import com.google.gson.Gson
import grails.converters.JSON
import grails.gorm.transactions.Transactional
import groovy.json.JsonSlurper


@Transactional
class CmcHandleMsgService {

    def handleMsg(data,key) {
        log.info("handleMsg data :${data as JSON} , key ${key}");
        def invokeResult = ["content_id":"","result":""];
        if(data && "modal".equals(data.type)){
            def content = ExtCampaign.findById(data.id as Long);
            if(!content){
                log.error("content is null");
            }
            def modelReq = this.modelProcess(Integer.parseInt(content.getId()+""),content.getMarketingCampaignId(),content.getcCar());
            def listReq = this.listProcess(Integer.parseInt(content.getId()+""),content.getMarketingCampaignId(),content.getcUowTargetGroup());
            invokeResult.content_id=content.getId();
            if(modelReq && listReq){
                invokeResult.result="success";
            }else if(!modelReq &&  !listReq){
                invokeResult.result="model and list error";
            }else if(modelReq && !listReq){
                invokeResult.result="list error";
            }else {
                invokeResult.result="model error";
            }
        }
        return invokeResult;
    }
    def modelProcess(contentId,campaignId,car){
        log.info("contentId: ${contentId},campaignId:${campaignId} , car: ${car}")
        if(contentId && campaignId && car){
            def carList = new JsonSlurper().parseText(car);
            if(!carList){
                log.error("carList is null")
            }
            log.info("carList class:"+carList.getClass());
            def carMap=carList.get(0);
            if(!carMap){
                log.error("carMap is null")
            }
            log.info("carMap ${carMap as JSON}");
            def extCampaignCar = new ExtCampaignCar();
            extCampaignCar.setExtCampaignId(contentId);
            extCampaignCar.setMarketingCampaignId(campaignId);
            extCampaignCar.setUuid("");
            extCampaignCar.setBrandCode(carMap.brand_code?: "");
            extCampaignCar.setBrandName(carMap.brand_name?: "");
            extCampaignCar.setSeries(carMap.series?new Gson().toJson(carMap.series): "");
            extCampaignCar.setDateCreated(new Date());
            extCampaignCar.setLastUpdated(new Date());
            log.info("extCampaignCar save result json :${extCampaignCar as JSON}");
            extCampaignCar.save(flush: true);
            log.info("extCampaignCar save result :${extCampaignCar}");

            return true;
        }
        return false;
    }
    def listProcess(contentId,campaignId,groups){
        log.info("contentId: ${contentId},campaignId:${campaignId} , car: ${groups}")
        if(contentId && campaignId && groups){
            def groupsList = new JsonSlurper().parseText(groups);
            if(!groupsList){
                log.error("groupsList is null")
            }
            log.info("groupsList class:"+groupsList.getClass());
            def groupMap=groupsList.get(0);
            if(!groupMap){
                log.error("groupMap is null")
            }
            log.info("groupMap ${groupMap as JSON}");
            def extCampaignGroup = new ExtCampaignGroup();
            extCampaignGroup.setExtCampaignId(contentId);
            extCampaignGroup.setMarketingCampaignId(campaignId);
            extCampaignGroup.setUuid("");
            extCampaignGroup.setName(groupMap.name?: "");
            extCampaignGroup.setLogic(groupMap.logic?: "");
            extCampaignGroup.setChannel(groupMap.channel?new Gson().toJson(groupMap.channel): "");
            if(groupMap.channel){
                def channlList = groupMap.channel;
                if(!channlList){
                    log.error("channlList is null")
                }
                def channelMap=channlList.get(0);
                extCampaignGroup.setUowChannel(channelMap.uowchannel?: "");
                extCampaignGroup.setUowSubchannel(channelMap.uowsubchannel?: "");
                extCampaignGroup.setUowSubchannelId(channelMap.uowsubchannel_id?: "");
            }
            extCampaignGroup.setFrequency(groupMap.frequency?: "");
            extCampaignGroup.setFrequency_description(groupMap.frequency_description?: "");
            extCampaignGroup.setDateCreated(new Date());
            extCampaignGroup.setLastUpdated(new Date());
            extCampaignGroup.save(flush: true);
            log.info("extCampaignGroup save result :${extCampaignGroup}");
            log.info("extCampaignGroup save result json:${extCampaignGroup as JSON}");
            return true;
        }
        return false;
    }
}
