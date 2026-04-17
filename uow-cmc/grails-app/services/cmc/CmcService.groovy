package cmc


import com.convertlab.rest.HttpClient
import com.google.gson.Gson
import grails.converters.JSON
import grails.gorm.transactions.Transactional
import groovy.json.JsonOutput
import groovy.json.JsonSlurper
import org.joda.time.DateTime
import org.springframework.beans.factory.annotation.Value
import org.springframework.http.HttpEntity
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpMethod
import org.springframework.http.ResponseEntity
import org.springframework.web.client.RestTemplate

import java.text.SimpleDateFormat


class CmcService {

    @Value('${uow.serviceUrl}')
    String serviceUrl

    @Value('${cmsService.serviceUrl}')
    String cmsUrl

    @Value('${uow.tenantId}')
    String tenantId

    def kafkaProducerService;

    @Value('${kafkaServer.cmc.topic}')
    String topic

    //创建营销活动
    def marketingCampaignCreate(header,payload,accessToken,reqNo) {
        def result=["ret_code":"200","req_no":reqNo];
        try {
            if (!accessToken || !reqNo) {
                result.ret_code="500";
                result.err_msg="业务异常";
                result.ret_str=["ret_sub_code":"2","ret_msg":"missing req_no or access_token"];
                return result;
            }
            result = this.checkField(payload,result);
            if("500".equals(result.ret_code)){
                return result;
            }
            def body=[
                    "type":"campaign",
                    "status":"draft",
                    "dateStart":timeToUTC(payload.cmc_campaign_start_time,"cmc_campaign_start_time"),
                    "dateFinish":timeToUTC(payload.cmc_campaign_end_time,"cmc_campaign_end_time"),
                    "title":payload.cmc_campaign_id+"_"+payload.cmc_campaign_name_cn?: "",
                    "uuid":payload.cmc_campaign_id?: "",
                    "date":[timeToUTC(payload.cmc_campaign_start_time,"cmc_campaign_start_time"),timeToUTC(payload.cmc_campaign_end_time,"cmc_campaign_end_time")],
                    "c_createBusinessGroup":payload.cmc_campaign_requestor_business_group?: "",
                    "c_chuangjbumen":payload.cmc_campaign_requestor_business_department?: "",
                    "c_creatBusinessTeam":payload.cmc_campaign_requestor_business_team?: "",
                    "c_centralRegion":payload.cmc_campaign_level?: "",
                    "c_CMCcreatTime":timeToUTC(payload.cmc_cmapaign_created_time,"cmc_cmapaign_created_time"),
                    "c_CMCupdataTime":timeToUTC(payload.cmc_campaign_modify_time,"cmc_campaign_modify_time"),
                    "c_campaign_year":payload.cmc_campaign_year?: "",
                    "c_campaign_business_sector":payload.cmc_campaign_business_sector?: "",
                    "c_campaign_business_line":payload.cmc_campaign_business_line?: "",
                    "c_nameEN":payload.cmc_campaign_name_en?: "",
                    "c_brandCode":payload.cmc_car?payload.cmc_car[0].brand_code: "",
                    "c_brand":payload.cmc_car?payload.cmc_car[0].brand_name: "",
                    "c_campaignproperty":payload.cmc_campaign_category?: "",
                    "c_campaign_phase":payload.cmc_campaign_phase?: "",
                    "c_campaign_attribute":payload.cmc_campaign_attribute?: "",
                    "c_campaign_tag":payload.cmc_campaign_tag?: "",
                    "c_campaign_mediaChannel":payload.cmc_campaign_mediaChannel?: "",
                    "c_campaign_objective":payload.cmc_campaign_objective?: "",
                    "c_campaign_description":payload.cmc_campaign_description?: "",
                    "c_campaign_cmc_status":"CMC创建成功",
                    "c_campaign_cmc_url":payload.c_campaign_cmc_url?: "",
                    "c_create_system":"CMC",
            ];

            def url = "${serviceUrl}/v2/campaign?access_token="+accessToken;
            log.info("marketingCampaignCreate request url:${url}")
            log.info("marketingCampaignCreate request body:${body as JSON}")
            def resp = HttpClient.postForObject(url, body, header) as Map
            log.info("marketingCampaignCreate resp:${resp as JSON}")
            if(!resp){
                result.ret_code="500";
                result.err_msg="业务异常";
                return result;
            }
            if(resp && resp.error){
                result.ret_code="500";
                result.err_msg="业务异常";
                def errorMessage="";
                if(resp.error.message && resp.error.message.contains("duplicate uuid")){
                    errorMessage="duplicate cmc_campaign_id"
                }else{
                    errorMessage=resp.error.message;
                }
                if(resp.error.fieldErrors){

                    result.ret_str=["ret_sub_code":resp.error.code,"ret_msg":errorMessage+":"+resp.error.fieldErrors]
                }else{
                    result.ret_str=["ret_sub_code":resp.error.code,"ret_msg":errorMessage]
                }
                return result;
            }
            def content = ExtCampaign.findByUuid(payload.cmc_campaign_id);
            if (!content) {
                content = new ExtCampaign();
            }
            content.setMarketingCampaignId(resp.id);
            content.setTenantId(tenantId as Integer);
            content.setUuid(payload.cmc_campaign_id);
            content.setcCreateBusinessGroup(payload.cmc_campaign_requestor_business_group?: "");
            content.setcChuangjbumen(payload.cmc_campaign_requestor_business_department?: "");
            content.setcCreateBusinessTeam(payload.cmc_campaign_requestor_business_team?: "");
            content.setcCentralRegion(payload.cmc_campaign_level?: "");
            content.setcCampaignYear(payload.cmc_campaign_year?: "");
            content.setcCampaignBusinessSector(payload.cmc_campaign_business_sector?: "");
            content.setcCampaignBusinessLine(payload.cmc_campaign_business_line?: "");
            content.setcNameCn(payload.cmc_campaign_name_cn?: "");
            content.setcNameEn(payload.cmc_campaign_name_en?: "");
            content.setcCmcCoupon(new Gson().toJson(payload.cmc_coupon?: ""));
            content.setCouponId(payload.coupon_id?: "");
            content.setCouponDescription(payload.coupon_description?: "");
            content.setcCampaignCmcStatus("CMC创建成功");
            content.setcCmcCreateTime(formatNormalTime(payload.cmc_cmapaign_created_time));
            content.setcCmcUpdateTime(formatNormalTime(payload.cmc_campaign_modify_time));
            content.setDateStart(formatStartFinishTime(payload.cmc_campaign_start_time));
            content.setDateFinish(formatStartFinishTime(payload.cmc_campaign_end_time));
            content.setcCreateSystem("CMC");
            content.setcCar(new Gson().toJson(payload.cmc_car?: ""));
            content.setcUowTargetGroup(new Gson().toJson(payload.cmc_uow_target_group?: ""));
            content.setcCampaignProperty(payload.cmc_campaign_category?: "");
            content.setcCampaignPhase(payload.cmc_campaign_phase?: "");
            content.setcCampaignAttribute(payload.cmc_campaign_attribute?: "");
            content.setcCampaignTag(payload.cmc_campaign_tag?: "");
            content.setcCampaignMediaChannel(payload.cmc_campaign_mediaChannel?: "");
            content.setcCampaignObjective(payload.cmc_campaign_objective?: "");
            content.setcCampaignDescription(payload.cmc_campaign_description?: "");
            content.setcCampaignCmcUrl(payload.c_campaign_cmc_url?: "")
            content.setRequestBody(new Gson().toJson(payload));
            content.setDateCreated(new Date());
            content.setLastUpdated(new Date());
            log.info("save content before:${content as JSON}")

            content.save(flush: true,failOnError: true)


            log.info("save content after:${content as JSON}")
            if(content && content.getId()){
                def data=["id":content.getId(),"type":"modal"];
                log.info("send message:${data as JSON}");
                kafkaProducerService.send(topic, payload.cmc_campaign_id, data);
            }
        } catch (Exception e) {
            log.error("getFormData error", e)
            result.ret_code="500";
            result.err_msg="业务异常";
            String str=e.toString();
            prettyUTCformatErrMsg(str,result);
        }
        return result;
    }

