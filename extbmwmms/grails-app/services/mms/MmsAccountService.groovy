package mms

import com.convertlab.cd.http.HttpClient
import grails.converters.JSON
import grails.gorm.transactions.Transactional
import groovy.json.JsonSlurper
import org.hibernate.SQLQuery

import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit

import com.google.common.cache.CacheBuilder
import com.google.common.cache.CacheLoader
import com.google.common.cache.LoadingCache
import org.springframework.web.client.RestTemplate
import org.springframework.http.HttpEntity
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpMethod
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity

class MmsAccountService {
    def mmsTenantChannelService
    def redisService
    def mmsRechargeService
    def nativeSqlService
    LoadingCache<String, Object> accountCache = CacheBuilder.newBuilder().maximumSize(500).expireAfterWrite(10, TimeUnit.MINUTES).build(
            new CacheLoader<String, Object>() {
                @Override
                MmsAccount load(String key) throws Exception {
                    def mmsAccount = loadMmsAccount(key)

                    def resAccount =new MmsAccount();
                    resAccount.id=mmsAccount.id
                    resAccount.version=mmsAccount.version
                    resAccount.tenantId=mmsAccount.tenantId
                    resAccount.signature=mmsAccount.signature
                    resAccount.type=mmsAccount.type
                    resAccount.spCode=mmsAccount.spCode
                    resAccount.loginName=mmsAccount.loginName
                    def pwd = mmsAccount.password
                    def tenantId = mmsAccount.tenantId as String
                    def url = "http://uow-common:18023/decodeClCid?str='${pwd}'"
                    def header=["accept":"application/json","x_tenant_id":tenantId];
                    def res = resp(url,null, header);
                    def resData = new JsonSlurper().parseText(res) as HashMap;
                    resAccount.password=resData.id
                    resAccount.dateCreated=mmsAccount.dateCreated
                    resAccount.lastUpdated=mmsAccount.lastUpdated
                    return resAccount;
                }
            }
    )

    /*LoadingCache<String, Object> pwdCache = CacheBuilder.newBuilder().maximumSize(500).expireAfterWrite(10, TimeUnit.MINUTES).build(
            new CacheLoader<String, Object>() {
                @Override
                String load(String key) throws Exception {
                    def items = key.tokenize('@')
                    def pwd = items[0]
                    def tenantId = items[1]
                    def url = "http://uow-common:18023/decodeClCid?str='${pwd}'"
                    def header=["accept":"application/json","x_tenant_id":tenantId];
                    def res = resp(url,null, header);
                    log.info("decode pwd result: ${res}")
                    def resData = new JsonSlurper().parseText(res) as HashMap;
                    return resData.id;
                }
            }
    )*/
    def tenantHelper

    def getAccountList(signatureType,tenantId){

        def res = [:]
        log.info("getAccountList param:${signatureType}")
        if(!signatureType || !tenantId){
            res.result = "error"
            res.msg="参数错误!"
            return res;
        }
        def sql = """
            select id,tenant_id,version,signature,type,sp_code,login_name,password,date_created,last_updated
                from 
                mms_account 
            where tenant_id = :tenantId
            and type = :type
			order by last_updated desc
        """
        SQLQuery query = nativeSqlService.createSqlQuery(sql, MmsAccount.class)
        query.setParameter("tenantId", tenantId)
        query.setParameter("type", signatureType)
        def data = query.list()
        def list = []
        data.each{
            list << it.signature
        }
        res.rows=list
        res.result = "success"

        return  res
    }



    def getMmsAccountBySignTypeTenantId(tenantId, type,sign) {
        log.info("loadMmsAccount tenantId: ${tenantId}, sign: ${sign}, type: ${type}")
        MmsAccount mmsAccount = null
        if (!tenantId || !type || !sign) return mmsAccount
        tenantHelper.doWithTenantId(tenantId as Integer) {
            try {
                mmsAccount = MmsAccount.findByTenantIdAndSignatureAndType(tenantId,sign,type);
            } catch (Exception e) {
                log.error("failed to get mmsAccount, tenantId: ${tenantId}, sign: ${sign}, type: ${type}" , e)
            }
        }
        return mmsAccount
    }
    MmsAccount getFromCache(tenantId, type,sign) {
        log.info("getFromCache mmsAccount before: ${tenantId} ,type ${type}, sign${sign}");
        def mmsAccount = accountCache.get(mmsAccountCacheKey(tenantId, type,sign))
        log.info("getFromCache mmsAccount : ${mmsAccount as JSON},tenantId:${tenantId},type:${type}, sign${sign}")
        mmsAccount instanceof MmsAccount ? mmsAccount : null
    }

    def getPwdFromCache(source,tenantId){
        def key = "${source}@${tenantId}".toString()
        log.info("getPwdFromCache before: ${key} ");
        return pwdCache.get(key);
    }
    def loadMmsAccount(String key) {
        def items = key.tokenize('@')
        return getMmsAccountBySignTypeTenantId(items[0], items[1],items[2]) ?: [:]
    }
    static mmsAccountCacheKey(tenantId, type,sign) {
        "${tenantId}@${type}@${sign}".toString()
    }

    def resp(String url,String reqStr,Map header){
        RestTemplate restTemplate = new RestTemplate();
        HttpHeaders headers = new HttpHeaders();
        if(header == null){
            return null;
        }
        header.each {
            headers.add(it.key,it.value);
        }

        HttpEntity<String> requestEntity = new HttpEntity<>(reqStr, headers);
        ResponseEntity<String> resEntity = restTemplate.exchange(url.toString(), HttpMethod.GET, requestEntity, String.class);
        return resEntity.getBody();
    }


}
