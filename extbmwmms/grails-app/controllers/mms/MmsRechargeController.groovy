package mms

import grails.converters.JSON
import org.springframework.beans.factory.annotation.Value

class MmsRechargeController {
    def currentTenant
    def mmsRechargeService
    def mmsWemediaService
    def redisService
    def tenantHelper

    def save(){
        def data = request.JSON
        def userId = request.getHeader("x_user_id")
        def userName = request.getHeader("x_user_name")

        if(!userId){
            userId = "0" //consider as system
        }

        data.createId = userId
        data.createName = URLDecoder.decode(userName, "UTF-8")

        def res = mmsRechargeService.save(data)
        render res as JSON

    }

    def list(){
        def tenantId = currentTenant.get()
        def result =  mmsRechargeService.list(tenantId)
        render result as JSON
    }

    def remainCount(){
        def res = [code:"success"]
        def tenantId = currentTenant.get()
        def number = mmsRechargeService.getRemainCount(tenantId)
//        def number = mmsWemediaService.getRemainCount()
        log.info("number is ${number}")
        res.number = number as Long
        render res as JSON
    }

}