    //更新营销活动
    def marketingCampaignUpdate(header,payload,accessToken,reqNo) {
        def result=["ret_code":"200","req_no":reqNo];
        try {

            if (!accessToken || !reqNo) {
                result.ret_code="500";
                result.err_msg="业务异常";
                result.ret_str=["ret_sub_code":"2","ret_msg":"missing req_no or access_token"];
                return result;
            }
            result = this.checkField(payload,result);
            if("500".equals(result.ret_code)){
                return result;
            }
            def body=[
                    "dateStart":timeToUTC(payload.cmc_campaign_start_time,"cmc_campaign_start_time"),
                    "dateFinish":timeToUTC(payload.cmc_campaign_end_time,"cmc_campaign_end_time"),
                    "title":payload.cmc_campaign_id+"_"+payload.cmc_campaign_name_cn?: "",
                    "uuid":payload.cmc_campaign_id?: "",
                    "date":[timeToUTC(payload.cmc_campaign_start_time,"cmc_campaign_start_time"),timeToUTC(payload.cmc_campaign_end_time,"cmc_campaign_end_time")],
                    "c_createBusinessGroup":payload.cmc_campaign_requestor_business_group?: "",
                    "c_chuangjbumen":payload.cmc_campaign_requestor_business_department?: "",
                    "c_creatBusinessTeam":payload.cmc_campaign_requestor_business_team?: "",
                    "c_centralRegion":payload.cmc_campaign_level?: "",
                    "c_CMCcreatTime":timeToUTC(payload.cmc_cmapaign_created_time,"cmc_cmapaign_created_time"),
                    "c_CMCupdataTime":timeToUTC(payload.cmc_campaign_modify_time,"cmc_campaign_modify_time"),
                    "c_campaign_year":payload.cmc_campaign_year?: "",
                    "c_campaign_business_sector":payload.cmc_campaign_business_sector?: "",
                    "c_campaign_business_line":payload.cmc_campaign_business_line?: "",
                    "c_nameEN":payload.cmc_campaign_name_en?: "",
                    "c_brandCode":payload.cmc_car?payload.cmc_car[0].brand_code:"",
                    "c_brand":payload.cmc_car?payload.cmc_car[0].brand_name:"",
                    "c_campaignproperty":payload.cmc_campaign_category?: "",
            ];
            if(payload.cmc_campaign_phase != null){
                body.c_campaign_phase=payload.cmc_campaign_phase
            }
            if(payload.cmc_campaign_attribute != null){
                body.c_campaign_attribute=payload.cmc_campaign_attribute
            }
            if(payload.cmc_campaign_tag != null){
                body.c_campaign_tag=payload.cmc_campaign_tag
            }
            if(payload.cmc_campaign_mediaChannel != null){
                body.c_campaign_mediaChannel=payload.cmc_campaign_mediaChannel
            }
            if(payload.cmc_campaign_objective != null){
                body.c_campaign_objective=payload.cmc_campaign_objective
            }
            if(payload.cmc_campaign_description != null){
                body.c_campaign_description=payload.cmc_campaign_description
            }
            if(payload.c_campaign_cmc_url != null){
                body.c_campaign_cmc_url=payload.c_campaign_cmc_url
            }
            def url = "${serviceUrl}/v2/campaign/"+payload.cmc_campaign_id+"?access_token="+accessToken;

            log.info("marketingCampaignUpdate request url:${url}")
            log.info("marketingCampaignUpdate request body:${body as JSON}")
            def resp = resp_put(url,JsonOutput.toJson(body),header) as Map;
            log.info("marketingCampaignUpdate resp:${resp as JSON}")

            if(!resp){
                result.ret_code="500";
                result.err_msg="业务异常";
                return result;
            }else if(resp && resp.error){
                result.ret_code="500";
                result.err_msg="业务异常";
                if(resp.error.fieldErrors){
                    result.ret_str=["ret_sub_code":resp.error.code,"ret_msg":resp.error.message+":"+resp.error.fieldErrors]
                }else{
                    result.ret_str=["ret_sub_code":resp.error.code,"ret_msg":resp.error.message]
                }
                return result;
            }
            def content = ExtCampaign.findByUuid(payload.cmc_campaign_id);
            if (!content) {
                result.ret_code="500";
                result.err_msg="业务异常";
                result.ret_str=["ret_sub_code":"1","ret_msg":"data not found"];
                return result;
            }
            content.setcCreateBusinessGroup(payload.cmc_campaign_requestor_business_group?: "");
            content.setcChuangjbumen(payload.cmc_campaign_requestor_business_department?: "");
            content.setcCreateBusinessTeam(payload.cmc_campaign_requestor_business_team?: "");
            content.setcCentralRegion(payload.cmc_campaign_level?: "");
            content.setcCampaignYear(payload.cmc_campaign_year?: "");
            content.setcCampaignBusinessSector(payload.cmc_campaign_business_sector?: "");
            content.setcCampaignBusinessLine(payload.cmc_campaign_business_line?: "");
            content.setcNameCn(payload.cmc_campaign_name_cn?: "");
            content.setcNameEn(payload.cmc_campaign_name_en?: "");
            content.setCouponId(payload.coupon_id?: "");
            content.setCouponDescription(payload.coupon_description?: "");
            content.setcCmcCreateTime(formatNormalTime(payload.cmc_cmapaign_created_time));
            content.setcCmcUpdateTime(formatNormalTime(payload.cmc_campaign_modify_time));
            content.setDateStart(formatStartFinishTime(payload.cmc_campaign_start_time));
            content.setDateFinish(formatStartFinishTime(payload.cmc_campaign_end_time));
            content.setcCar(new Gson().toJson(payload.cmc_car?: ""));
            content.setcUowTargetGroup(new Gson().toJson(payload.cmc_uow_target_group?: ""));
            content.setcCampaignProperty(payload.cmc_campaign_category?: "");

            if(payload.cmc_coupon != null){
                content.setcCmcCoupon(new Gson().toJson(payload.cmc_coupon?: ""));
            }
            if(payload.cmc_campaign_phase != null){
                content.setcCampaignPhase(payload.cmc_campaign_phase?: "");
            }
            if(payload.cmc_campaign_attribute != null){
                content.setcCampaignAttribute(payload.cmc_campaign_attribute?: "");
            }
            if(payload.cmc_campaign_tag != null){
                content.setcCampaignTag(payload.cmc_campaign_tag?: "");
            }
            if(payload.cmc_campaign_mediaChannel != null){
                content.setcCampaignMediaChannel(payload.cmc_campaign_mediaChannel?: "");
            }
            if(payload.cmc_campaign_objective != null){
                content.setcCampaignObjective(payload.cmc_campaign_objective?: "");
            }
            if(payload.cmc_campaign_description != null){
                content.setcCampaignDescription(payload.cmc_campaign_description?: "");
            }
            if(payload.c_campaign_cmc_url != null){
                content.setcCampaignCmcUrl(payload.c_campaign_cmc_url?: "")
            }


            content.setRequestBody(new Gson().toJson(payload));
            content.setLastUpdated(new Date());
            content.save(flush: true)
            log.info("update content:${content}")
        } catch (Exception e) {
            log.error("getFormData error", e)
            result.ret_code="500";
            result.err_msg="业务异常";
            String str=e.toString();
            prettyUTCformatErrMsg(str,result);
            e.printStackTrace()
        }
        return result;
    }
    //更新活动字段
    def marketingCampaignUpdateStatus(header,payload,accessToken,reqNo) {
        def result=["ret_code":"200","req_no":reqNo];
        try {
            if (!payload.cmc_campaign_id) {
                result.ret_code="500";
                result.err_msg="业务异常";
                result.ret_str=["ret_sub_code":"2","ret_msg":"no uuid"];
                return result;
            }
            if (!accessToken || !reqNo) {
                result.ret_code="500";
                result.err_msg="业务异常";
                result.ret_str=["ret_sub_code":"2","ret_msg":"missing req_no or access_token"];
                return result;
            }
            SimpleDateFormat format =  new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            def body=[
                    "c_campaign_cmc_status":payload.status=="cancel"?"CMC活动取消":"CMC创建成功",
                    "c_CMCupdataTime":formateUTCtime(format.format(new Date()))
            ];
            def url = "${serviceUrl}/v2/campaign/"+payload.cmc_campaign_id+"?access_token="+accessToken;
            log.info("marketingCampaignUpdateStatus request url:${url}")
            def resp = resp_put(url,JsonOutput.toJson(body),header) as Map;
            log.info("marketingCampaignUpdateStatus resp:${resp as JSON}")


            if(!resp){
                result.ret_code="500";
                result.err_msg="业务异常";
                return result;
            }else if(resp && resp.error){
                result.ret_code="500";
                result.err_msg="业务异常";
                if(resp.error.fieldErrors){
                    result.ret_str=["ret_sub_code":resp.error.code,"ret_msg":resp.error.message+":"+resp.error.fieldErrors]
                }else{
                    result.ret_str=["ret_sub_code":resp.error.code,"ret_msg":resp.error.message]
                }
                return result;
            }
            def content = ExtCampaign.findByUuid(payload.cmc_campaign_id);
            content.setcCampaignCmcStatus(body.c_campaign_cmc_status);
            content.setcCmcUpdateTime(new Date());
            content.setLastUpdated(new Date());
            content.save(flush: true);
            log.info("updateStatus content:${content}");
        } catch (Exception e) {
            log.error("getFormData error", e)
            result.ret_code="500";
            result.err_msg="业务异常";
            String str=e.toString();
            prettyUTCformatErrMsg(str,result);
            e.printStackTrace()
        }
        return result;
    }


