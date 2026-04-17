package mms

import common.XmlToJsonUtil
import grails.gorm.transactions.Transactional
import org.springframework.beans.factory.annotation.Value
import mypackage.MMSService
import mypackage.MMSServiceSoap
import mypackageMore.PortServiceLocator
import tdPackage.SMSServiceLocator

import javax.xml.namespace.QName

@Transactional
class MmsWemediaService {
    @Value('${mmsWemedia.name}')
    String name
    @Value('${mmsWemedia.part}')
    String part
    @Value('${mmsWemedia.tdUrl}')
    String tdUrl
    @Value('${mmsWemedia.remainUrl}')
    String remainUrl

    def mmsTenantChannelService


    def postMessage(mmsPack,tenantId){
        def token = mmsTenantChannelService.getChannelByTenantId(tenantId)
        MMSServiceSoap mMSServiceSoap = new MMSService().getPort(new QName(name, part), MMSServiceSoap.class)
        def res = mMSServiceSoap.postMMSMessage(mmsPack,token)
        log.info("post message result:${res}")
        return res.toString()
    }

    def sendBatch(phoneString,mmsId,tenantId){
        def token = mmsTenantChannelService.getChannelByTenantId(tenantId)
        MMSServiceSoap mMSServiceSoap = new MMSService().getPort(new QName(name, part), MMSServiceSoap.class)
        def res = mMSServiceSoap.sendMMS(phoneString,mmsId as Integer,token)
        log.info("batch send res is:${res}")
        def arr = res.split(":")
        if(arr[0] == "OK"){
            def messageId = arr[1].substring(1,arr[1].length()-1)
            return messageId
        }
    }

    def getMmsReport(startId,token){
        Thread.sleep(2000)
        MMSServiceSoap mMSServiceSoap = new MMSService().getPort(new QName(name, part), MMSServiceSoap.class)
        def res = mMSServiceSoap.queryMMSSeqReport(startId as Integer,token)
//        log.info(res.any as String)
        return XmlToJsonUtil.xmlToJson(res.any as String)
    }

    def getTdReport(startId,token){
        Thread.sleep(3000)
        URL url = new URL(tdUrl)
        SMSServiceLocator service  = new SMSServiceLocator()
        def stub = service.getSMSServiceSoap(url)
        def res = stub.querySMSUP(startId as Integer,0,token,"")
        return  XmlToJsonUtil.xmlToJson(res._any[0] as String)
    }

    def getRemainCount(){
        def token = mmsTenantChannelService.getChannelByTenantId(tenantId)
        def portAdress = new URL(remainUrl)
        PortServiceLocator portServiceLocator = new PortServiceLocator()
        def port = portServiceLocator.getPortServiceSoap(portAdress)
        def res = port.queryPointBalance("mms",token)
        log.info("remain count is:${res}")
        def arr = res.split(":")
        if(arr[0] == "OK"){
            def count = arr[1].substring(1,arr[1].length()-1)
            return count
        }
    }
    def sendMmsPerson(phone,mmsId,tenantId,url){
        def count = 0
        if(url){
            count = 1
        }
        def token = mmsTenantChannelService.getChannelByTenantId(tenantId)
        MMSServiceSoap mMSServiceSoap = new MMSService().getPort(new QName(name, part), MMSServiceSoap.class)
        log.info("phone is ${phone},mmsId is ${mmsId},count is ${count},url is ${url}")
        def res  = mMSServiceSoap.sendPersonMMS(phone,mmsId as Integer,token,count as Integer,url,"","","","","","","","")
        log.info("send mmsPerson result:${res}")
        def arr = res.split(":")
        if(arr[0] == "OK"){
            def messageId = arr[1].substring(1,arr[1].length()-1)
            return messageId
        }
    }
}
