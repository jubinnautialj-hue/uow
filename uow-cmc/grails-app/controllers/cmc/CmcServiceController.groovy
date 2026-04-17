package cmc

import grails.converters.JSON
import grails.gorm.transactions.Transactional
import groovy.json.JsonOutput
import org.springframework.beans.factory.annotation.Value


class CmcServiceController {


    def cmcService;



    def createCampaign() {
        def data = request.JSON
        log.info("createCampaign data:${data as JSON}")
        def reqNo=request.getHeader("req_no");
        def accessToken=request.getHeader("access_token");
        if(!accessToken){
            accessToken = request.getHeader("access-token")
        }
        def header=["Content-Type":"application/json;charset=UTF-8"];
        def payload=data.data;
        def resp = cmcService.marketingCampaignCreate(header,payload,accessToken,reqNo);
        render(resp as JSON)
    }

    def updateCampaign() {
        def data = request.JSON
        log.info("updateCampaign data:${data as JSON}")
        def reqNo=request.getHeader("req_no");
        def accessToken=request.getHeader("access_token");
        if(!accessToken){
            accessToken = request.getHeader("access-token")
        }
        def header=["Content-Type":"application/json;charset=UTF-8"];
        def payload=data.data;
        def resp = cmcService.marketingCampaignUpdate(header,payload,accessToken,reqNo);
        render(resp as JSON)
    }
    def updateCampaignStatus() {
        def data = request.JSON
        log.info("updateCampaignStatus data:${data as JSON}")
        def reqNo=request.getHeader("req_no");
        def accessToken=request.getHeader("access_token");
        if(!accessToken){
            accessToken = request.getHeader("access-token")
        }
        def header=["Content-Type":"application/json;charset=UTF-8"];
        def resp = cmcService.marketingCampaignUpdateStatus(header,data,accessToken,reqNo);
        render(resp as JSON)
    }
}