    /*
       发送http put 请求
       url: 请求地址
       reqStr: 参数
       header: 请求头
    * */
    def resp_put(String url,String reqStr,Map header){
        RestTemplate restTemplate = new RestTemplate();
        HttpHeaders headers = new HttpHeaders();
        if(header == null){
            return null;
        }
        header.each {
            headers.add(it.key,it.value);
        }

        HttpEntity<String> requestEntity = new HttpEntity<>(reqStr, headers);
        ResponseEntity<String> resEntity = restTemplate.exchange(url.toString(), HttpMethod.PUT, requestEntity, String.class);
        String authStr=resEntity.getBody();
        if (authStr != null) {
            return new JsonSlurper().parseText(authStr);
        }
        return null;
    }

    def timeToUTC(str,fieldName){
        if(!str){
            return "";
        }
        Date date=null;
        Date dateAfter=null;
        SimpleDateFormat format =  new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        try {

            date = format.parse(str);
            //日期转时间戳（毫秒）
            long time=date.getTime()-8*3600*1000;
            long lt=new Long(time+"");
            dateAfter=new Date(lt);
        }catch(Exception e){
            e.printStackTrace();
            throw new Exception("[[${fieldName}]],"+e.toString());
        }
        return formateUTCtime(format.format(dateAfter));
    }
    def formateUTCtime(str){
        if(!str){
            return "";
        }
        return Date.parse("yyyy-MM-dd HH:mm:ss",str).format("yyyy-MM-dd'T'HH:mm:ss'Z'");
    }

