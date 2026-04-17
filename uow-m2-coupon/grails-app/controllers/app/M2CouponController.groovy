package app

import com.convertlab.errors.CommonErrors
import common.Constants
import common.RespUtils
import constants.ErrorCode
import constants.M2TokenErrorCode
import grails.converters.JSON
import org.apache.commons.lang3.StringUtils
import org.springframework.beans.factory.annotation.Value

import java.text.SimpleDateFormat

/**
 * Created by cc on 2020/5/27.
 */
class M2CouponController {
    @Value('${kafkaServer.coupon.topic}')
    String topic

    def kafkaProducerService
    def commonService
    def m2ApiService
    def currentTenant
    def clApiService

    def couponList() {
        try {
            def data = request.JSON
            log.info("==request /m2Coupon/couponList: ${data as JSON}")
            if (!(data instanceof Map)) {
                log.error("data must be a Map!")
                render RespUtils.errMsg(ErrorCode.VALIDATION_ERROR, "data must be a Map!") as JSON
                return
            }

            /*        def validation = commonService.validateData(data, ["copId", "cdmId"])
                    if (validation.code != "SUCCESS") {
                        log.error("validateDataFailed: ${validation as JSON}")
                        render validation as JSON
                        return
                    }*/
            data.pageNum = 1
            data.pageSize = 300
            def result = m2ApiService.queryVoucherList(data)
            render result as JSON
        } catch (Exception e) {
            log.error("couponListGetFail:" + e.getMessage())
        }
    }

    def couponSendPush() {
        try {
            def tenantId = currentTenant.get()
            def data = request.JSON
            log.info("==request /m2Coupon/couponSendPush: ${data as JSON}")
            def validation = commonService.validateData(data, ["cdmId", "voucherId"])
            if (validation.code != "SUCCESS") {
                log.error("validateDataFailed: ${validation as JSON}")
                render validation as JSON
                return
            }
            if (StringUtils.isBlank(data.copId) && StringUtils.isBlank(data.mobilePhone)) {//手机号和copid不能同时为空
                log.error("copId and mobilePhone validateDataFailed")
                render RespUtils.errMsg(ErrorCode.VALIDATION_ERROR, "copId and mobilePhone validateDataFailed") as JSON
                return
            }
            String vin = "";
            def vinArr = []
            if (data.customerId && data.campaignId) {
                log.info("dataCampaignId: ${data.campaignId}")
                def eventResult = clApiService.searchCustomerEvent(tenantId, data.customerId, "c_m2_couopn_vin")
                if (eventResult) {
                    log.info("vinResult: ${eventResult}")
                    eventResult.data.each {
                        if (it.c_campaignId) {
                            if (String.valueOf(it.c_campaignId) == String.valueOf(data.campaignId)) {
                                vinArr.add(it.c_vin)
                            }
                        }
                    }
                }
            }
            log.info("vinResult: ${vinArr}")
            if (vinArr.size() > 0) {
                log.info("vinMax")
                vinArr.each {
                    log.info("vinId is: ${it}")
                    String vs = data.voucherSource ? data.voucherSource : "emall"
                    def datamap = [copId         : data.copId, cdmId: data.cdmId,
                                   voucherId     : data.voucherId, voucherCode: data.voucherCode,
                                   voucherName   : data.voucherName, voucherSource: vs,
                                   voucherType   : data.voucherType, condition: data.condition,
                                   applyBrandType: data.applyBrandType, voucherTypeContent: data.voucherTypeContent,
                                   useTerms      : data.useTerms, needBookDealer: data.needBookDealer,
                                   startDate     : data.startDate, endDate: data.endDate, createDate: data.createDate,
                                   description   : data.description, voucherNum: data.voucherNum,
                                   vin           : it, mobilePhone: data.mobilePhone,
                                   channelId     : data.channelId, subChannelId: data.subChannelId,
                                   satisfyAmount : data.satisfyAmount, campaignId: data.campaignId, cbuNo: data.cbuNo]
                    def serialNumber = getSerialNumber()
                    log.info("MaxDatamap: ${datamap}")
                    kafkaProducerService.send(topic, UUID.randomUUID(), [datas: datamap, tenantId: tenantId, serialNumber: serialNumber])
                }
            } else {
                log.info("vinMin")
                String vs = data.voucherSource ? data.voucherSource : "emall"
                def datamap = [copId         : data.copId, cdmId: data.cdmId,
                               voucherId     : data.voucherId, voucherCode: data.voucherCode,
                               voucherName   : data.voucherName, voucherSource: vs,
                               voucherType   : data.voucherType, condition: data.condition,
                               applyBrandType: data.applyBrandType, voucherTypeContent: data.voucherTypeContent,
                               useTerms      : data.useTerms, needBookDealer: data.needBookDealer,
                               startDate     : data.startDate, endDate: data.endDate, createDate: data.createDate,
                               description   : data.description, voucherNum: data.voucherNum,
                               vin           : "", mobilePhone: data.mobilePhone,
                               channelId     : data.channelId, subChannelId: data.subChannelId,
                               satisfyAmount : data.satisfyAmount, campaignId: data.campaignId, cbuNo: data.cbuNo]


                def serialNumber = getSerialNumber()
                log.info("MinDatamap: ${datamap}")
                kafkaProducerService.send(topic, UUID.randomUUID(), [datas: datamap, tenantId: tenantId, serialNumber: serialNumber])
            }
        } catch (Exception e) {
            log.error("couponSendPushFail: ${e.message}")
        }
        def map = [success: "OK"]
        render map as JSON
    }

    def getSerialNumber() {
        //格式化当前时间
        SimpleDateFormat sfDate = new SimpleDateFormat("yyyyMMddHHmmssSSS");
        String strDate = sfDate.format(new Date());
        //为了防止高并发重复,再获取3个随机数
        String random = getRandom620(3);
        //最后得到20位订单编号。
        return strDate + random
    }
    /**
     * 获取6-10 的随机位数数字
     * @param length 想要生成的长度
     * @return result
     */
    public static String getRandom620(Integer length) {
        String result = "";
        Random rand = new Random();
        int n = 20;
        if (null != length && length > 0) {
            n = length;
        }
        int randInt = 0;
        for (int i = 0; i < n; i++) {
            randInt = rand.nextInt(10);

            result += randInt;
        }
        return result;
    }

}
