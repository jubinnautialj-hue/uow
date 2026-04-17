package mms

import grails.converters.JSON

class MmsChannelController {
    def mmsChannelService
    def mmsTenantChannelService
    def currentTenant
    def mmsRechargeService

    def save(){
        def data = request.JSON
        def res = mmsChannelService.save(data)
        render res as JSON
    }

    def update(){
        def data = request.JSON
        def res = mmsChannelService.update(data)
        render res as JSON
    }

    def setDefault(){
        def data = request.JSON
        def res = mmsChannelService.setDefault(data)
        render res as JSON
    }

    def get(){
        def list = MmsChannel.findAll()
        render list as JSON
    }

    def delete(){
        def data = request.JSON
        def res = mmsChannelService.delete(data)
        render res as JSON
    }

    def chooseChannel(){
        def data = request.JSON
        def res = mmsChannelService.choose(data)
        render res as JSON
    }

    def getTenantChannel(){
        def data = request.JSON
        def ids = data.ids
        def res = mmsChannelService.getTenantChannel(ids)
        render res as JSON
    }

    def getChannelByTenant(){
        def tenantId = currentTenant.get()
        def res = mmsChannelService.getChannelByTenant(tenantId)
        if(!res){
            res = [
                    "error": [
                            "code": "400000",
                            "message": "no channel,please setting channel in the tms"
                    ]
            ]
        }

        render res as JSON
    }

    def setMms(){
        def data = request.JSON
        def res = mmsChannelService.setMms(data)
        render res as JSON
    }

    def getMms(){
        def tenantId = currentTenant.get() as Integer
        def res = mmsChannelService.getMms(tenantId)
        render res as JSON
    }

}