    def prettyUTCformatErrMsg(str,result){
        if(str.contains("[[")&& str.contains("]]") && str.contains("Unparseable")){
            def errorColumn = str.substring(str.indexOf("[[")+2,str.indexOf("]]"))
            result.ret_str=["ret_sub_code":"4","ret_msg":"invalid fields:[[fieldName:${errorColumn}, message:date format is wrong, it should be yyyy-MM-dd HH:mm:ss]]"];
        }else{
            result.ret_str=["ret_sub_code":"4","ret_msg":str];
        }
    }
    def formatNormalTime(str){
        return str?Date.parse("yyyy-MM-dd HH:mm:ss",str):null;
    }
    def formatStartFinishTime(str){
        return str?Date.parse("yyyy-MM-dd HH:mm:ss",str):Date.parse("yyyy-MM-dd HH:mm:ss","9999-12-31 23:59:59");
    }
    def checkField(payload,result){
        if (!payload.cmc_campaign_id) {
            return checkErrorFieldMsg(result,"cmc_campaign_id");
        }
        if (!payload.cmc_campaign_requestor_business_group) {
            return checkErrorFieldMsg(result,"cmc_campaign_requestor_business_group");
        }
        if (!payload.cmc_campaign_requestor_business_department) {
            return checkErrorFieldMsg(result,"cmc_campaign_requestor_business_department");
        }
        if (!payload.cmc_campaign_requestor_business_team) {
            return checkErrorFieldMsg(result,"cmc_campaign_requestor_business_team");
        }
        if (!payload.cmc_campaign_level) {
            return checkErrorFieldMsg(result,"cmc_campaign_level");
        }
        if (!payload.cmc_campaign_year) {
            return checkErrorFieldMsg(result,"cmc_campaign_year");
        }
        if (!payload.cmc_campaign_business_sector) {
            return checkErrorFieldMsg(result,"cmc_campaign_business_sector");
        }
        if (!payload.cmc_campaign_business_line) {
            return checkErrorFieldMsg(result,"cmc_campaign_business_line");
        }
        if (!payload.cmc_campaign_name_en) {
            return checkErrorFieldMsg(result,"cmc_campaign_name_en");
        }
        if (!payload.cmc_campaign_name_cn) {
            return checkErrorFieldMsg(result,"cmc_campaign_name_cn");
        }
        if(!payload.cmc_car){
            return checkErrorFieldMsg(result,"cmc_car");
        }else{

            if (!payload.cmc_car[0].brand_name) {
                return checkErrorFieldMsg(result,"cmc_car.brand_name");
            }
            if (!payload.cmc_car[0].brand_code) {
                return checkErrorFieldMsg(result,"cmc_car.brand_code");
            }
            if (!payload.cmc_car[0].series) {
                return checkErrorFieldMsg(result,"cmc_car.series");
            }else{
                if (!payload.cmc_car[0].series[0].series_code) {
                    return checkErrorFieldMsg(result,"cmc_car.series.series_code");
                }
                if (!payload.cmc_car[0].series[0].series_name) {
                    return checkErrorFieldMsg(result,"cmc_car.series.series_name");
                }
                if (!payload.cmc_car[0].series[0].body_groups) {
                    return checkErrorFieldMsg(result,"cmc_car.series.body_groups");
                }else {
                    if (!payload.cmc_car[0].series[0].body_groups[0].body_group_code) {
                        return checkErrorFieldMsg(result,"cmc_car.series.body_groups.body_group_code");
                    }
                    if (!payload.cmc_car[0].series[0].body_groups[0].body_group_name) {
                        return checkErrorFieldMsg(result,"cmc_car.series.body_groups.body_group_name");
                    }
                    if (!payload.cmc_car[0].series[0].body_groups[0].models) {
                        return checkErrorFieldMsg(result,"cmc_car.series.body_groups.models");
                    }else {
                        if (!payload.cmc_car[0].series[0].body_groups[0].models[0].model_code) {
                            return checkErrorFieldMsg(result,"cmc_car.series.body_groups.models.model_code");
                        }
                        if (!payload.cmc_car[0].series[0].body_groups[0].models[0].model_name) {
                            return checkErrorFieldMsg(result,"cmc_car.series.body_groups.models.model_name");
                        }
                    }

                }
            }
        }

        return result;
        /*if (payload.cmc_campaign_end_time && !payload.cmc_campaign_start_time) {
            result.ret_code="500";
            result.err_msg="业务异常";
            result.ret_str=["ret_sub_code":"2","ret_msg":"missing starttime"];
            return result;
        }*/
    }
    def checkErrorFieldMsg(result,columnStr){
        result.ret_code="500";
        result.err_msg="业务异常";
        result.ret_str=["ret_sub_code":"2","ret_msg":"missing ${columnStr}"];
        return result
    }
}
